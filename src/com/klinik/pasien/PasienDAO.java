package com.klinik.pasien;

 
import com.klinik.database.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PasienDAO {
    public boolean insert(Pasien pasien) {
        String sql = "INSERT INTO pasien (nama, tanggal_lahir, jenis_kelamin, no_hp, alamat) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pasien.getNama());
            pstmt.setDate(2, new java.sql.Date(pasien.getTanggalLahir().getTime()));
            pstmt.setString(3, pasien.getJenisKelamin());
            pstmt.setString(4, pasien.getNoHp());
            pstmt.setString(5, pasien.getAlamat());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Pasien> getAll() {

        List<Pasien> list = new ArrayList<>();
        String sql = "SELECT * FROM pasien ORDER BY nama ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    Pasien p =  new Pasien(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getDate("tanggal_lahir"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("no_hp"),
                        rs.getString("alamat")
                    );
                    list.add(p);
                }
            } catch (SQLException e) { e.printStackTrace(); }
            return list;
    }
        public boolean update(Pasien pasien) {
        String sql = "UPDATE pasien SET nama=?, tanggal_lahir=?, jenis_kelamin=?, no_hp=?, alamat=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, pasien.getNama());
            pstmt.setDate(2, new java.sql.Date(pasien.getTanggalLahir().getTime()));
            pstmt.setString(3, pasien.getJenisKelamin());
            pstmt.setString(4, pasien.getNoHp());
            pstmt.setString(5, pasien.getAlamat());
            pstmt.setInt(6, pasien.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean delete(int id) {
        String sql = "DELETE FROM pasien WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
