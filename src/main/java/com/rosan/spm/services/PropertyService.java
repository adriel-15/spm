package com.rosan.spm.services;

import com.rosan.spm.entities.Lease;
import com.rosan.spm.entities.Payment;
import com.rosan.spm.models.*;
import com.rosan.spm.dal.SpmDaoImpl;
import com.rosan.spm.util.Mapper;

import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;

public class PropertyService {

    private final SpmDaoImpl spmDaoImpl;
    private final Mapper mapper;

    public PropertyService(SpmDaoImpl spmDaoImpl, Mapper mapper){
        this.spmDaoImpl = spmDaoImpl;
        this.mapper = mapper;
    }

    public List<PropertyDisplayModel> getAll(){

        var leases = spmDaoImpl.findAllLeases();

        return leases.stream().map( lease -> {
            var payments = spmDaoImpl.findPaymentsByLeaseId(lease.getId());
            return mapper.toPropertyDisplayModel(lease,payments);
        }).toList();
    }

    public void addProperty(AddPropertyModel model){
        var lease = mapper.toLease(model);
        spmDaoImpl.saveLease(lease);
    }

    public EditPropertyModel getById(int leastId){
        var lease = spmDaoImpl.findLeaseById(leastId);
        return mapper.toEditPropertyModel(lease);
    }

    public void editProperty(EditPropertyModel model){
        //get lease
        var lease = spmDaoImpl.findLeaseById(model.getLeaseId());

        if(!Objects.equals(lease.getProperty().getName(),model.getPropertyName())){
            var property = lease.getProperty();
            property.setName(model.getPropertyName());
            spmDaoImpl.updateProperty(property);
        }

        if(!Objects.equals(lease.getTenant().getName(),model.getTenantName())
                || !Objects.equals(lease.getTenant().getPhone(),model.getTenantPhone())){
            var tenant = lease.getTenant();
            tenant.setName(model.getTenantName());
            tenant.setPhone(model.getTenantPhone());
            spmDaoImpl.updateTenant(tenant);
        }

        if(!Objects.equals(model.getLeaseAmount(), lease.getAmount())
                || !Objects.equals(model.getStartDate(), lease.getStartDate())){
            lease.setAmount(model.getLeaseAmount());
            lease.setStartDate(model.getStartDate());
            spmDaoImpl.updateLease(lease);

//            var payments = spmDaoImpl.findPaymentsByLeaseId(lease.getId());

//            for(Payment p:payments){
//                p.setAmount(model.getLeaseAmount());
//                spmDaoImpl.updatePayment(p);
//            }
        }

    }

    public void deleteProperty(int leastId){

        //first delete all the payments
        var payments = spmDaoImpl.findPaymentsByLeaseId(leastId);

        for (var payment:payments){
            spmDaoImpl.deletePayment(payment.getId());
        }

        //delete the least, tenant and property
        var least = spmDaoImpl.findLeaseById(leastId);

        int tenantId = least.getTenant().getId();
        int propertyId = least.getProperty().getId();

        spmDaoImpl.deleteLease(leastId);
        spmDaoImpl.deleteTenant(tenantId);
        spmDaoImpl.deleteProperty(propertyId);

    }

    public SimplePropertyModel getPropertyById(int id){
        var lease = spmDaoImpl.findLeaseById(id);
        var payments = spmDaoImpl.findPaymentsByLeaseId(id);
        return mapper.toSimplePropertyModel(lease,payments);
    }

    public List<Payment> getPaymentsByListId(int id){
        return spmDaoImpl.findPaymentsByLeaseId(id);
    }

    public void createPayment(int leaseId, PaymentRowModel model){

        var lease = new Lease();
        lease.setId(leaseId);

        var payment = new Payment();
        payment.setAmount(model.amountProperty().get());
        payment.setLease(lease);
        payment.setPaidDate(model.paymentDateProperty().get().with(TemporalAdjusters.lastDayOfMonth()));

        spmDaoImpl.savePayment(payment);
    }

    public void deletePayment(int leaseId, PaymentRowModel model){

        var payments = spmDaoImpl.findPaymentsByLeaseId(leaseId);

        var payment = payments.stream()
                .filter(p -> p.getPaidDate().equals(model.paymentDateProperty().get()))
                .findFirst();

        payment.ifPresent(p -> spmDaoImpl.deletePayment(p.getId()));

    }
}
