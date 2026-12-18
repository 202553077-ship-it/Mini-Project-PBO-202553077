package com.klinik.dao;

import com.klinik.config.DatabaseConnection;
import com.klinik.model.Dokter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola operasi CRUD pada tabel dokter.
 */
public class DokterDAO implements CrudDAO<Dokter> {

    @Override
    public boolean insert(Dokter dokter) throws SQLException {
        String sql = "INSERT INTO dokter (kode_dokter, nama, spesialis, no_telepon, jadwal_praktik) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dokter.getKodeDokter());
            ps.setString(2, dokter.getNama());
            ps.setString(3, dokter.getSpesialis());
            ps.setString(4, dokter.getNoTelepon());
            ps.setString(5, dokter.getJadwalPraktik());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        dokter.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(Dokter dokter) throws SQLException {
        String sql = "UPDATE dokter SET kode_dokter = ?, nama = ?, spesialis = ?, " +
                     "no_telepon = ?, jadwal_praktik = ? WHERE id_dokter = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dokter.getKodeDokter());
            ps.setString(2, dokter.getNama());
            ps.setString(3, dokter.getSpesialis());
            ps.setString(4, dokter.getNoTelepon());
            ps.setString(5, dokter.getJadwalPraktik());
            ps.setInt(6, dokter.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM dokter WHERE id_dokter = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Dokter> findAll() throws SQLException {
        String sql = "SELECT id_dokter, kode_dokter, nama, spesialis, no_telepon, jadwal_praktik " +
                     "FROM dokter ORDER BY id_dokter DESC";
        List<Dokter> list = new ArrayList<>();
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
    public List<Dokter> search(String keyword) throws SQLException {
        String sql = "SELECT id_dokter, kode_dokter, nama, spesialis, no_telepon, jadwal_praktik " +
                     "FROM dokter WHERE kode_dokter LIKE ? OR nama LIKE ? OR spesialis LIKE ? OR jadwal_praktik LIKE ? " +
                     "ORDER BY id_dokter DESC";
        List<Dokter> list = new ArrayList<>();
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
        String sql = "SELECT COUNT(*) FROM dokter";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public String generateNextKodeDokter() throws SQLException {
        String sql = "SELECT MAX(id_dokter) FROM dokter";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = (rs.next() ? rs.getInt(1) : 0) + 1;
            return String.format("DR-%03d", next);
        }
    }

    private Dokter mapRow(ResultSet rs) throws SQLException {
        return new Dokter(
            rs.getInt("id_dokter"),
            rs.getString("kode_dokter"),
            rs.getString("nama"),
            rs.getString("spesialis"),
            rs.getString("no_telepon"),
            rs.getString("jadwal_praktik")
        );
    }
}
