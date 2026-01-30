package com.rosan.spm.util;

import com.rosan.spm.entities.Lease;
import com.rosan.spm.entities.Payment;
import com.rosan.spm.entities.Property;
import com.rosan.spm.entities.Tenant;
import com.rosan.spm.models.AddPropertyModel;
import com.rosan.spm.models.EditPropertyModel;
import com.rosan.spm.models.PropertyDisplayModel;
import com.rosan.spm.models.SimplePropertyModel;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;

public class Mapper {

    public PropertyDisplayModel toPropertyDisplayModel(Lease lease, List<Payment> payments){

        LocalDate start = lease.getStartDate()
                .with(TemporalAdjusters.lastDayOfMonth());

        LocalDate today = LocalDate.now();

        int expectedPayments = 0; // -1 to not count the first move tenant move in or 0 to count the first month
        LocalDate dueDate = start;

        // count valid due dates until today
        while (!dueDate.isAfter(today)) {
            expectedPayments++;
            dueDate = dueDate.plusMonths(1); // ensures 31 → 30/28 logic automatically
        }

        int actualPayments = payments.size();
        int pendingPayments = Math.max(0, expectedPayments - actualPayments);

        String paymentStatus = (payments.size() < expectedPayments)
                ? "pagos pendientes"
                : "pagos al dia";

        NumberFormat currencyFormat = NumberFormat.getNumberInstance(
                new Locale("es", "DO") // Dominican format
        );
        currencyFormat.setMinimumFractionDigits(2);
        currencyFormat.setMaximumFractionDigits(2);

        String formattedAmount = "RD$ " + currencyFormat.format(lease.getAmount());

        return new PropertyDisplayModel(
                lease.getProperty().getName(),
                formattedAmount,
                lease.getTenant().getId(),
                lease.getTenant().getName(),
                lease.getTenant().getPhone(),
                lease.getId(),
                paymentStatus,
                pendingPayments,
                lease.getProperty().getId()
        );
    }

    public Lease toLease(AddPropertyModel model){

        Property property = new Property();
        property.setName(model.getPropertyName());

        Tenant tenant = new Tenant();
        tenant.setName(model.getTenantName());
        tenant.setPhone(model.getTenantPhone());

        Lease lease = new Lease();
        lease.setAmount(model.getLeaseAmount());
        lease.setProperty(property);
        lease.setTenant(tenant);
        lease.setStartDate(model.getStartDate());
        lease.setCreatedAt(LocalDateTime.now());

        return lease;
    }

    public EditPropertyModel toEditPropertyModel(Lease lease){
        var result = new EditPropertyModel(lease.getId());
        result.setPropertyName(lease.getProperty().getName());
        result.setTenantName(lease.getTenant().getName());
        result.setTenantPhone(lease.getTenant().getPhone());
        result.setStartDate(lease.getStartDate());
        result.setLeaseAmount(lease.getAmount());

        return result;
    }

    public SimplePropertyModel toSimplePropertyModel(Lease lease,List<Payment> payments){
        LocalDate start = lease.getStartDate();
        LocalDate today = LocalDate.now();

        int expectedPayments = -1; // -1 to not count the first move tenant move in or 0 to count the first month
        LocalDate dueDate = start;

        // count valid due dates until today
        while (!dueDate.isAfter(today)) {
            expectedPayments++;
            dueDate = dueDate.plusMonths(1); // ensures 31 → 30/28 logic automatically
        }

        int actualPayments = payments.size();
        int pendingPayments = Math.max(0, expectedPayments - actualPayments);

        String paymentStatus = (payments.size() < expectedPayments)
                ? "pagos pendientes"
                : "pagos al dia";

        return new SimplePropertyModel(
                lease.getId(),
                lease.getAmount(),
                lease.getStartDate(),
                paymentStatus,
                pendingPayments,
                lease.getProperty().getId(),
                lease.getProperty().getName(),
                lease.getTenant().getId(),
                lease.getTenant().getName(),
                lease.getTenant().getPhone()
        );
    }
}
