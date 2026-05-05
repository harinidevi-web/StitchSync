package com.stitchsync.domain.catalog.dto;

import com.stitchsync.domain.catalog.entity.Service;

import java.math.BigDecimal;
import java.util.List;

public record ServiceResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        BigDecimal basePrice,
        Integer estimatedDays,
        Boolean isActive,
        List<CustomizationResponse> customizations
) {
    public static ServiceResponse from(Service service) {
        return new ServiceResponse(
                service.getId(),
                service.getCategory().getId(),
                service.getCategory().getName(),
                service.getName(),
                service.getDescription(),
                service.getBasePrice(),
                service.getEstimatedDays(),
                service.getIsActive(),
                service.getCustomizations()
                        .stream()
                        .filter(c -> c.getIsActive())
                        .map(CustomizationResponse::from)
                        .toList()
        );
    }

    // Without customizations — for list views
    public static ServiceResponse fromBasic(Service service) {
        return new ServiceResponse(
                service.getId(),
                service.getCategory().getId(),
                service.getCategory().getName(),
                service.getName(),
                service.getDescription(),
                service.getBasePrice(),
                service.getEstimatedDays(),
                service.getIsActive(),
                List.of()
        );
    }
}