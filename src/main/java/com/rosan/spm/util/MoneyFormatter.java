package com.rosan.spm.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class MoneyFormatter {
    private static final NumberFormat FORMAT;

    static {
        FORMAT = NumberFormat.getNumberInstance(new Locale("es", "DO"));
        FORMAT.setMinimumFractionDigits(2);
        FORMAT.setMaximumFractionDigits(2);
    }

    public static String rd(Number value) {
        return "RD$ " + FORMAT.format(value);
    }
}