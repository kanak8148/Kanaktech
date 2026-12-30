package in.co.rays.util;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OtpService {

    private static final int VALID_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;

    private static final SecureRandom random = new SecureRandom();
    private static final Map<String, OtpEntry> store = new ConcurrentHashMap<>();

    public enum Result {
        OK, NOT_FOUND, EXPIRED, WRONG, TOO_MANY_ATTEMPTS
    }

    public static int getValidMinutes() {
        return VALID_MINUTES;
    }

    /** 6 digit OTP banakar store karta hai. Naya OTP aane par purana replace ho jata hai. */
    public static String generateOtp(String email) {
        String otp = String.valueOf(100000 + random.nextInt(900000));
        long expiresAt = System.currentTimeMillis() + VALID_MINUTES * 60_000L;
        store.put(key(email), new OtpEntry(otp, expiresAt));
        return otp;
    }

    /** User ka entered OTP check karta hai. */
    public static synchronized Result verify(String email, String enteredOtp) {
        String k = key(email);
        OtpEntry entry = store.get(k);

        if (entry == null) {
            return Result.NOT_FOUND;
        }
        if (System.currentTimeMillis() > entry.expiresAt) {
            store.remove(k);
            return Result.EXPIRED;
        }
        if (entry.attempts >= MAX_ATTEMPTS) {
            store.remove(k);
            return Result.TOO_MANY_ATTEMPTS;
        }
        if (enteredOtp == null || !entry.otp.equals(enteredOtp.trim())) {
            entry.attempts++;
            if (entry.attempts >= MAX_ATTEMPTS) {
                store.remove(k);
                return Result.TOO_MANY_ATTEMPTS;
            }
            return Result.WRONG;
        }

        store.remove(k); // OTP sirf ek baar use ho
        return Result.OK;
    }

    private static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private static class OtpEntry {
        final String otp;
        final long expiresAt;
        int attempts;

        OtpEntry(String otp, long expiresAt) {
            this.otp = otp;
            this.expiresAt = expiresAt;
        }
    }
} 