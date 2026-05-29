package com.klinik.ui.panel;

import com.klinik.dokter.Dokter;
import com.klinik.dokter.DokterDAO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DokterPanel extends JPanel {

    private DokterDAO dokterDAO = new DokterDAO();
    private DefaultTableModel tableModel;
    private JTable tabel;
    private int selectedId = -1;

    // Form fields
    private JTextField txtNama        = new JTextField(20);
    private JTextField txtSpesialisasi = new JTextField(20);
    private JTextField txtNoHp        = new JTextField(20);
    private JTextField txtJadwal      = new JTextField(20);

    // Buttons
    private JButton btnTambah = new JButton("Tambah");
    private JButton btnUpdate = new JButton("Update");
    private JButton btnHapus  = new JButton("Hapus");
    private JButton btnBersih = new JButton("Bersihkan Form");

    public DokterPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buatPanelForm(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);
        loadData();
        pasangListener();
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        JPanel formGrid = new JPanel(new GridLayout(4, 2, 5, 5));
        formGrid.setBorder(new TitledBorder("Form Data Dokter"));
        formGrid.add(new JLabel("Nama Dokter:")); formGrid.add(txtNama);
        formGrid.add(new JLabel("Spesialisasi:")); formGrid.add(txtSpesialisasi);
        formGrid.add(new JLabel("No. HP:")); formGrid.add(txtNoHp);
        formGrid.add(new JLabel("Jadwal Praktik:")); formGrid.add(txtJadwal);

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombolPanel.add(btnTambah);
        tombolPanel.add(btnUpdate);
        tombolPanel.add(btnHapus);
        tombolPanel.add(btnBersih);

        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);

        panel.add(formGrid, BorderLayout.CENTER);
        panel.add(tombolPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelTabel() {
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Nama", "Spesialisasi", "No HP", "Jadwal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(tableModel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(40);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Daftar Dokter"));
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnRefresh);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private void pasangListener() {
        btnTambah.addActionListener(e -> aksiTambah());
        btnUpdate.addActionListener(e -> aksiUpdate());
        btnHapus.addActionListener(e -> aksiHapus());
        btnBersih.addActionListener(e -> bersihkanForm());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() != -1) {
                int row = tabel.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                txtSpesialisasi.setText(tableModel.getValueAt(row, 2).toString());
                txtNoHp.setText(tableModel.getValueAt(row, 3).toString());
                txtJadwal.setText(tableModel.getValueAt(row, 4).toString());
                btnUpdate.setEnabled(true);
                btnHapus.setEnabled(true);
                btnTambah.setEnabled(false);
            }
        });
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Dokter> list = dokterDAO.getAll();
        for (Dokter d : list) {
            tableModel.addRow(new Object[]{d.getId(), d.getNama(), d.getSpesialisasi(), d.getNoHp(), d.getJadwal()});
        }
    }

    private void aksiTambah() {
        try {
            Dokter d = buatDokterDariForm();
            if (dokterDAO.insert(d)) {
                JOptionPane.showMessageDialog(this, "Dokter berhasil ditambahkan!");
                loadData(); bersihkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambahkan dokter.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUpdate() {
        Dokter d = buatDokterDariForm();
        d.setId(selectedId);
        if (dokterDAO.update(d)) {
            JOptionPane.showMessageDialog(this, "Data dokter berhasil diperbarui!");
            loadData(); bersihkanForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiHapus() {
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus dokter ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dokterDAO.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Dokter berhasil dihapus!");
                loadData(); bersihkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus dokter.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Dokter buatDokterDariForm() {
        String nama = txtNama.getText().trim();
        String spesialis = txtSpesialisasi.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String jadwal = txtJadwal.getText().trim();
        if (nama.isEmpty()) throw new IllegalArgumentException("Nama dokter tidak boleh kosong!");
        return new Dokter(0, spesialis, nama, noHp, jadwal);
    }

    private void bersihkanForm() {
        txtNama.setText(""); txtSpesialisasi.setText("");
        txtNoHp.setText(""); txtJadwal.setText("");
        selectedId = -1;
        btnTambah.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);
        tabel.clearSelection();
    }
}
