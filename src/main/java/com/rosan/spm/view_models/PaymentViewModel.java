package com.rosan.spm.view_models;

import com.rosan.spm.entities.Payment;
import com.rosan.spm.models.PaymentRowModel;
import com.rosan.spm.models.SimplePropertyModel;
import com.rosan.spm.services.PropertyService;
import com.rosan.spm.views.HomeView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PaymentViewModel {

    private final PropertyService propertyService;
    private final ObservableList<PaymentRowModel> payments;
    private final SimplePropertyModel property;

    public PaymentViewModel(PropertyService propertyService,int leaseId){
        this.propertyService = propertyService;
        this.property = propertyService.getPropertyById(leaseId);
        this.payments = FXCollections.observableArrayList();
        loadPayments(leaseId);
    }

    private void loadPayments(int leaseId) {
        payments.clear();

        List<Payment> leasePayments =
                propertyService.getPaymentsByListId(leaseId);

        Map<YearMonth, Payment> paymentMap = leasePayments.stream()
                .collect(Collectors.toMap(
                        p -> YearMonth.from(p.getPaidDate()),
                        p -> p
                ));

        LocalDate leaseStart = property.getLeaseStartDateValue();
        YearMonth start = YearMonth.from(leaseStart);

        YearMonth lastPaymentMonth = leasePayments.stream()
                .map(p -> YearMonth.from(p.getPaidDate()))
                .max(YearMonth::compareTo)
                .orElse(start.minusMonths(1));

        YearMonth now = YearMonth.now();
        YearMonth end = lastPaymentMonth.isAfter(now) ? lastPaymentMonth : now;

        double monthlyAmount = property.getLeaseAmount().get();

        for (YearMonth ym = start; !ym.isAfter(end); ym = ym.plusMonths(1)) {

            Payment existing = paymentMap.get(ym);

            // 📅 ALWAYS last day of month
            LocalDate paymentDate = ym.atEndOfMonth();

            double amountToPay;

            if (existing != null) {
                // Already paid → keep original amount
                amountToPay = existing.getAmount();
            } else if (ym.equals(start)) {
                // 🧮 FIRST MONTH → prorated
                int daysInMonth = ym.lengthOfMonth();
                int startDay = leaseStart.getDayOfMonth();
                int daysOccupied = daysInMonth - startDay;
                double dailyRate = monthlyAmount / daysInMonth;
                amountToPay = Math.round(dailyRate * daysOccupied * 100.0) / 100.0;
            } else {
                // 💰 NORMAL MONTH
                amountToPay = monthlyAmount;
            }

            PaymentRowModel row = new PaymentRowModel(
                    ym,
                    paymentDate,
                    amountToPay,
                    existing != null
            );

            row.paidProperty().addListener((obs, oldVal, newVal) -> {
                onPaymentToggled(row);
            });

            payments.add(row);
        }

        sortPaymentsDesc();
    }

    private void sortPaymentsDesc() {
        FXCollections.sort(
                payments,
                (a, b) -> b.getYearMonth().compareTo(a.getYearMonth())
        );
    }

    public void onAddNextMonth() {

        YearMonth base;

        if (payments.isEmpty()) {
            base = YearMonth.from(property.getLeaseStartDateValue());
        } else {
            base = payments.stream()
                    .map(PaymentRowModel::getYearMonth)
                    .max(YearMonth::compareTo)
                    .orElse(YearMonth.from(property.getLeaseStartDateValue()));
        }

        YearMonth next = base.plusMonths(1);

        int startDay = property.getLeaseStartDateValue().getDayOfMonth();
        int validDay = Math.min(startDay, next.lengthOfMonth());
        LocalDate paymentDate = next.atDay(validDay).with(TemporalAdjusters.lastDayOfMonth());

        PaymentRowModel row = new PaymentRowModel(
                next,
                paymentDate,
                property.getLeaseAmount().get(),
                false // NOT paid yet
        );

        row.paidProperty().addListener((obs, oldVal, newVal) -> {
            onPaymentToggled(row);
        });

        payments.add(row);

        sortPaymentsDesc();
    }

    public ObservableList<PaymentRowModel> getPayments() {
        return payments;
    }

    public SimplePropertyModel getProperty() {
        return property;
    }

    public void onPaymentToggled(PaymentRowModel row) {
        if (row.paidProperty().get()) {
            propertyService.createPayment(property.getLeaseId().get(), row);
        } else {
            propertyService.deletePayment(property.getLeaseId().get(), row);
        }
    }

    public void onGoHomeClick(Stage stage){
        HomeViewModel homeViewModel = new HomeViewModel(propertyService);
        HomeView homeView = new HomeView(homeViewModel);
        homeView.start(stage);
    }
}
