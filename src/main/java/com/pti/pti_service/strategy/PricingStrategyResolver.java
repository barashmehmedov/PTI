package com.pti.pti_service.strategy;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PricingStrategyResolver {

    private final List<PricingStrategy> strategies;

    public PricingStrategyResolver(List<PricingStrategy> strategies) {
        this.strategies = strategies;
    }

    public PricingStrategy resolve(boolean warranty) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(warranty))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Липсва стратегия за ценообразуване за warranty=" + warranty
                ));
    }
}