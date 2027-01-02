package com.pti.pti_service.dto;

import com.pti.pti_service.model.TestResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TestResultForm {

    @NotNull(message = "Изберете резултат от теста.")
    private TestResult testResult;

    @Size(max = 2000, message = "Бележките от теста са твърде дълги.")
    private String testNotes;

    public TestResult getTestResult() { return testResult; }
    public void setTestResult(TestResult testResult) { this.testResult = testResult; }
    public String getTestNotes() { return testNotes; }
    public void setTestNotes(String testNotes) { this.testNotes = testNotes; }
}