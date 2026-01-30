package com.rosan.spm.models;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class PropertyDisplayModel {

    private IntegerProperty propertyId;
    private StringProperty propertyName;
    private StringProperty propertyLease;

    private IntegerProperty tenantId;
    private StringProperty tenantName;
    private StringProperty tenantPhone;

    private IntegerProperty leaseId;
    private StringProperty leaseStatus;
    private IntegerProperty pendingPayments;

    public PropertyDisplayModel() {
    }

    public PropertyDisplayModel(
            String propertyName,
            String propertyLease,
            Integer tenantId,
            String tenantName,
            String tenantPhone,
            Integer leaseId,
            String leaseStatus,
            Integer pendingPayments,
            Integer propertyId)
    {
        this.propertyName = new SimpleStringProperty(propertyName);
        this.propertyLease = new SimpleStringProperty(propertyLease);
        this.tenantId = new SimpleIntegerProperty(tenantId);
        this.tenantName = new SimpleStringProperty(tenantName);
        this.tenantPhone = new SimpleStringProperty(tenantPhone);
        this.leaseId = new SimpleIntegerProperty(leaseId);
        this.leaseStatus = new SimpleStringProperty(leaseStatus);
        this.propertyId = new SimpleIntegerProperty(propertyId);
        this.pendingPayments = new SimpleIntegerProperty(pendingPayments);
    }

    public void setPropertyId(Integer propertyId) {
        this.propertyId.set(propertyId);
    }

    public void setPropertyName(String propertyName) {
        this.propertyName.set(propertyName);
    }

    public void setTenantId(Integer tenantId) {
        this.tenantId.set(tenantId);
    }

    public void setPropertyLease(String propertyLease) {
        this.propertyLease.set(propertyLease);
    }

    public void setTenantName(String tenantName) {
        this.tenantName.set(tenantName);
    }

    public void setTenantPhone(String tenantPhone) {
        this.tenantPhone.set(tenantPhone);
    }

    public void setLeaseId(Integer leaseId) {
        this.leaseId.set(leaseId);
    }

    public void setLeaseStatus(String leaseStatus) {
        this.leaseStatus.set(leaseStatus);
    }

    public void setPendingPayments(Integer pendingPayments) {
        this.pendingPayments.set(pendingPayments);
    }

    public Integer getPropertyId() {
        return propertyId.get();
    }

    public String getPropertyName() {
        return propertyName.get();
    }

    public String getPropertyLease() {
        return propertyLease.get();
    }

    public Integer getTenantId() {
        return tenantId.get();
    }

    public String getTenantName() {
        return tenantName.get();
    }

    public String getTenantPhone() {
        return tenantPhone.get();
    }

    public Integer getLeaseId() {
        return leaseId.get();
    }

    public String getLeaseStatus() {
        return leaseStatus.get();
    }

    public Integer getPendingPayments() {
        return pendingPayments.get();
    }

}
