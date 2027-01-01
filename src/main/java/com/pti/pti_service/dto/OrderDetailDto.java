package com.pti.pti_service.dto;

import com.pti.pti_service.model.OrderStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDetailDto(
        Long id,
        Long deviceId,
        String serialNumber,
        Long categoryId,
        String categoryName,
        String brand,
        String model,
        String clientName,
        String clientEmail,
        String clientPhone,
        String receptionistName,
        Long technicianId,
        String technicianName,
        String accessories,
        String reportedDefect,
        boolean warranty,
        OrderStatus status,
        String statusLabel,
        boolean assignable,
        LocalDate dueDate,
        LocalDateTime createdAt,
        boolean overdue,
        long totalOrdersForDevice,
        List<StatusHistoryDto> history
) {}