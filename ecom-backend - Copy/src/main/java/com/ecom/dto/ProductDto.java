package com.ecom.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class ProductDto {

    public record ProductResponse(
            Long id,
            String name,
            String description,
            BigDecimal price,
            BigDecimal discountPercent,
            BigDecimal finalPrice,
            Double rating,
            Integer quantity,
            String category,
            String image) {
    }

    // Admin ke liye product update
    public record ProductUpdateRequest(
            @NotBlank String name,
            @NotNull @DecimalMin(value = "0.01") BigDecimal price,
            @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal discountPercent,
            @NotNull @Min(0) Integer quantity) {
    }
}
