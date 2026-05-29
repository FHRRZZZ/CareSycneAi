package com.klinik.janjitemu;


import com.klinik.database.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JanjiTemuDAO {

    public List<JanjiTemu> getAll() {
        List<JanjiTemu> list = new ArrayList<>();
        
        String sql = "SELECT j.*, p.nama AS nama_pasien, d.nama AS nama_dokter " +
                     "FROM janji_temu j " +
                     "JOIN pasien p ON j.pasien_id = p.id " +
                     "JOIN dokter d ON j.dokter_id = d.id " +
                     "ORDER BY j.tanggal DESC";
                     
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                JanjiTemu jt = new JanjiTemu(
                        rs.getInt("id"),
                        rs.getInt("pasien_id"),
                        rs.getInt("dokter_id"),
                        rs.getTimestamp("tanggal"),
                        rs.getString("keluhan"),
                        rs.getString("status")
                );
                jt.setNamaPasien(rs.getString("nama_pasien"));
                jt.setNamaDokter(rs.getString("nama_dokter"));
                list.add(jt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(JanjiTemu jt) {
        String sql = "INSERT INTO janji_temu (pasien_id, dokter_id, tanggal, keluhan, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, jt.getPasienId());
            pstmt.setInt(2, jt.getDokterId());
            pstmt.setTimestamp(3, new java.sql.Timestamp(jt.getTanggal().getTime()));
            pstmt.setString(4, jt.getKeluhan());
            pstmt.setString(5, jt.getStatus());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateStatus(int id, String statusBaru) {
        String sql = "UPDATE janji_temu SET status=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, statusBaru);
            pstmt.setInt(2, id);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
