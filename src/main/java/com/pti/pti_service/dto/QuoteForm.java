package com.pti.pti_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class QuoteForm {

    @NotNull(message = "Въведете цена за труд.")
    @DecimalMin(value = "0.00", message = "Цената за труд не може да е отрицателна.")
    private BigDecimal laborCost = BigDecimal.ZERO;

    @NotNull(message = "Въведете цена за части.")
    @DecimalMin(value = "0.00", message = "Цената за части не може да е отрицателна.")
    private BigDecimal partsCost = BigDecimal.ZERO;

    @Size(max = 1500, message = "Бележката е твърде дълга.")
    private String notes;

    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }
    public BigDecimal getPartsCost() { return partsCost; }
    public void setPartsCost(BigDecimal partsCost) { this.partsCost = partsCost; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}