package com.sembako.inventori.util;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class CurrencyUtils {

    
    private static final Locale LOCALE_ID = new Locale("id", "ID");

    
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(LOCALE_ID);

    
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("dd MMM yyyy, HH:mm", LOCALE_ID);

    
    private static final SimpleDateFormat DATE_SHORT_FORMAT =
            new SimpleDateFormat("dd MMM yyyy", LOCALE_ID);

    
    public static String formatRupiah(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }

    
    public static String formatRupiahSimple(double amount) {
        NumberFormat format = NumberFormat.getInstance(LOCALE_ID);
        format.setMaximumFractionDigits(0);
        return "Rp " + format.format(amount);
    }

    
    public static String formatDate(long timestamp) {
        return DATE_FORMAT.format(new Date(timestamp));
    }

    
    public static String formatDateShort(long timestamp) {
        return DATE_SHORT_FORMAT.format(new Date(timestamp));
    }

    
    public static String formatQuantity(int quantity) {
        return quantity + " pcs";
    }

    
    public static double parseRupiah(String formattedString) {
        if (formattedString == null || formattedString.isEmpty()) return 0;
        String cleanString = formattedString.replaceAll("[^\\d]", "");
        if (cleanString.isEmpty()) return 0;
        return Double.parseDouble(cleanString);
    }
}
