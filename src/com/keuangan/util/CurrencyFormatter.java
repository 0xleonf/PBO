package com.keuangan.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CurrencyFormatter {
    private static final DecimalFormat RUPIAH_FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.of("id", "ID"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        RUPIAH_FORMAT = new DecimalFormat("#,##0", symbols);
    }

    public static String formatRupiah(BigDecimal amount) {
        if (amount == null) {
            return "Rp 0";
        }
        boolean negative = amount.compareTo(BigDecimal.ZERO) < 0;
        BigDecimal abs = amount.abs();
        String formatted = "Rp " + RUPIAH_FORMAT.format(abs);
        return negative ? "-" + formatted : formatted;
    }

    public static BigDecimal parseNominal(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Nominal tidak boleh kosong.");
        }
        // Hapus "Rp", spasi, dan pemisah ribuan titik jika user mengetik format 100.000
        String cleaned = text.trim()
            .replace("Rp", "")
            .replace("rp", "")
            .replace(" ", "")
            .replace(".", "")
            .replace(",", ".");

        BigDecimal value = new BigDecimal(cleaned);
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0.");
        }
        return value;
    }
}
