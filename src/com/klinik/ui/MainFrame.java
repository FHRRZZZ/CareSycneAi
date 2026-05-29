package com.klinik.ui;
import com.klinik.ui.panel.*;
import javax.swing.*;
import java.awt.*;
public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Sistem Manajemen Klinik");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", new DashboardPanel());
        tabbedPane.addTab("Pasien", new PasienPanel());
        tabbedPane.addTab("Dokter", new DokterPanel());
        tabbedPane.addTab("Janji Temu", new JanjiPanel());
        tabbedPane.addTab("Rekam Medis", new RekamPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
}
