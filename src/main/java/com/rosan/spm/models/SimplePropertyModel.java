package com.rosan.spm.models;

import javafx.beans.property.*;

import java.time.LocalDate;

public class SimplePropertyModel {

    private IntegerProperty leaseId;
    private DoubleProperty leaseAmount;
    private ObjectProperty<LocalDate> leaseStartDate;
    private StringProperty leaseStatus;
    private IntegerProperty pendingPayments;

    private IntegerProperty propertyId;
    private StringProperty propertyName;

    private IntegerProperty tenantId;
    private StringProperty tenantName;
    private StringProperty tenantPhone;

    public SimplePropertyModel(int leaseId,double leaseAmount,LocalDate leaseStartDate,String leaseStatus,int pendingPayments,
                               int propertyId,String propertyName,int tenantId,String tenantName,String tenantPhone){
        this.leaseId = new SimpleIntegerProperty(leaseId);
        this.leaseAmount = new SimpleDoubleProperty(leaseAmount);
        this.leaseStartDate = new SimpleObjectProperty<>(leaseStartDate);
        this.leaseStatus = new SimpleStringProperty(leaseStatus);
        this.pendingPayments = new SimpleIntegerProperty(pendingPayments);
        this.propertyId = new SimpleIntegerProperty(propertyId);
        this.propertyName = new SimpleStringProperty(propertyName);
        this.tenantId = new SimpleIntegerProperty(tenantId);
        this.tenantName = new SimpleStringProperty(tenantName);
        this.tenantPhone = new SimpleStringProperty(tenantPhone);
    }

    public IntegerProperty getLeaseId() {
        return leaseId;
    }

    public DoubleProperty getLeaseAmount() {
        return leaseAmount;
    }

    public LocalDate getLeaseStartDateValue(){
        return leaseStartDate.get();
    }

    public ObjectProperty<LocalDate> getLeaseStartDate() {
        return leaseStartDate;
    }

    public StringProperty getLeaseStatus() {
        return leaseStatus;
    }

    public IntegerProperty getPendingPayments() {
        return pendingPayments;
    }

    public IntegerProperty getPropertyId() {
        return propertyId;
    }

    public StringProperty getPropertyName() {
        return propertyName;
    }

    public IntegerProperty getTenantId() {
        return tenantId;
    }

    public StringProperty getTenantName() {
        return tenantName;
    }

    public StringProperty getTenantPhone() {
        return tenantPhone;
    }
}
