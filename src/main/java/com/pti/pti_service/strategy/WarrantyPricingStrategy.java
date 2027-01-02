package com.pti.pti_service.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class WarrantyPricingStrategy implements PricingStrategy {

    @Override
    public boolean supports(boolean warranty) {
        return warranty;
    }

    @Override
    public PricingCalculation calculate(BigDecimal laborCost, BigDecimal partsCost) {
        BigDecimal zero = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return new PricingCalculation(
                zero,
                zero,
                zero,
                false,
                "Гаранционен ремонт — цената към клиента е 0.00 EUR, не се изисква потвърждение."
        );
    }
}