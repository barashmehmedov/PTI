package com.pti.pti_service.dto;

import java.time.LocalDateTime;

public record StatusHistoryDto(
        Long id,
        String fromStatusLabel,
        String toStatusLabel,
        String changedByName,
        String note,
        LocalDateTime changedAt
) {}