package com.jasonstanl3y.helloworld;

import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.regex.Pattern;

/** Unit conversions in the order of ConversionActivity's resource labels. */
public final class ConversionEngine {
    public static final int COUNT = 40;

    private static final double POUND_KG = 0.45359237;
    private static final double FOOT_M = 0.3048;
    private static final double MILE_M = 1609.344;
    private static final double[] FACTORS = {
        2.54, 1.0 / 2.54, 0.1, 1.0 / FOOT_M,
        1.0 / 3.0, 0.9144, 3.0, FOOT_M / MILE_M,
        5280.0, MILE_M / 1000.0, 1000.0 / MILE_M,
        Double.NaN, Double.NaN,
        2.0, 2.0, 4.0, 1.0 / 16.0, 1.0 / POUND_KG, POUND_KG,
        1.0 / 16.0, 1000.0 / 29.5735295625, 1.0 / 3.0,
        2000.0, 1.0 / 4.0, 1.0 / 24.0, 1.0 / 7.0,
        7.0 / (365.2425 / 12.0), 1.0 / 12.0, 10.0, 100.0,
        FOOT_M, 1.0 / FOOT_M, 1.0 / (FOOT_M * FOOT_M * FOOT_M),
        1.0 / (2.54 * 2.54 * 2.54), 1000000000.0 / 6894.757293168,
        100.0, 3.386389, 1.0 / 60.0, 1.0 / 60.0, Double.NaN
    };

    private ConversionEngine() {}

    private static double finite(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("A finite number is required");
        }
        return value == 0.0 ? 0.0 : value;
    }

    public static double convert(int index, double value) {
        if (index < 0 || index >= COUNT) {
            throw new IllegalArgumentException("Unknown conversion");
        }
        finite(value);
        final double result;
        switch (index) {
            case 11: result = (value - 32.0) * (5.0 / 9.0); break;
            case 12: result = value * (9.0 / 5.0) + 32.0; break;
            case 39: result = value - 273.15; break;
            default: result = value * FACTORS[index]; break;
        }
        return finite(result);
    }

    /** Accept a plain or scientific decimal, with either '.' or the active locale's decimal separator.
     * Grouping separators are intentionally not accepted. */
    public static double parseInput(String text, Locale locale) {
        if (text == null || locale == null) throw new IllegalArgumentException("Missing input");
        String value = text.trim().replace('\u2212', '-');
        char decimal = DecimalFormatSymbols.getInstance(locale).getDecimalSeparator();
        if (decimal != '.') {
            if (value.indexOf(decimal) >= 0 && value.indexOf('.') >= 0) {
                throw new IllegalArgumentException("Ambiguous decimal separators");
            }
            value = value.replace(decimal, '.');
        }
        if (!value.matches("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?")) {
            throw new IllegalArgumentException("Enter a valid decimal number");
        }
        return finite(Double.parseDouble(value));
    }

    public static String format(double value, Locale locale) {
        char decimal = DecimalFormatSymbols.getInstance(locale).getDecimalSeparator();
        return Double.toString(finite(value)).replace('.', decimal);
    }

    /** Split only the localized standalone separator. Never index a missing second label. */
    public static String[] splitLabels(String label, String separator) {
        String safe = label == null ? "" : label.trim();
        if (separator == null || separator.trim().isEmpty()) return new String[] { safe, "" };
        String[] pair = safe.split("\\s+" + Pattern.quote(separator.trim()) + "\\s+", 2);
        if (pair.length != 2 || pair[0].trim().isEmpty() || pair[1].trim().isEmpty()) {
            return new String[] { safe, "" };
        }
        return new String[] { pair[0].trim(), pair[1].trim() };
    }
}
