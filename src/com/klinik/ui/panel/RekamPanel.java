package com.klinik.ui.panel;

import com.klinik.ai.GeminiClient;
import com.klinik.rekammedis.RekamMedis;
import com.klinik.rekammedis.RekamMedisDAO;
import com.klinik.pasien.Pasien;
import com.klinik.pasien.PasienDAO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class RekamPanel extends JPanel {

    private RekamMedisDAO rekamDAO  = new RekamMedisDAO();
    private PasienDAO     pasienDAO = new PasienDAO();
    private GeminiClient  gemini    = new GeminiClient();

    private DefaultTableModel tableModel;
    private JTable tabel;
    private int selectedId = -1;

    // Form
    private JComboBox<Pasien> cbPasien   = new JComboBox<>();
    private JTextField txtDiagnosis      = new JTextField(20);
    private JTextArea  txtCatatan        = new JTextArea(3, 20);
    private JTextField txtTanggal        = new JTextField(20);

    // AI Panel
    private JTextArea  txtHasilAI        = new JTextArea(8, 30);
    private JButton    btnAI             = new JButton("Tanya AI: Analisis Rekam Medis");

    // CRUD Buttons
    private JButton btnSimpan  = new JButton("Simpan Rekam Medis");
    private JButton btnBersih  = new JButton("Bersihkan Form");

    public RekamPanel() {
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

        // Form Input
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBorder(new TitledBorder("Form Rekam Medis Baru"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; formGrid.add(new JLabel("Pasien:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formGrid.add(cbPasien, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formGrid.add(new JLabel("Diagnosis:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formGrid.add(txtDiagnosis, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; formGrid.add(new JLabel("Catatan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtCatatan.setLineWrap(true); txtCatatan.setWrapStyleWord(true);
        formGrid.add(new JScrollPane(txtCatatan), gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; formGrid.add(new JLabel("Tanggal (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        formGrid.add(txtTanggal, gbc);

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombolPanel.add(btnSimpan);
        tombolPanel.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(formGrid, BorderLayout.CENTER);
        atas.add(tombolPanel, BorderLayout.SOUTH);

        // Tabel Riwayat
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Pasien", "Diagnosis", "Catatan", "Tanggal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(tableModel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(130);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBorder(new TitledBorder("Riwayat Rekam Medis"));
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
        panel.setBorder(new TitledBorder("Asisten AI - Analisis Rekam Medis"));

        txtHasilAI.setEditable(false);
        txtHasilAI.setLineWrap(true);
        txtHasilAI.setWrapStyleWord(true);
        txtHasilAI.setText("Pilih rekam medis dari tabel lalu klik tombol AI untuk mendapatkan analisis diagnosis dan saran pengobatan dari Gemini AI.");

        JPanel atas = new JPanel(new BorderLayout(5, 5));
        atas.add(new JLabel("Analisis AI berdasarkan data rekam medis:"), BorderLayout.NORTH);
        atas.add(btnAI, BorderLayout.CENTER);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtHasilAI), BorderLayout.CENTER);
        return panel;
    }

    private void muatKomboBox() {
        cbPasien.removeAllItems();
        for (Pasien p : pasienDAO.getAll()) cbPasien.addItem(p);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        List<RekamMedis> list = rekamDAO.getAll();
        for (RekamMedis r : list) {
            tableModel.addRow(new Object[]{
                r.getId(),
                r.getNamaPasien() != null ? r.getNamaPasien() : r.getPasienId(),
                r.getDiagnosis(),
                r.getCatatan(),
                r.getTanggal() != null ? sdf.format(r.getTanggal()) : ""
            });
        }
    }

    private void pasangListener() {
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnBersih.addActionListener(e -> bersihkanForm());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() != -1) {
                int row = tabel.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtDiagnosis.setText(tableModel.getValueAt(row, 2).toString());
                txtCatatan.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        btnAI.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Pilih dulu rekam medis dari tabel.");
                return;
            }
            int row = tabel.getSelectedRow();
            String namaPasien = tableModel.getValueAt(row, 1).toString();
            String diagnosis  = tableModel.getValueAt(row, 2).toString();
            String catatan    = tableModel.getValueAt(row, 3).toString();

            if (!gemini.hasApiKey()) {
                String key = JOptionPane.showInputDialog(this,
                    "Masukkan API Key Gemini Anda:\n(Dapatkan gratis di: https://aistudio.google.com)",
                    "API Key Diperlukan", JOptionPane.QUESTION_MESSAGE);
                if (key == null || key.trim().isEmpty()) return;
                gemini.setApiKey(key.trim());
                try {
                    java.nio.file.Files.writeString(
                        java.nio.file.Paths.get("api_key.txt"), key.trim());
                } catch (Exception ex) { /* abaikan */ }
            }

            btnAI.setEnabled(false);
            txtHasilAI.setText("Sedang menganalisis rekam medis dengan Gemini AI...\nMohon tunggu sebentar...");
            new SwingWorker<String, Void>() {
                protected String doInBackground() {
                    return gemini.buatAnalisisRekamMedis(namaPasien, diagnosis, catatan);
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

    private void aksiSimpan() {
        try {
            if (cbPasien.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Pilih pasien terlebih dahulu!"); return;
            }
            Pasien p = (Pasien) cbPasien.getSelectedItem();
            String diagnosis = txtDiagnosis.getText().trim();
            String catatan   = txtCatatan.getText().trim();
            String tglStr    = txtTanggal.getText().trim();

            if (diagnosis.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Diagnosis tidak boleh kosong!"); return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date tgl = sdf.parse(tglStr);

            RekamMedis rm = new RekamMedis(0, 0, p.getId(), diagnosis, catatan, tgl);
            if (rekamDAO.insert(rm)) {
                JOptionPane.showMessageDialog(this, "Rekam medis berhasil disimpan!");
                loadData(); bersihkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan rekam medis.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bersihkanForm() {
        txtDiagnosis.setText(""); txtCatatan.setText("");
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        selectedId = -1;
        tabel.clearSelection();
    }
}
