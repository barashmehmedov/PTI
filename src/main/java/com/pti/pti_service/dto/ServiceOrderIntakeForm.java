package com.pti.pti_service.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class ServiceOrderIntakeForm {

    @NotBlank(message = "Серийният номер е задължителен.")
    @Size(max = 100, message = "Серийният номер не може да надвишава 100 символа.")
    private String serialNumber;

    @NotNull(message = "Изберете клиент.")
    private Long clientId;

    @NotNull(message = "Изберете категория устройство.")
    private Long categoryId;

    @NotBlank(message = "Марката е задължителна.")
    @Size(max = 80, message = "Марката не може да надвишава 80 символа.")
    private String brand;

    @NotBlank(message = "Моделът е задължителен.")
    @Size(max = 100, message = "Моделът не може да надвишава 100 символа.")
    private String model;

    @Size(max = 255, message = "Комплектовката не може да надвишава 255 символа.")
    private String accessories;

    @NotBlank(message = "Опишете дефекта.")
    @Size(max = 2000, message = "Описанието е твърде дълго.")
    private String reportedDefect;

    private boolean warranty;

    @NotNull(message = "Въведете срок за изпълнение.")
    @FutureOrPresent(message = "Срокът не може да е в миналото.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate = LocalDate.now().plusDays(5);

    private Long technicianId;

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getAccessories() { return accessories; }
    public void setAccessories(String accessories) { this.accessories = accessories; }
    public String getReportedDefect() { return reportedDefect; }
    public void setReportedDefect(String reportedDefect) { this.reportedDefect = reportedDefect; }
    public boolean isWarranty() { return warranty; }
    public void setWarranty(boolean warranty) { this.warranty = warranty; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Long getTechnicianId() { return technicianId; }
    public void setTechnicianId(Long technicianId) { this.technicianId = technicianId; }
}