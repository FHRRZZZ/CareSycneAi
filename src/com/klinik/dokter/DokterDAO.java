package com.klinik.dokter;


import com.klinik.database.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DokterDAO {

    public List<Dokter> getAll() {
        List<Dokter> list = new ArrayList<>();
        String sql = "SELECT * FROM dokter ORDER BY nama ASC";
                     
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Dokter d = new Dokter(
                        rs.getInt("id"),
                        rs.getString("spesialisasi"),
                        rs.getString("nama"),
                        rs.getString("no_hp"),
                        rs.getString("jadwal")
                );
                list.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(Dokter dokter) {
        String sql = "INSERT INTO dokter (spesialisasi, nama, no_hp, jadwal) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, dokter.getSpesialisasi());
            pstmt.setString(2, dokter.getNama());
            pstmt.setString(3, dokter.getNoHp());
            pstmt.setString(4, dokter.getJadwal());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Dokter dokter) {
        String sql = "UPDATE dokter SET spesialisasi=?, nama=?, no_hp=?, jadwal=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, dokter.getSpesialisasi());
            pstmt.setString(2, dokter.getNama());
            pstmt.setString(3, dokter.getNoHp());
            pstmt.setString(4, dokter.getJadwal());
            pstmt.setInt(5, dokter.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM dokter WHERE id=?";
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
