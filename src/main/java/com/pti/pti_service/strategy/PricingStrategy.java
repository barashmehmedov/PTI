package com.pti.pti_service.strategy;

import java.math.BigDecimal;

public interface PricingStrategy {
    boolean supports(boolean warranty);
    PricingCalculation calculate(BigDecimal laborCost, BigDecimal partsCost);
}