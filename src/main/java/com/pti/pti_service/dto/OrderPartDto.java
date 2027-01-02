package com.pti.pti_service.dto;

import java.math.BigDecimal;

public record OrderPartDto(
        Long id,
        Long partId,
        String sku,
        String partName,
        int quantity,
        BigDecimal unitPriceAtUse,
        BigDecimal lineTotal
) {}