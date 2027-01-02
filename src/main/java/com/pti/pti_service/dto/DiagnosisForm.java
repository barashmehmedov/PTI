package com.pti.pti_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DiagnosisForm {

    @NotBlank(message = "Бележките от диагностиката са задължителни.")
    @Size(max = 3000, message = "Текстът е твърде дълъг.")
    private String diagnosticNotes;

    public String getDiagnosticNotes() { return diagnosticNotes; }
    public void setDiagnosticNotes(String diagnosticNotes) { this.diagnosticNotes = diagnosticNotes; }
}