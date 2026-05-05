package com.stitchsync.domain.catalog.controller;

import com.stitchsync.common.dto.ApiResponse;
import com.stitchsync.domain.catalog.dto.*;
import com.stitchsync.domain.catalog.service.CatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    // ═══════════════════════════════════════
    // CATEGORIES
    // ═══════════════════════════════════════

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>>
    getAllCategories() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        catalogService.getAllActiveCategories()));
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>>
    getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(catalogService.getCategoryById(id)));
    }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TAILOR')")
    public ResponseEntity<ApiResponse<CategoryResponse>>
    createCategory(@RequestBody @Valid CategoryRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Category created",
                        catalogService.createCategory(request)));
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TAILOR')")
    public ResponseEntity<ApiResponse<CategoryResponse>>
    updateCategory(@PathVariable Long id,
                   @RequestBody @Valid CategoryRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Category updated",
                        catalogService.updateCategory(id, request)));
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>>
    deactivateCategory(@PathVariable Long id) {
        catalogService.deactivateCategory(id);
        return ResponseEntity.ok(
                ApiResponse.success("Category deactivated", null));
    }

    // ═══════════════════════════════════════
    // SERVICES
    // ═══════════════════════════════════════

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<Page<ServiceResponse>>>
    getAllServices(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String name,
            @PageableDefault(size = 10, sort = "basePrice")
            Pageable pageable) {

        Page<ServiceResponse> services =
                (categoryId != null || minPrice != null
                        || maxPrice != null || name != null)
                        ? catalogService.searchServices(
                        categoryId, minPrice, maxPrice, name, pageable)
                        : catalogService.getAllServices(pageable);

        return ResponseEntity.ok(ApiResponse.success(services));
    }

    @GetMapping("/services/{id}")
    public ResponseEntity<ApiResponse<ServiceResponse>>
    getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(catalogService.getServiceById(id)));
    }

    @GetMapping("/categories/{categoryId}/services")
    public ResponseEntity<ApiResponse<List<ServiceResponse>>>
    getServicesByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        catalogService.getServicesByCategory(categoryId)));
    }

    @PostMapping("/services")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TAILOR')")
    public ResponseEntity<ApiResponse<ServiceResponse>>
    createService(@RequestBody @Valid ServiceRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Service created",
                        catalogService.createService(request)));
    }

    @PutMapping("/services/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TAILOR')")
    public ResponseEntity<ApiResponse<ServiceResponse>>
    updateService(@PathVariable Long id,
                  @RequestBody @Valid ServiceRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Service updated",
                        catalogService.updateService(id, request)));
    }

    @DeleteMapping("/services/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>>
    deactivateService(@PathVariable Long id) {
        catalogService.deactivateService(id);
        return ResponseEntity.ok(
                ApiResponse.success("Service deactivated", null));
    }

    // ═══════════════════════════════════════
    // CUSTOMIZATIONS
    // ═══════════════════════════════════════

    @GetMapping("/services/{serviceId}/customizations")
    public ResponseEntity<ApiResponse<List<CustomizationResponse>>>
    getCustomizations(@PathVariable Long serviceId) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        catalogService.getCustomizationsByService(serviceId)));
    }

    @PostMapping("/customizations")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TAILOR')")
    public ResponseEntity<ApiResponse<CustomizationResponse>>
    createCustomization(
            @RequestBody @Valid CustomizationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Customization created",
                        catalogService.createCustomization(request)));
    }

    @PutMapping("/customizations/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TAILOR')")
    public ResponseEntity<ApiResponse<CustomizationResponse>>
    updateCustomization(@PathVariable Long id,
                        @RequestBody @Valid CustomizationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Customization updated",
                        catalogService.updateCustomization(id, request)));
    }

    @DeleteMapping("/customizations/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>>
    deactivateCustomization(@PathVariable Long id) {
        catalogService.deactivateCustomization(id);
        return ResponseEntity.ok(
                ApiResponse.success("Customization deactivated", null));
    }
}
