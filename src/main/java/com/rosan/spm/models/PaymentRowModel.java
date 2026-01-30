package com.rosan.spm.models;

import javafx.beans.property.*;

import java.time.LocalDate;
import java.time.YearMonth;

public class PaymentRowModel {

    private final ObjectProperty<YearMonth> yearMonth;
    private final ObjectProperty<LocalDate> paymentDate;
    private final DoubleProperty amount;
    private final BooleanProperty paid;

    public PaymentRowModel(
            YearMonth yearMonth,
            LocalDate paymentDate,
            double amount,
            boolean paid
    ) {
        this.yearMonth = new SimpleObjectProperty<>(yearMonth);
        this.paymentDate = new SimpleObjectProperty<>(paymentDate);
        this.amount = new SimpleDoubleProperty(amount);
        this.paid = new SimpleBooleanProperty(paid);
    }

    public YearMonth getYearMonth() {
        return yearMonth.get();
    }

    public ObjectProperty<YearMonth> yearMonthProperty() {
        return yearMonth;
    }

    public BooleanProperty paidProperty() {
        return paid;
    }

    public DoubleProperty amountProperty() {
        return amount;
    }

    public ObjectProperty<LocalDate> paymentDateProperty() {
        return paymentDate;
    }

}
