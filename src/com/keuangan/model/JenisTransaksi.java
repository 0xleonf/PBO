package com.keuangan.model;

public enum JenisTransaksi {
    PEMASUKAN("Pemasukan", "Income"),
    PENGELUARAN("Pengeluaran", "Expense");

    // DB enum value kept in Indonesian for existing MySQL table compatibility
    private final String label;
    private final String displayLabel;

    JenisTransaksi(String label, String displayLabel) {
        this.label = label;
        this.displayLabel = displayLabel;
    }

    public String getLabel() {
        return label;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    @Override
    public String toString() {
        return displayLabel;
    }

    public static JenisTransaksi fromLabel(String label) {
        for (JenisTransaksi jenis : values()) {
            if (jenis.label.equalsIgnoreCase(label) || jenis.displayLabel.equalsIgnoreCase(label)) {
                return jenis;
            }
        }
        throw new IllegalArgumentException("Unknown transaction type: " + label);
    }
}
