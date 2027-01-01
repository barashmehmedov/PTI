package com.pti.pti_service.dto;

import com.pti.pti_service.model.OrderStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record OrderSummaryDto(
        Long id,
        String serialNumber,
        String categoryName,
        String deviceDisplay,
        String clientName,
        String technicianName,
        boolean warranty,
        OrderStatus status,
        String statusLabel,
        LocalDate dueDate,
        LocalDateTime createdAt,
        boolean overdue
) {}