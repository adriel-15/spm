package com.rosan.spm.models;

import javafx.beans.property.*;

import java.time.LocalDate;

public class EditPropertyModel {

    private int leaseId;
    private StringProperty propertyName;
    private StringProperty tenantName;
    private StringProperty tenantPhone;
    private ObjectProperty<LocalDate> startDate;
    private DoubleProperty leaseAmount;

    public EditPropertyModel(int leaseId) {
        this.leaseId = leaseId;
        this.propertyName = new SimpleStringProperty();
        this.tenantName = new SimpleStringProperty();
        this.tenantPhone = new SimpleStringProperty();
        this.startDate = new SimpleObjectProperty<>();
        this.leaseAmount = new SimpleDoubleProperty(0.0);
    }

    public int getLeaseId() {
        return leaseId;
    }

    public void setLeaseId(int leaseId) {
        this.leaseId = leaseId;
    }

    public String getPropertyName() {
        return propertyName.get();
    }

    public StringProperty propertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName.set(propertyName);
    }

    public String getTenantName() {
        return tenantName.get();
    }
    public StringProperty tenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName.set(tenantName);
    }

    public String getTenantPhone() {
        return tenantPhone.get();
    }

    public StringProperty tenantPhone() {
        return tenantPhone;
    }

    public void setTenantPhone(String tenantPhone) {
        this.tenantPhone.set(tenantPhone);
    }

    public LocalDate getStartDate() {
        return startDate.get();
    }

    public ObjectProperty<LocalDate> startDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate.set(startDate);
    }

    public Double getLeaseAmount() {
        return leaseAmount.get();
    }

    public DoubleProperty leaseAmount() {
        return this.leaseAmount;
    }

    public void setLeaseAmount(Double leaseAmount) {
        this.leaseAmount.set(leaseAmount);
    }

}
