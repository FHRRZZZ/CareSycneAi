package com.klinik.rekammedis;


import com.klinik.database.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RekamMedisDAO {

    public List<RekamMedis> getAll() {
        List<RekamMedis> list = new ArrayList<>();
        String sql = "SELECT r.*, p.nama AS nama_pasien " +
                     "FROM rekam_medis r " +
                     "JOIN pasien p ON r.pasien_id = p.id " +
                     "ORDER BY r.tanggal DESC";
                     
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                RekamMedis rm = new RekamMedis(
                        rs.getInt("id"),
                        rs.getInt("janji_id"),
                        rs.getInt("pasien_id"),
                        rs.getString("diagnosis"),
                        rs.getString("catatan"),
                        rs.getTimestamp("tanggal")
                );
                rm.setNamaPasien(rs.getString("nama_pasien"));
                list.add(rm);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(RekamMedis rm) {
        String sql = "INSERT INTO rekam_medis (janji_id, pasien_id, diagnosis, catatan, tanggal) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (rm.getJanjiId() > 0) {
                pstmt.setInt(1, rm.getJanjiId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            
            pstmt.setInt(2, rm.getPasienId());
            pstmt.setString(3, rm.getDiagnosis());
            pstmt.setString(4, rm.getCatatan());
            pstmt.setTimestamp(5, new java.sql.Timestamp(rm.getTanggal().getTime()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        rm.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
