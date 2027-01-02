package com.pti.pti_service.strategy;

import java.math.BigDecimal;

public record PricingCalculation(
        BigDecimal laborCost,
        BigDecimal partsCost,
        BigDecimal totalCost,
        boolean requiresClientApproval,
        String summaryNote
) {}