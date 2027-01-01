package com.pti.pti_service.dto;

public record DeviceLookupResult(
        Long deviceId,
        String serialNumber,
        Long categoryId,
        String categoryName,
        String brand,
        String model,
        Long clientId,
        String clientName,
        long previousOrderCount
) {}