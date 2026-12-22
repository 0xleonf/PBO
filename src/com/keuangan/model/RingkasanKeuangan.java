package com.keuangan.model;

import java.math.BigDecimal;

public class RingkasanKeuangan {
    private final BigDecimal totalPemasukan;
    private final BigDecimal totalPengeluaran;
    private final BigDecimal saldo;

    public RingkasanKeuangan(BigDecimal totalPemasukan, BigDecimal totalPengeluaran) {
        this.totalPemasukan = totalPemasukan != null ? totalPemasukan : BigDecimal.ZERO;
        this.totalPengeluaran = totalPengeluaran != null ? totalPengeluaran : BigDecimal.ZERO;
        this.saldo = this.totalPemasukan.subtract(this.totalPengeluaran);
    }

    public BigDecimal getTotalPemasukan() {
        return totalPemasukan;
    }

    public BigDecimal getTotalPengeluaran() {
        return totalPengeluaran;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }
}
