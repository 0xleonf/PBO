package com.keuangan.dao;

import com.keuangan.config.DatabaseConfig;
import com.keuangan.model.JenisTransaksi;
import com.keuangan.model.RingkasanKeuangan;
import com.keuangan.model.Transaksi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAOImpl implements TransaksiDAO {

    @Override
    public void insert(Transaksi transaksi) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, jenis, kategori, keterangan, nominal) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, Date.valueOf(transaksi.getTanggal()));
                ps.setString(2, transaksi.getJenis().getLabel());
                ps.setString(3, transaksi.getKategori());
                ps.setString(4, transaksi.getKeterangan());
                ps.setBigDecimal(5, transaksi.getNominal());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        transaksi.setId(rs.getInt(1));
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void update(Transaksi transaksi) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal = ?, jenis = ?, kategori = ?, keterangan = ?, nominal = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(transaksi.getTanggal()));
                ps.setString(2, transaksi.getJenis().getLabel());
                ps.setString(3, transaksi.getKategori());
                ps.setString(4, transaksi.getKeterangan());
                ps.setBigDecimal(5, transaksi.getNominal());
                ps.setInt(6, transaksi.getId());
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<Transaksi> findAll(String filterJenis, String keyword) throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT id, tanggal, jenis, kategori, keterangan, nominal FROM transaksi WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (filterJenis != null && !filterJenis.equalsIgnoreCase("Semua")) {
            sql.append(" AND jenis = ?");
            params.add(filterJenis);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (LOWER(kategori) LIKE ? OR LOWER(keterangan) LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }

        sql.append(" ORDER BY tanggal DESC, id DESC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi t = new Transaksi();
                    t.setId(rs.getInt("id"));
                    t.setTanggal(rs.getDate("tanggal").toLocalDate());
                    t.setJenis(JenisTransaksi.fromLabel(rs.getString("jenis")));
                    t.setKategori(rs.getString("kategori"));
                    t.setKeterangan(rs.getString("keterangan"));
                    t.setNominal(rs.getBigDecimal("nominal"));
                    list.add(t);
                }
            }
        }
        return list;
    }

    @Override
    public RingkasanKeuangan getRingkasan() throws SQLException {
        String sql = "SELECT " +
                     "COALESCE(SUM(CASE WHEN jenis = 'Pemasukan' THEN nominal ELSE 0 END), 0) AS total_pemasukan, " +
                     "COALESCE(SUM(CASE WHEN jenis = 'Pengeluaran' THEN nominal ELSE 0 END), 0) AS total_pengeluaran " +
                     "FROM transaksi";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal pemasukan = rs.getBigDecimal("total_pemasukan");
                BigDecimal pengeluaran = rs.getBigDecimal("total_pengeluaran");
                return new RingkasanKeuangan(pemasukan, pengeluaran);
            }
        }
        return new RingkasanKeuangan(BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
