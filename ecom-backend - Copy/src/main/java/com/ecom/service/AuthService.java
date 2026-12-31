package com.ecom.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import com.ecom.dto.AuthDto.LoginRequest;
import com.ecom.dto.AuthDto.LoginResponse;
import com.ecom.dto.AuthDto.MessageResponse;
import com.ecom.dto.AuthDto.OtpVerifyRequest;
import com.ecom.dto.AuthDto.RegisterRequest;
import com.ecom.dto.AuthDto.UserResponse;
import com.ecom.entity.User;
import com.ecom.exception.ApiException;
import com.ecom.repository.UserRepository;
import com.ecom.security.JwtService;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       OtpService otpService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.otpService = otpService;
    }

    @Transactional
    public MessageResponse register(RegisterRequest req) {
        if (!req.password().equals(req.confirmPassword())) {
            throw new ApiException(BAD_REQUEST, "Password and confirm password do not match");
        }

        String email = normalize(req.email());
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null && user.getIsActive() == 1) {
            throw new ApiException(CONFLICT, "Email already registered");
        }

        if (user == null) {
            user = new User();
            user.setEmail(email);
            // Naya user = customer. Purane code mein registration pe roleId 1 (admin) tha, woh galat tha.
            user.setRoleId(User.ROLE_CUSTOMER);
        }

        user.setFirstName(req.firstName().trim());
        user.setLastName(req.lastName() == null ? "" : req.lastName().trim());
        user.setMobile(req.mobile());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setIsActive(0);
        userRepository.save(user);

        // Pehle se inactive user ko bhi naya OTP milega
        otpService.sendOtp(email, user.getFirstName());
        return new MessageResponse("OTP sent to " + email);
    }

    @Transactional
    public MessageResponse verifyOtp(OtpVerifyRequest req) {
        String email = normalize(req.email());
        otpService.verify(email, req.otp());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(NOT_FOUND, "User not found"));
        user.setIsActive(1);
        userRepository.save(user);

        return new MessageResponse("Email verified successfully, please login");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(normalize(req.email()))
                .orElseThrow(() -> new ApiException(UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new ApiException(UNAUTHORIZED, "Invalid email or password");
        }
        if (user.getIsActive() == 0) {
            throw new ApiException(FORBIDDEN, "Please verify your email with OTP first");
        }

        return new LoginResponse(jwtService.generateToken(user), toResponse(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(NOT_FOUND, "User not found"));
        return toResponse(user);
    }

    public static UserResponse toResponse(User u) {
        return new UserResponse(
                u.getId(),
                u.getFirstName(),
                u.getLastName(),
                u.getEmail(),
                u.getMobile(),
                u.getRoleId(),
                u.getRoleId() == User.ROLE_ADMIN);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
