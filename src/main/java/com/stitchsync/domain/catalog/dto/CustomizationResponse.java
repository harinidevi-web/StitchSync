package com.stitchsync.domain.catalog.dto;

import com.stitchsync.domain.catalog.entity.Customization;

import java.math.BigDecimal;

public record CustomizationResponse(
        Long id,
        Long serviceId,
        String name,
        String description,
        BigDecimal additionalPrice,
        Boolean isActive
) {
    public static CustomizationResponse from(Customization c) {
        return new CustomizationResponse(
                c.getId(),
                c.getService().getId(),
                c.getName(),
                c.getDescription(),
                c.getAdditionalPrice(),
                c.getIsActive()
        );
    }
}