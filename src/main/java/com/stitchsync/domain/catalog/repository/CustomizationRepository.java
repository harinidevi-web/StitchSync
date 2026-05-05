package com.stitchsync.domain.catalog.repository;

import com.stitchsync.domain.catalog.entity.Customization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomizationRepository
        extends JpaRepository<Customization, Long> {

    List<Customization> findByServiceIdAndIsActiveTrue(Long serviceId);

    List<Customization> findByServiceId(Long serviceId);
}