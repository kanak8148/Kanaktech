package com.ecom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {

    public record CheckoutRequest(
            @NotBlank String fullName,
            @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "Mobile must be 10 digits") String mobile,
            @NotBlank String address,
            @NotBlank String city,
            @NotBlank @Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be 6 digits") String pincode,
            @NotBlank String paymentMethod) {
    }

    public record OrderItemResponse(
            Long productId,
            String productName,
            BigDecimal price,
            Integer quantity,
            BigDecimal total) {
    }

    public record OrderResponse(
            Long id,
            String fullName,
            String mobile,
            String address,
            String city,
            String pincode,
            String paymentMethod,
            BigDecimal totalAmount,
            String status,
            LocalDateTime createdDatetime,
            List<OrderItemResponse> items) {
    }
}
