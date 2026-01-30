package com.rosan.spm.dal;

import com.rosan.spm.entities.Lease;
import com.rosan.spm.entities.Payment;
import com.rosan.spm.entities.Property;
import com.rosan.spm.entities.Tenant;

import java.util.List;

public interface SpmDao {
    // Property CRUD
    void saveProperty(Property property);
    void updateProperty(Property property);
    void deleteProperty(Integer id);
    List<Property> findAllProperties();
    Property findPropertyById(Integer id);

    // Tenant CRUD
    void saveTenant(Tenant tenant);
    void updateTenant(Tenant tenant);
    void deleteTenant(Integer id);
    List<Tenant> findAllTenants();
    Tenant findTenantById(Integer id);

    // Lease CRUD
    void saveLease(Lease lease);
    void updateLease(Lease lease);
    void deleteLease(Integer id);
    Lease findLeaseById(Integer id);
    List<Lease> findAllLeases(); // includes Property + Tenant in join

    // Payment CRUD
    void savePayment(Payment payment);
    void updatePayment(Payment payment);
    void deletePayment(Integer id);
    Payment findPaymentById(Integer id);
    List<Payment> findPaymentsByLeaseId(Integer leaseId);

    // Transaction API
    void begin();
    void commit();
    void rollback();
}
