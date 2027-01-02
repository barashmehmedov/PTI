package com.pti.pti_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public final class HandoverProtocol {

    private final String protocolNumber;
    private final Long orderId;
    private final String outcomeLabel;
    private final boolean warranty;
    private final String clientName;
    private final String clientEmail;
    private final String clientPhone;
    private final String categoryName;
    private final String brand;
    private final String model;
    private final String serialNumber;
    private final String accessories;
    private final String reportedDefect;
    private final String diagnosticNotes;
    private final String testResultLabel;
    private final String testNotes;
    private final String receptionistName;
    private final String technicianName;
    private final LocalDateTime receivedAt;
    private final LocalDateTime completedAt;
    private final LocalDateTime deliveredAt;
    private final List<OrderPartDto> usedParts;
    private final BigDecimal usedPartsTotal;
    private final BigDecimal agreedTotalCost;
    private final String paymentNote;

    private HandoverProtocol(Builder b) {
        this.protocolNumber = Objects.requireNonNull(b.protocolNumber, "Липсва номер на протокол.");
        this.orderId = Objects.requireNonNull(b.orderId, "Липсва номер на заявка.");
        this.outcomeLabel = b.outcomeLabel;
        this.warranty = b.warranty;
        this.clientName = b.clientName;
        this.clientEmail = b.clientEmail;
        this.clientPhone = b.clientPhone;
        this.categoryName = b.categoryName;
        this.brand = b.brand;
        this.model = b.model;
        this.serialNumber = b.serialNumber;
        this.accessories = b.accessories;
        this.reportedDefect = b.reportedDefect;
        this.diagnosticNotes = b.diagnosticNotes;
        this.testResultLabel = b.testResultLabel;
        this.testNotes = b.testNotes;
        this.receptionistName = b.receptionistName;
        this.technicianName = b.technicianName;
        this.receivedAt = b.receivedAt;
        this.completedAt = b.completedAt;
        this.deliveredAt = b.deliveredAt;
        this.usedParts = List.copyOf(b.usedParts);
        this.usedPartsTotal = b.usedPartsTotal;
        this.agreedTotalCost = b.agreedTotalCost;
        this.paymentNote = b.paymentNote;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getProtocolNumber() { return protocolNumber; }
    public Long getOrderId() { return orderId; }
    public String getOutcomeLabel() { return outcomeLabel; }
    public boolean isWarranty() { return warranty; }
    public String getClientName() { return clientName; }
    public String getClientEmail() { return clientEmail; }
    public String getClientPhone() { return clientPhone; }
    public String getCategoryName() { return categoryName; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getSerialNumber() { return serialNumber; }
    public String getAccessories() { return accessories; }
    public String getReportedDefect() { return reportedDefect; }
    public String getDiagnosticNotes() { return diagnosticNotes; }
    public String getTestResultLabel() { return testResultLabel; }
    public String getTestNotes() { return testNotes; }
    public String getReceptionistName() { return receptionistName; }
    public String getTechnicianName() { return technicianName; }
    public LocalDateTime getReceivedAt() { return receivedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public List<OrderPartDto> getUsedParts() { return usedParts; }
    public BigDecimal getUsedPartsTotal() { return usedPartsTotal; }
    public BigDecimal getAgreedTotalCost() { return agreedTotalCost; }
    public String getPaymentNote() { return paymentNote; }

    public static final class Builder {
        private String protocolNumber;
        private Long orderId;
        private String outcomeLabel;
        private boolean warranty;
        private String clientName;
        private String clientEmail;
        private String clientPhone;
        private String categoryName;
        private String brand;
        private String model;
        private String serialNumber;
        private String accessories;
        private String reportedDefect;
        private String diagnosticNotes;
        private String testResultLabel;
        private String testNotes;
        private String receptionistName;
        private String technicianName;
        private LocalDateTime receivedAt;
        private LocalDateTime completedAt;
        private LocalDateTime deliveredAt;
        private List<OrderPartDto> usedParts = List.of();
        private BigDecimal usedPartsTotal = BigDecimal.ZERO;
        private BigDecimal agreedTotalCost = BigDecimal.ZERO;
        private String paymentNote;

        public Builder protocolNumber(String v) { this.protocolNumber = v; return this; }
        public Builder orderId(Long v) { this.orderId = v; return this; }
        public Builder outcomeLabel(String v) { this.outcomeLabel = v; return this; }
        public Builder warranty(boolean v) { this.warranty = v; return this; }
        public Builder clientName(String v) { this.clientName = v; return this; }
        public Builder clientEmail(String v) { this.clientEmail = v; return this; }
        public Builder clientPhone(String v) { this.clientPhone = v; return this; }
        public Builder categoryName(String v) { this.categoryName = v; return this; }
        public Builder brand(String v) { this.brand = v; return this; }
        public Builder model(String v) { this.model = v; return this; }
        public Builder serialNumber(String v) { this.serialNumber = v; return this; }
        public Builder accessories(String v) { this.accessories = v; return this; }
        public Builder reportedDefect(String v) { this.reportedDefect = v; return this; }
        public Builder diagnosticNotes(String v) { this.diagnosticNotes = v; return this; }
        public Builder testResultLabel(String v) { this.testResultLabel = v; return this; }
        public Builder testNotes(String v) { this.testNotes = v; return this; }
        public Builder receptionistName(String v) { this.receptionistName = v; return this; }
        public Builder technicianName(String v) { this.technicianName = v; return this; }
        public Builder receivedAt(LocalDateTime v) { this.receivedAt = v; return this; }
        public Builder completedAt(LocalDateTime v) { this.completedAt = v; return this; }
        public Builder deliveredAt(LocalDateTime v) { this.deliveredAt = v; return this; }
        public Builder usedParts(List<OrderPartDto> v) { this.usedParts = v != null ? v : List.of(); return this; }
        public Builder usedPartsTotal(BigDecimal v) { this.usedPartsTotal = v != null ? v : BigDecimal.ZERO; return this; }
        public Builder agreedTotalCost(BigDecimal v) { this.agreedTotalCost = v != null ? v : BigDecimal.ZERO; return this; }
        public Builder paymentNote(String v) { this.paymentNote = v; return this; }

        public HandoverProtocol build() {
            return new HandoverProtocol(this);
        }
    }
}