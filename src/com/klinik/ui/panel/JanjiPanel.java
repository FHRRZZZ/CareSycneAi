package com.klinik.ui.panel;

import com.klinik.ai.GeminiClient;
import com.klinik.janjitemu.JanjiTemu;
import com.klinik.janjitemu.JanjiTemuDAO;
import com.klinik.pasien.Pasien;
import com.klinik.pasien.PasienDAO;
import com.klinik.dokter.Dokter;
import com.klinik.dokter.DokterDAO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class JanjiPanel extends JPanel {

    private JanjiTemuDAO janjiDAO   = new JanjiTemuDAO();
    private PasienDAO    pasienDAO  = new PasienDAO();
    private DokterDAO    dokterDAO  = new DokterDAO();
    private GeminiClient gemini     = new GeminiClient();

    private DefaultTableModel tableModel;
    private JTable tabel;
    private int selectedId = -1;

    // Form
    private JComboBox<Pasien>  cbPasien  = new JComboBox<>();
    private JComboBox<Dokter>  cbDokter  = new JComboBox<>();
    private JTextField txtTanggal        = new JTextField(20);
    private JTextField txtKeluhan        = new JTextField(20);
    private JComboBox<String>  cbStatus  = new JComboBox<>(new String[]{"Menunggu", "Selesai", "Dibatalkan"});

    // AI Panel
    private JTextArea  txtHasilAI = new JTextArea(6, 30);
    private JButton    btnAI      = new JButton("Tanya AI: Rekomendasikan Dokter");

    // Buttons CRUD
    private JButton btnTambah  = new JButton("Buat Janji");
    private JButton btnUbahStatus = new JButton("Ubah Status");
    private JButton btnBersih  = new JButton("Bersihkan");

    public JanjiPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buatPanelKiri(), BorderLayout.CENTER);
        add(buatPanelAI(), BorderLayout.EAST);
        muatKomboBox();
        loadData();
        pasangListener();
    }

    private JPanel buatPanelKiri() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // Form
        JPanel formGrid = new JPanel(new GridLayout(5, 2, 5, 5));
        formGrid.setBorder(new TitledBorder("Form Janji Temu"));
        formGrid.add(new JLabel("Pasien:")); formGrid.add(cbPasien);
        formGrid.add(new JLabel("Dokter:")); formGrid.add(cbDokter);
        formGrid.add(new JLabel("Tanggal (yyyy-MM-dd HH:mm):")); formGrid.add(txtTanggal);
        formGrid.add(new JLabel("Keluhan:")); formGrid.add(txtKeluhan);
        formGrid.add(new JLabel("Status:")); formGrid.add(cbStatus);

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombolPanel.add(btnTambah);
        tombolPanel.add(btnUbahStatus);
        tombolPanel.add(btnBersih);
        btnUbahStatus.setEnabled(false);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(formGrid, BorderLayout.CENTER);
        atas.add(tombolPanel, BorderLayout.SOUTH);

        // Tabel
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Pasien", "Dokter", "Tanggal", "Keluhan", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(tableModel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(40);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBorder(new TitledBorder("Daftar Janji Temu"));
        panelTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnRefresh);
        panelTabel.add(bawah, BorderLayout.SOUTH);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(panelTabel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelAI() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBorder(new TitledBorder("Asisten AI - Rekomendasi Dokter"));

        txtHasilAI.setEditable(false);
        txtHasilAI.setLineWrap(true);
        txtHasilAI.setWrapStyleWord(true);
        txtHasilAI.setText("Pilih janji temu dari tabel, lalu klik tombol AI untuk mendapat rekomendasi dokter berdasarkan keluhan pasien.");

        JPanel atas = new JPanel(new BorderLayout(5, 5));
        atas.add(new JLabel("Keluhan pasien terpilih akan dianalisis AI:"), BorderLayout.NORTH);
        atas.add(btnAI, BorderLayout.CENTER);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtHasilAI), BorderLayout.CENTER);
        return panel;
    }

    private void muatKomboBox() {
        cbPasien.removeAllItems();
        for (Pasien p : pasienDAO.getAll()) cbPasien.addItem(p);
        cbDokter.removeAllItems();
        for (Dokter d : dokterDAO.getAll()) cbDokter.addItem(d);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List<JanjiTemu> list = janjiDAO.getAll();
        for (JanjiTemu j : list) {
            tableModel.addRow(new Object[]{
                j.getId(),
                j.getNamaPasien() != null ? j.getNamaPasien() : j.getPasienId(),
                j.getNamaDokter() != null ? j.getNamaDokter() : j.getDokterId(),
                j.getTanggal() != null ? sdf.format(j.getTanggal()) : "",
                j.getKeluhan(),
                j.getStatus()
            });
        }
    }

    private void pasangListener() {
        btnTambah.addActionListener(e -> aksiTambah());
        btnUbahStatus.addActionListener(e -> aksiUbahStatus());
        btnBersih.addActionListener(e -> bersihkanForm());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() != -1) {
                int row = tabel.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtKeluhan.setText(tableModel.getValueAt(row, 4).toString());
                cbStatus.setSelectedItem(tableModel.getValueAt(row, 5).toString());
                btnUbahStatus.setEnabled(true);
            }
        });

        btnAI.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Pilih dulu janji temu dari tabel.");
                return;
            }
            String keluhan = txtKeluhan.getText().trim();
            if (keluhan.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tidak ada keluhan untuk dianalisis.");
                return;
            }
            if (!gemini.hasApiKey()) {
                String key = JOptionPane.showInputDialog(this,
                    "Masukkan API Key Gemini Anda:\n(Dapatkan gratis di: https://aistudio.google.com)",
                    "API Key Diperlukan", JOptionPane.QUESTION_MESSAGE);
                if (key == null || key.trim().isEmpty()) return;
                gemini.setApiKey(key.trim());
                // Simpan ke file agar tidak perlu input lagi
                try {
                    java.nio.file.Files.writeString(
                        java.nio.file.Paths.get("api_key.txt"), key.trim());
                } catch (Exception ex) { /* abaikan */ }
            }
            List<Dokter> daftarDokter = dokterDAO.getAll();
            btnAI.setEnabled(false);
            txtHasilAI.setText("Sedang menghubungi Gemini AI...\nMohon tunggu sebentar...");
            new SwingWorker<String, Void>() {
                protected String doInBackground() {
                    return gemini.dapatkanRekomendasiDokter(keluhan, daftarDokter);
                }
                protected void done() {
                    try {
                        txtHasilAI.setText(get());
                        txtHasilAI.setCaretPosition(0);
                    } catch (Exception ex) {
                        txtHasilAI.setText("Error: " + ex.getMessage());
                    }
                    btnAI.setEnabled(true);
                }
            }.execute();
        });
    }

    private void aksiTambah() {
        try {
            if (cbPasien.getSelectedItem() == null || cbDokter.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Pasien dan Dokter harus dipilih!"); return;
            }
            Pasien p = (Pasien) cbPasien.getSelectedItem();
            Dokter d = (Dokter) cbDokter.getSelectedItem();
            String tglStr = txtTanggal.getText().trim();
            String keluhan = txtKeluhan.getText().trim();
            String status = cbStatus.getSelectedItem().toString();

            if (tglStr.isEmpty() || keluhan.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tanggal dan Keluhan tidak boleh kosong!"); return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date tgl = sdf.parse(tglStr);

            JanjiTemu jt = new JanjiTemu(0, p.getId(), d.getId(), tgl, keluhan, status);
            if (janjiDAO.insert(jt)) {
                JOptionPane.showMessageDialog(this, "Janji temu berhasil dibuat!");
                loadData(); bersihkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal membuat janji.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUbahStatus() {
        if (selectedId == -1) return;
        String statusBaru = cbStatus.getSelectedItem().toString();
        if (janjiDAO.updateStatus(selectedId, statusBaru)) {
            JOptionPane.showMessageDialog(this, "Status berhasil diperbarui ke: " + statusBaru);
            loadData(); bersihkanForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui status.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bersihkanForm() {
        txtTanggal.setText(""); txtKeluhan.setText("");
        cbStatus.setSelectedIndex(0);
        selectedId = -1;
        btnUbahStatus.setEnabled(false);
        tabel.clearSelection();
    }
}
