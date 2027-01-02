package com.pti.pti_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class OrderPartForm {

    @NotNull(message = "Изберете резервна част.")
    private Long partId;

    @NotNull(message = "Въведете количество.")
    @Min(value = 1, message = "Количеството трябва да е поне 1.")
    private Integer quantity = 1;

    public Long getPartId() { return partId; }
    public void setPartId(Long partId) { this.partId = partId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}