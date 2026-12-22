package com.keuangan.dao;

import com.keuangan.model.RingkasanKeuangan;
import com.keuangan.model.Transaksi;

import java.sql.SQLException;
import java.util.List;

public interface TransaksiDAO {
    void insert(Transaksi transaksi) throws SQLException;
    void update(Transaksi transaksi) throws SQLException;
    void delete(int id) throws SQLException;
    List<Transaksi> findAll(String filterJenis, String keyword) throws SQLException;
    RingkasanKeuangan getRingkasan() throws SQLException;
}
