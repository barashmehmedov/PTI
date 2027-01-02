package com.pti.pti_service.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class PaidPricingStrategy implements PricingStrategy {

    @Override
    public boolean supports(boolean warranty) {
        return !warranty;
    }

    @Override
    public PricingCalculation calculate(BigDecimal laborCost, BigDecimal partsCost) {
        BigDecimal labor = scale(laborCost);
        BigDecimal parts = scale(partsCost);
        BigDecimal total = labor.add(parts).setScale(2, RoundingMode.HALF_UP);
        return new PricingCalculation(
                labor,
                parts,
                total,
                true,
                "Платен ремонт — изисква потвърждение от клиента преди стартиране."
        );
    }

    private BigDecimal scale(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}