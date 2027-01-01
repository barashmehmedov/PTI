package com.pti.pti_service.dto;

import com.pti.pti_service.model.OrderStatus;

public final class OrderStatusLabels {

    private OrderStatusLabels() {
    }

    public static String label(OrderStatus status) {
        if (status == null) {
            return "—";
        }
        return switch (status) {
            case RECEIVED -> "Приета";
            case DIAGNOSING -> "Диагностика";
            case AWAITING_APPROVAL -> "Очаква потвърждение";
            case APPROVED -> "Потвърдена оферта";
            case REJECTED -> "Отказана оферта";
            case IN_REPAIR -> "В ремонт";
            case TESTED -> "Тествана";
            case READY_FOR_PICKUP -> "Готова за получаване";
            case DELIVERED -> "Предадена";
            case RETURNED_UNREPAIRED -> "Върната без ремонт";
        };
    }
}