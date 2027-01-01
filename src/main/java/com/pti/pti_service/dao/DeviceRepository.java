package com.pti.pti_service.dao;

import com.pti.pti_service.model.Device;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findBySerialNumberIgnoreCase(String serialNumber);
    boolean existsBySerialNumberIgnoreCase(String serialNumber);
    List<Device> findByClientIdOrderByRegisteredAtDesc(Long clientId);
}