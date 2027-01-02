package com.pti.pti_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class PartForm {

    @NotBlank(message = "Каталожният номер (SKU) е задължителен.")
    @Size(max = 50, message = "SKU не може да надвишава 50 символа.")
    private String sku;

    @NotBlank(message = "Наименованието на частта е задължително.")
    @Size(max = 120, message = "Наименованието не може да надвишава 120 символа.")
    private String name;

    @NotNull(message = "Единичната цена е задължителна.")
    @DecimalMin(value = "0.00", message = "Цената не може да е отрицателна.")
    private BigDecimal unitPrice;

    @NotNull(message = "Наличното количество е задължително.")
    @Min(value = 0, message = "Количеството не може да е отрицателно.")
    private Integer stockQty = 0;

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public Integer getStockQty() { return stockQty; }
    public void setStockQty(Integer stockQty) { this.stockQty = stockQty; }
}