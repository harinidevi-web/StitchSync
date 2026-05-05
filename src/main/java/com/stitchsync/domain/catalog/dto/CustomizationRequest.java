package com.stitchsync.domain.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CustomizationRequest(

        @NotNull(message = "Service ID is required")
        Long serviceId,

        @NotBlank(message = "Customization name is required")
        String name,

        String description,

        @DecimalMin(value = "0.0", message = "Price cannot be negative")
        BigDecimal additionalPrice
) {}