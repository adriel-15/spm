package com.rosan.spm.entities;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Lease {

    private Integer id;
    private Property property;
    private Tenant tenant;
    private LocalDate startDate;
    private Double amount;
    private LocalDate endDate;
    private LocalDateTime createdAt;

    public Lease() {
    }

    public Lease(Integer id, Property property, Tenant tenant, LocalDate startDate, Double amount, LocalDate endDate, LocalDateTime createdAt) {
        this.id = id;
        this.property = property;
        this.tenant = tenant;
        this.startDate = startDate;
        this.amount = amount;
        this.endDate = endDate;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Lease{" +
                "id=" + id +
                ", property=" + property +
                ", tenant=" + tenant +
                ", startDate=" + startDate +
                ", amount=" + amount +
                ", endDate=" + endDate +
                ", createdAt=" + createdAt +
                '}';
    }
}
