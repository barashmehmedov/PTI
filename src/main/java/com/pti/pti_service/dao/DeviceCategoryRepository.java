package com.pti.pti_service.dao;

import com.pti.pti_service.model.DeviceCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceCategoryRepository extends JpaRepository<DeviceCategory, Long> {
    Optional<DeviceCategory> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    List<DeviceCategory> findAllByOrderByNameAsc();
}