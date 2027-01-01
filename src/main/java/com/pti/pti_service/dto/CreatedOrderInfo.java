package com.pti.pti_service.dto;

public record CreatedOrderInfo(
        Long orderId,
        String serialNumber,
        boolean repeatDevice,
        long previousOrderCount,
        String assignedTechnicianName
) {}