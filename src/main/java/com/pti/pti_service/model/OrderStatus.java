package com.pti.pti_service.model;

public enum OrderStatus {
    RECEIVED,
    DIAGNOSING,
    AWAITING_APPROVAL,
    APPROVED,
    REJECTED,
    IN_REPAIR,
    TESTED,
    READY_FOR_PICKUP,
    DELIVERED,
    RETURNED_UNREPAIRED
}