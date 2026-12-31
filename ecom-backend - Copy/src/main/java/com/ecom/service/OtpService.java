package com.ecom.service;

import com.ecom.exception.ApiException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * OTP in-memory store mein rakhta hai (same as purana OtpService).
 * Production mein Redis ya DB table better hai, kyunki restart pe OTP chala jayega.
 */
@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final int VALID_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;

    private record OtpEntry(String otp, Instant expiresAt, int attempts) {
    }

    private final SecureRandom random = new SecureRandom();
    private final Map<String, OtpEntry> store = new ConcurrentHashMap<>();

    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;

    public OtpService(JavaMailSender mailSender,
                      @Value("${app.mail-enabled}") boolean mailEnabled,
                      @Value("${spring.mail.username:}") String fromAddress) {
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
    }

    public void sendOtp(String email, String name) {
        String otp = String.format("%06d", random.nextInt(1_000_000));
        store.put(email, new OtpEntry(otp, Instant.now().plus(VALID_MINUTES, ChronoUnit.MINUTES), 0));

        if (!mailEnabled) {
            // Dev mode: email ki zaroorat nahi, OTP console mein dikh jayega
            log.info("DEV MODE - OTP for {} is {}", email, otp);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        if (fromAddress != null && !fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
        message.setTo(email);
        message.setSubject("Outfit Creation - Email Verification OTP");
        message.setText("Hi " + name + ",\n\nYour OTP is " + otp
                + ". It is valid for " + VALID_MINUTES + " minutes.\n\nOutfit Creations");
        mailSender.send(message);
    }

    public void verify(String email, String enteredOtp) {
        OtpEntry entry = store.get(email);

        if (entry == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OTP not found, please register again");
        }
        if (Instant.now().isAfter(entry.expiresAt())) {
            store.remove(email);
            throw new ApiException(HttpStatus.BAD_REQUEST, "OTP expired, please request a new one");
        }
        if (entry.attempts() >= MAX_ATTEMPTS) {
            store.remove(email);
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many wrong attempts, request a new OTP");
        }
        if (!entry.otp().equals(enteredOtp)) {
            store.put(email, new OtpEntry(entry.otp(), entry.expiresAt(), entry.attempts() + 1));
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid OTP");
        }

        store.remove(email);
    }
}
