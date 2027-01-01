package com.pti.pti_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClientForm {

    @NotBlank(message = "Потребителското име е задължително.")
    @Size(min = 3, max = 60, message = "Потребителското име трябва да е между 3 и 60 символа.")
    private String username;

    @NotBlank(message = "Имейлът е задължителен.")
    @Email(message = "Въведете валиден имейл адрес.")
    @Size(max = 120)
    private String email;

    @NotBlank(message = "Пълното име е задължително.")
    @Size(min = 2, max = 120, message = "Името трябва да е между 2 и 120 символа.")
    private String fullName;

    @Size(max = 30, message = "Телефонът не може да надвишава 30 символа.")
    private String phone;

    @NotBlank(message = "Първоначалната парола е задължителна.")
    @Size(min = 6, max = 72, message = "Паролата трябва да е поне 6 символа.")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}