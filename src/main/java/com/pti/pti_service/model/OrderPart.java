package com.pti.pti_service.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
        name = "order_parts",
        uniqueConstraints = @UniqueConstraint(columnNames = {"order_id", "part_id"})
)
public class OrderPart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private ServiceOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "part_id", nullable = false)
    private Part part;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "unit_price_at_use", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPriceAtUse;

    public OrderPart() {

    }

    public BigDecimal getLineTotal() {
        if (unitPriceAtUse == null) {
            return BigDecimal.ZERO;
        }
        return unitPriceAtUse.multiply(BigDecimal.valueOf(quantity));
    }

    public OrderPart(Long id, ServiceOrder order, Part part, int quantity, BigDecimal unitPriceAtUse) {
        this.order = order;
        this.part = part;
        this.quantity = quantity;
        this.unitPriceAtUse = unitPriceAtUse;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ServiceOrder getOrder() {
        return order;
    }

    public void setOrder(ServiceOrder order) {
        this.order = order;
    }

    public Part getPart() {
        return part;
    }

    public void setPart(Part part) {
        this.part = part;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPriceAtUse() {
        return unitPriceAtUse;
    }

    public void setUnitPriceAtUse(BigDecimal unitPriceAtUse) {
        this.unitPriceAtUse = unitPriceAtUse;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderPart other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}