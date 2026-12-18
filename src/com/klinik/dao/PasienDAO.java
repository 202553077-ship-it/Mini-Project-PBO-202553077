package com.klinik.dao;

import com.klinik.config.DatabaseConnection;
import com.klinik.model.Pasien;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola operasi CRUD pada tabel pasien.
 */
public class PasienDAO implements CrudDAO<Pasien> {

    @Override
    public boolean insert(Pasien pasien) throws SQLException {
        String sql = "INSERT INTO pasien (no_rm, nama, jenis_kelamin, tanggal_lahir, no_telepon, alamat) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pasien.getNoRm());
            ps.setString(2, pasien.getNama());
            ps.setString(3, pasien.getJenisKelamin());
            ps.setDate(4, Date.valueOf(pasien.getTanggalLahir()));
            ps.setString(5, pasien.getNoTelepon());
            ps.setString(6, pasien.getAlamat());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        pasien.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(Pasien pasien) throws SQLException {
        String sql = "UPDATE pasien SET no_rm = ?, nama = ?, jenis_kelamin = ?, " +
                     "tanggal_lahir = ?, no_telepon = ?, alamat = ? WHERE id_pasien = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pasien.getNoRm());
            ps.setString(2, pasien.getNama());
            ps.setString(3, pasien.getJenisKelamin());
            ps.setDate(4, Date.valueOf(pasien.getTanggalLahir()));
            ps.setString(5, pasien.getNoTelepon());
            ps.setString(6, pasien.getAlamat());
            ps.setInt(7, pasien.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM pasien WHERE id_pasien = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Pasien> findAll() throws SQLException {
        String sql = "SELECT id_pasien, no_rm, nama, jenis_kelamin, tanggal_lahir, no_telepon, alamat " +
                     "FROM pasien ORDER BY id_pasien DESC";
        List<Pasien> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<Pasien> search(String keyword) throws SQLException {
        String sql = "SELECT id_pasien, no_rm, nama, jenis_kelamin, tanggal_lahir, no_telepon, alamat " +
                     "FROM pasien WHERE no_rm LIKE ? OR nama LIKE ? OR no_telepon LIKE ? OR alamat LIKE ? " +
                     "ORDER BY id_pasien DESC";
        List<Pasien> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM pasien";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public String generateNextNoRm() throws SQLException {
        String sql = "SELECT MAX(id_pasien) FROM pasien";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = (rs.next() ? rs.getInt(1) : 0) + 1;
            return String.format("RM-%03d", next);
        }
    }

    private Pasien mapRow(ResultSet rs) throws SQLException {
        Date tgl = rs.getDate("tanggal_lahir");
        return new Pasien(
            rs.getInt("id_pasien"),
            rs.getString("no_rm"),
            rs.getString("nama"),
            rs.getString("jenis_kelamin"),
            tgl != null ? tgl.toLocalDate() : null,
            rs.getString("no_telepon"),
            rs.getString("alamat")
        );
    }
}
