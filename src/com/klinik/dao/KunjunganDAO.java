package com.klinik.dao;

import com.klinik.config.DatabaseConnection;
import com.klinik.model.Kunjungan;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola operasi CRUD pada tabel kunjungan (rekam medis).
 */
public class KunjunganDAO implements CrudDAO<Kunjungan> {

    private static final String BASE_SELECT =
        "SELECT k.id_kunjungan, k.id_pasien, k.id_dokter, k.tanggal_kunjungan, " +
        "       k.keluhan, k.diagnosa, k.tindakan_obat, k.biaya, " +
        "       p.no_rm, p.nama AS nama_pasien, d.nama AS nama_dokter, d.spesialis " +
        "FROM kunjungan k " +
        "JOIN pasien p ON k.id_pasien = p.id_pasien " +
        "JOIN dokter d ON k.id_dokter = d.id_dokter ";

    @Override
    public boolean insert(Kunjungan kunjungan) throws SQLException {
        String sql = "INSERT INTO kunjungan (id_pasien, id_dokter, tanggal_kunjungan, keluhan, diagnosa, tindakan_obat, biaya) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, kunjungan.getIdPasien());
            ps.setInt(2, kunjungan.getIdDokter());
            ps.setDate(3, Date.valueOf(kunjungan.getTanggalKunjungan()));
            ps.setString(4, kunjungan.getKeluhan());
            ps.setString(5, kunjungan.getDiagnosa());
            ps.setString(6, kunjungan.getTindakanObat());
            ps.setBigDecimal(7, kunjungan.getBiaya());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        kunjungan.setIdKunjungan(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(Kunjungan kunjungan) throws SQLException {
        String sql = "UPDATE kunjungan SET id_pasien = ?, id_dokter = ?, tanggal_kunjungan = ?, " +
                     "keluhan = ?, diagnosa = ?, tindakan_obat = ?, biaya = ? WHERE id_kunjungan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kunjungan.getIdPasien());
            ps.setInt(2, kunjungan.getIdDokter());
            ps.setDate(3, Date.valueOf(kunjungan.getTanggalKunjungan()));
            ps.setString(4, kunjungan.getKeluhan());
            ps.setString(5, kunjungan.getDiagnosa());
            ps.setString(6, kunjungan.getTindakanObat());
            ps.setBigDecimal(7, kunjungan.getBiaya());
            ps.setInt(8, kunjungan.getIdKunjungan());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kunjungan WHERE id_kunjungan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Kunjungan> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY k.tanggal_kunjungan DESC, k.id_kunjungan DESC";
        List<Kunjungan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Kunjungan> findRecent(int limit) throws SQLException {
        String sql = BASE_SELECT + "ORDER BY k.tanggal_kunjungan DESC, k.id_kunjungan DESC LIMIT ?";
        List<Kunjungan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Kunjungan> search(String keyword) throws SQLException {
        String sql = BASE_SELECT +
            "WHERE p.no_rm LIKE ? OR p.nama LIKE ? OR d.nama LIKE ? " +
            "OR k.keluhan LIKE ? OR k.diagnosa LIKE ? " +
            "ORDER BY k.tanggal_kunjungan DESC, k.id_kunjungan DESC";
        List<Kunjungan> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM kunjungan";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public BigDecimal getTotalPendapatan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(biaya), 0) FROM kunjungan";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    private Kunjungan mapRow(ResultSet rs) throws SQLException {
        Date tgl = rs.getDate("tanggal_kunjungan");
        Kunjungan k = new Kunjungan(
            rs.getInt("id_kunjungan"),
            rs.getInt("id_pasien"),
            rs.getInt("id_dokter"),
            tgl != null ? tgl.toLocalDate() : null,
            rs.getString("keluhan"),
            rs.getString("diagnosa"),
            rs.getString("tindakan_obat"),
            rs.getBigDecimal("biaya")
        );
        k.setNoRmPasien(rs.getString("no_rm"));
        k.setNamaPasien(rs.getString("nama_pasien"));
        k.setNamaDokter(rs.getString("nama_dokter"));
        k.setSpesialisDokter(rs.getString("spesialis"));
        return k;
    }
}
