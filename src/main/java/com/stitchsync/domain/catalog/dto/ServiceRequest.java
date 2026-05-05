package com.stitchsync.domain.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ServiceRequest(

        @NotNull(message = "Category ID is required")
        Long categoryId,

        @NotBlank(message = "Service name is required")
        String name,

        String description,

        @NotNull(message = "Base price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        BigDecimal basePrice,

        @Min(value = 1, message = "Estimated days must be at least 1")
        Integer estimatedDays
) {}