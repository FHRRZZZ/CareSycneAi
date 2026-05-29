package com.klinik.ui.panel;
import javax.swing.*;
import java.awt.*;
public class DashboardPanel extends JPanel {
    public DashboardPanel() {
        setLayout(new BorderLayout());
        JLabel lbl = new JLabel("Selamat Datang di Sistem Informasi Klinik", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 24));
        add(lbl, BorderLayout.CENTER);
    }
}
