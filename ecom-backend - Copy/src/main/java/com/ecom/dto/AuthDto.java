package com.ecom.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AuthDto {

    public record RegisterRequest(
            @NotBlank @Size(max = 50) String firstName,
            @Size(max = 50) String lastName,
            @NotBlank @Email @Size(max = 100) String email,
            @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "Mobile must be 10 digits") String mobile,
            @NotBlank @Size(min = 6, max = 50) String password,
            @NotBlank String confirmPassword) {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {
    }

    public record OtpVerifyRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "^[0-9]{6}$", message = "OTP must be 6 digits") String otp) {
    }

    public record MessageResponse(String message) {
    }

    public record LoginResponse(String token, UserResponse user) {
    }

    public record UserResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            String mobile,
            Long roleId,
            boolean admin) {
    }
}
