package com.ecom.controller;

import com.ecom.dto.AuthDto.LoginRequest;
import com.ecom.dto.AuthDto.LoginResponse;
import com.ecom.dto.AuthDto.MessageResponse;
import com.ecom.dto.AuthDto.OtpVerifyRequest;
import com.ecom.dto.AuthDto.RegisterRequest;
import com.ecom.dto.AuthDto.UserResponse;
import com.ecom.security.AuthUser;
import com.ecom.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @PostMapping("/verify-otp")
    public MessageResponse verifyOtp(@Valid @RequestBody OtpVerifyRequest req) {
        return authService.verifyOtp(req);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal AuthUser user) {
        return authService.me(user.id());
    }

    // JWT stateless hai, server pe kuch delete nahi hota. Client token hata de.
    @PostMapping("/logout")
    public MessageResponse logout() {
        return new MessageResponse("Logged out, please delete the token on client side");
    }
}
