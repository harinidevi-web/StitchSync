package com.stitchsync.domain.catalog.repository;

import com.stitchsync.domain.catalog.entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ServiceRepository
        extends JpaRepository<Service, Long> {

    List<Service> findByIsActiveTrue();

    List<Service> findByCategoryIdAndIsActiveTrue(Long categoryId);

    Page<Service> findByIsActiveTrue(Pageable pageable);

    @Query("""
        SELECT s FROM Service s
        WHERE s.isActive = true
        AND (:categoryId IS NULL OR s.category.id = :categoryId)
        AND (:minPrice IS NULL OR s.basePrice >= :minPrice)
        AND (:maxPrice IS NULL OR s.basePrice <= :maxPrice)
        AND (:name IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%')))
        """)
    Page<Service> searchServices(
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String name,
            Pageable pageable);
}