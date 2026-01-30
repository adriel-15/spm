package com.rosan.spm.entities;

import java.time.LocalDate;

public class Payment {

    private Integer id;
    private Lease lease;
    private LocalDate paidDate;
    private Double amount;

    public Payment() {
    }

    public Payment(Integer id, Lease lease, LocalDate paidDate, Double amount) {
        this.id = id;
        this.lease = lease;
        this.paidDate = paidDate;
        this.amount = amount;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Lease getLease() {
        return lease;
    }

    public void setLease(Lease lease) {
        this.lease = lease;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public void setPaidDate(LocalDate paidDate) {
        this.paidDate = paidDate;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", paidDate=" + paidDate +
                ", leaseId=" + lease.getId()+
                ", amount=" + amount +
                '}';
    }
}
