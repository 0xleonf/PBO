package com.keuangan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaksi {
    private int id;
    private LocalDate tanggal;
    private JenisTransaksi jenis;
    private String kategori;
    private String keterangan;
    private BigDecimal nominal;

    public Transaksi() {
    }

    public Transaksi(LocalDate tanggal, JenisTransaksi jenis, String kategori, String keterangan, BigDecimal nominal) {
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.kategori = kategori;
        this.keterangan = keterangan;
        this.nominal = nominal;
    }

    public Transaksi(int id, LocalDate tanggal, JenisTransaksi jenis, String kategori, String keterangan, BigDecimal nominal) {
        this.id = id;
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.kategori = kategori;
        this.keterangan = keterangan;
        this.nominal = nominal;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public JenisTransaksi getJenis() {
        return jenis;
    }

    public void setJenis(JenisTransaksi jenis) {
        this.jenis = jenis;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public void setNominal(BigDecimal nominal) {
        this.nominal = nominal;
    }
}
