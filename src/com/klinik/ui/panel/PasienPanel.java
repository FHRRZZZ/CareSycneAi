package com.klinik.ui.panel;

import com.klinik.pasien.Pasien;
import com.klinik.pasien.PasienDAO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class PasienPanel extends JPanel {

    private PasienDAO pasienDAO = new PasienDAO();
    private DefaultTableModel tableModel;
    private JTable tabel;
    private int selectedId = -1;

    // Form fields
    private JTextField txtNama = new JTextField(20);
    private JTextField txtTanggalLahir = new JTextField(20);
    private JComboBox<String> cbJenisKelamin = new JComboBox<>(new String[]{"L", "P"});
    private JTextField txtNoHp = new JTextField(20);
    private JTextField txtAlamat = new JTextField(20);

    // Buttons
    private JButton btnTambah = new JButton("Tambah");
    private JButton btnUpdate = new JButton("Update");
    private JButton btnHapus  = new JButton("Hapus");
    private JButton btnBersih = new JButton("Bersihkan Form");

    public PasienPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buatPanelForm(), BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);

        loadData();
        pasangListener();
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // --- Form Input ---
        JPanel formGrid = new JPanel(new GridLayout(5, 2, 5, 5));
        formGrid.setBorder(new TitledBorder("Form Data Pasien"));

        formGrid.add(new JLabel("Nama Lengkap:")); formGrid.add(txtNama);
        formGrid.add(new JLabel("Tgl Lahir (yyyy-MM-dd):")); formGrid.add(txtTanggalLahir);
        formGrid.add(new JLabel("Jenis Kelamin:")); formGrid.add(cbJenisKelamin);
        formGrid.add(new JLabel("No. HP:")); formGrid.add(txtNoHp);
        formGrid.add(new JLabel("Alamat:")); formGrid.add(txtAlamat);

        // --- Tombol Aksi ---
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
            new String[]{"ID", "Nama", "Tgl Lahir", "Jenis Kelamin", "No HP", "Alamat"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(tableModel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(150);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Daftar Pasien"));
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
                isiFormDariTabel();
            }
        });
    }

    private void loadData() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        List<Pasien> list = pasienDAO.getAll();
        for (Pasien p : list) {
            tableModel.addRow(new Object[]{
                p.getId(), p.getNama(),
                p.getTanggalLahir() != null ? sdf.format(p.getTanggalLahir()) : "",
                p.getJenisKelamin(), p.getNoHp(), p.getAlamat()
            });
        }
    }

    private void isiFormDariTabel() {
        int row = tabel.getSelectedRow();
        selectedId = (int) tableModel.getValueAt(row, 0);
        txtNama.setText(tableModel.getValueAt(row, 1).toString());
        txtTanggalLahir.setText(tableModel.getValueAt(row, 2).toString());
        cbJenisKelamin.setSelectedItem(tableModel.getValueAt(row, 3).toString());
        txtNoHp.setText(tableModel.getValueAt(row, 4).toString());
        txtAlamat.setText(tableModel.getValueAt(row, 5).toString());
        btnUpdate.setEnabled(true);
        btnHapus.setEnabled(true);
        btnTambah.setEnabled(false);
    }

    private void aksiTambah() {
        try {
            Pasien p = buatPasienDariForm();
            if (pasienDAO.insert(p)) {
                JOptionPane.showMessageDialog(this, "Pasien berhasil ditambahkan!");
                loadData(); bersihkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambahkan pasien.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUpdate() {
        try {
            Pasien p = buatPasienDariForm();
            p.setId(selectedId);
            if (pasienDAO.update(p)) {
                JOptionPane.showMessageDialog(this, "Data pasien berhasil diperbarui!");
                loadData(); bersihkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiHapus() {
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus pasien ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (pasienDAO.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Pasien berhasil dihapus!");
                loadData(); bersihkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus pasien.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Pasien buatPasienDariForm() throws Exception {
        String nama = txtNama.getText().trim();
        String tglStr = txtTanggalLahir.getText().trim();
        String jk = cbJenisKelamin.getSelectedItem().toString();
        String noHp = txtNoHp.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (nama.isEmpty() || tglStr.isEmpty() || noHp.isEmpty()) {
            throw new Exception("Nama, Tanggal Lahir, dan No HP tidak boleh kosong!");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date tgl = sdf.parse(tglStr);
        return new Pasien(0, nama, tgl, jk, noHp, alamat);
    }

    private void bersihkanForm() {
        txtNama.setText("");
        txtTanggalLahir.setText("");
        cbJenisKelamin.setSelectedIndex(0);
        txtNoHp.setText("");
        txtAlamat.setText("");
        selectedId = -1;
        btnTambah.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);
        tabel.clearSelection();
    }
}
