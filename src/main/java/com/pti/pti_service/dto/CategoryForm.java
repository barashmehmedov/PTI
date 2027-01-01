package com.pti.pti_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CategoryForm {

    @NotBlank(message = "Наименованието на категорията е задължително.")
    @Size(max = 80, message = "Наименованието не може да надвишава 80 символа.")
    private String name;

    @Size(max = 255, message = "Описанието не може да надвишава 255 символа.")
    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}