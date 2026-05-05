package com.stitchsync.domain.catalog.service;

import com.stitchsync.common.exception.BusinessException;
import com.stitchsync.common.exception.DuplicateResourceException;
import com.stitchsync.common.exception.ResourceNotFoundException;
import com.stitchsync.domain.catalog.dto.*;
import com.stitchsync.domain.catalog.entity.Category;
import com.stitchsync.domain.catalog.entity.Customization;
import com.stitchsync.domain.catalog.entity.Service;
import com.stitchsync.domain.catalog.repository.CategoryRepository;
import com.stitchsync.domain.catalog.repository.CustomizationRepository;
import com.stitchsync.domain.catalog.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Slf4j
public class CatalogService {

    private final CategoryRepository categoryRepository;
    private final ServiceRepository serviceRepository;
    private final CustomizationRepository customizationRepository;

    // ═══════════════════════════════════════
    // CATEGORY OPERATIONS
    // ═══════════════════════════════════════

    public List<CategoryResponse> getAllActiveCategories() {
        return categoryRepository.findByIsActiveTrue()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse getCategoryById(Long id) {
        return CategoryResponse.from(findCategoryById(id));
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException(
                    "Category already exists: " + request.name());
        }
        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id,
                                           CategoryRequest request) {
        Category category = findCategoryById(id);
        category.setName(request.name());
        category.setDescription(request.description());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public void deactivateCategory(Long id) {
        Category category = findCategoryById(id);
        category.setIsActive(false);
        categoryRepository.save(category);
        log.info("Category deactivated: {}", id);
    }

    // ═══════════════════════════════════════
    // SERVICE OPERATIONS
    // ═══════════════════════════════════════

    public Page<ServiceResponse> getAllServices(Pageable pageable) {
        return serviceRepository.findByIsActiveTrue(pageable)
                .map(ServiceResponse::fromBasic);
    }

    public Page<ServiceResponse> searchServices(
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String name,
            Pageable pageable) {
        return serviceRepository
                .searchServices(categoryId, minPrice, maxPrice, name, pageable)
                .map(ServiceResponse::fromBasic);
    }

    public ServiceResponse getServiceById(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found with id: " + id));
        return ServiceResponse.from(service);
    }

    public List<ServiceResponse> getServicesByCategory(Long categoryId) {
        findCategoryById(categoryId);
        return serviceRepository
                .findByCategoryIdAndIsActiveTrue(categoryId)
                .stream()
                .map(ServiceResponse::fromBasic)
                .toList();
    }

    @Transactional
    public ServiceResponse createService(ServiceRequest request) {
        Category category = findCategoryById(request.categoryId());

        Service service = new Service();
        service.setCategory(category);
        service.setName(request.name());
        service.setDescription(request.description());
        service.setBasePrice(request.basePrice());
        service.setEstimatedDays(request.estimatedDays());

        return ServiceResponse.fromBasic(serviceRepository.save(service));
    }

    @Transactional
    public ServiceResponse updateService(Long id, ServiceRequest request) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found with id: " + id));

        Category category = findCategoryById(request.categoryId());
        service.setCategory(category);
        service.setName(request.name());
        service.setDescription(request.description());
        service.setBasePrice(request.basePrice());
        service.setEstimatedDays(request.estimatedDays());

        return ServiceResponse.fromBasic(serviceRepository.save(service));
    }

    @Transactional
    public void deactivateService(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found with id: " + id));
        service.setIsActive(false);
        serviceRepository.save(service);
    }

    // ═══════════════════════════════════════
    // CUSTOMIZATION OPERATIONS
    // ═══════════════════════════════════════

    public List<CustomizationResponse> getCustomizationsByService(
            Long serviceId) {
        return customizationRepository
                .findByServiceIdAndIsActiveTrue(serviceId)
                .stream()
                .map(CustomizationResponse::from)
                .toList();
    }

    @Transactional
    public CustomizationResponse createCustomization(
            CustomizationRequest request) {
        Service service = serviceRepository.findById(request.serviceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service not found with id: " + request.serviceId()));

        Customization customization = new Customization();
        customization.setService(service);
        customization.setName(request.name());
        customization.setDescription(request.description());
        customization.setAdditionalPrice(
                request.additionalPrice() != null
                        ? request.additionalPrice()
                        : BigDecimal.ZERO);

        return CustomizationResponse.from(
                customizationRepository.save(customization));
    }

    @Transactional
    public CustomizationResponse updateCustomization(
            Long id, CustomizationRequest request) {
        Customization customization = customizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customization not found with id: " + id));

        customization.setName(request.name());
        customization.setDescription(request.description());
        customization.setAdditionalPrice(request.additionalPrice());

        return CustomizationResponse.from(
                customizationRepository.save(customization));
    }

    @Transactional
    public void deactivateCustomization(Long id) {
        Customization customization = customizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customization not found with id: " + id));
        customization.setIsActive(false);
        customizationRepository.save(customization);
    }

    // ═══════════════════════════════════════
    // Private helpers
    // ═══════════════════════════════════════
    private Category findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + id));
    }
}