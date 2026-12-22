package com.keuangan.model;

public enum JenisTransaksi {
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran");

    private final String label;

    JenisTransaksi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static JenisTransaksi fromLabel(String label) {
        for (JenisTransaksi jenis : values()) {
            if (jenis.label.equalsIgnoreCase(label)) {
                return jenis;
            }
        }
        throw new IllegalArgumentException("Jenis transaksi tidak dikenal: " + label);
    }
}
