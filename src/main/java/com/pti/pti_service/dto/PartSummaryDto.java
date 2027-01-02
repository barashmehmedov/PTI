package com.pti.pti_service.dto;

import java.math.BigDecimal;

public record PartSummaryDto(
        Long id,
        String sku,
        String name,
        BigDecimal unitPrice,
        int stockQty
) {}