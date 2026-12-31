package com.ecom.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class CartDto {

    public record AddToCartRequest(
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity) {
    }

    public record UpdateQuantityRequest(
            @NotNull @Min(1) Integer quantity) {
    }

    public record CartItemResponse(
            Long productId,
            String productName,
            String image,
            BigDecimal unitPrice,
            Integer quantity,
            Integer stock,
            BigDecimal lineTotal) {
    }

    public record CartResponse(
            List<CartItemResponse> items,
            int count,
            BigDecimal total) {
    }
}
