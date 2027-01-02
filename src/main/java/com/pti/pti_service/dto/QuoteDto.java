package com.pti.pti_service.dto;

import com.pti.pti_service.model.QuoteStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record QuoteDto(
        Long id,
        BigDecimal laborCost,
        BigDecimal partsCost,
        BigDecimal totalCost,
        QuoteStatus status,
        String statusLabel,
        String notes,
        String clientComment,
        LocalDateTime createdAt,
        LocalDateTime respondedAt
) {}