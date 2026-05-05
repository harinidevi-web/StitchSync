package com.stitchsync.domain.catalog.dto;

import com.stitchsync.domain.catalog.entity.Category;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        Boolean isActive
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getIsActive()
        );
    }
}