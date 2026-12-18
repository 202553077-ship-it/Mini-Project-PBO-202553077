package com.klinik.ui;

import com.klinik.dao.DokterDAO;
import com.klinik.dao.KunjunganDAO;
import com.klinik.dao.PasienDAO;
import com.klinik.model.Dokter;
import com.klinik.model.Kunjungan;
import com.klinik.model.Pasien;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel CRUD lengkap untuk mengelola data Kunjungan & Rekam Medis.
 */
public class KunjunganPanel extends JPanel {

    private final KunjunganDAO kunjunganDAO = new KunjunganDAO();
    private final PasienDAO pasienDAO = new PasienDAO();
    private final DokterDAO dokterDAO = new DokterDAO();
    private final Runnable onDataChanged;

    private final JComboBox<Pasien> cmbPasien = Theme.styleComboBox(new JComboBox<>());
    private final JComboBox<Dokter> cmbDokter = Theme.styleComboBox(new JComboBox<>());
    private final JTextField txtTanggal = Theme.createTextField();
    private final JTextArea txtKeluhan = Theme.createTextArea(2);
    private final JTextField txtDiagnosa = Theme.createTextField();
    private final JTextArea txtTindakan = Theme.createTextArea(2);
    private final JTextField txtBiaya = Theme.createTextField();
    private final JTextField txtCari = Theme.createTextField();

    private final JButton btnSimpan = Theme.createButton("Simpan", Theme.PRIMARY);
    private final JButton btnUbah = Theme.createButton("Ubah", Theme.WARNING);
    private final JButton btnHapus = Theme.createButton("Hapus", Theme.DANGER);
    private final JButton btnReset = Theme.createButton("Reset", Theme.SECONDARY);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Kunjungan> currentList = new ArrayList<>();
    private int selectedId = -1;

    public KunjunganPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_MAIN);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setOpaque(false);

        JPanel formCard = buildFormCard();
        formCard.setPreferredSize(new Dimension(360, 0));
        content.add(formCard, BorderLayout.WEST);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "No. RM", "Pasien", "Dokter", "Keluhan", "Diagnosa", "Tindakan/Obat", "Biaya"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(70);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        table.getColumnModel().getColumn(8).setPreferredWidth(95);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel lblTable = new JLabel("Riwayat Kunjungan & Rekam Medis");
        lblTable.setFont(Theme.FONT_SECTION);
        lblTable.setForeground(Theme.TEXT_PRIMARY);
        tableCard.add(lblTable, BorderLayout.NORTH);
        tableCard.add(Theme.wrapTable(table), BorderLayout.CENTER);

        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        txtTanggal.setText(LocalDate.now().toString());
        updateButtonStates();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Kunjungan & Rekam Medis");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Catat pemeriksaan pasien, diagnosa dokter, tindakan/obat, dan biaya layanan");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        txtCari.setPreferredSize(new Dimension(220, 36));
        txtCari.setToolTipText("Cari berdasarkan No. RM, pasien, dokter, keluhan, atau diagnosa");
        txtCari.addActionListener(e -> searchData());

        JButton btnCari = Theme.createButton("Cari", Theme.INFO);
        btnCari.addActionListener(e -> searchData());

        JButton btnRefresh = Theme.createButton("Refresh", Theme.SECONDARY);
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });

        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnRefresh);

        header.add(titleBox, BorderLayout.WEST);
        header.add(searchBar, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFormCard() {
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JLabel formTitle = new JLabel("Form Pemeriksaan / Kunjungan");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.TEXT_PRIMARY);
        card.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 0, 3, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int y = 0;
        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Pasien *"), gbc);
        gbc.gridy = y++;
        fields.add(cmbPasien, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Dokter Pemeriksa *"), gbc);
        gbc.gridy = y++;
        fields.add(cmbDokter, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Tanggal Kunjungan (YYYY-MM-DD) *"), gbc);
        gbc.gridy = y++;
        fields.add(txtTanggal, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Keluhan *"), gbc);
        gbc.gridy = y++;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        fields.add(Theme.wrapTextArea(txtKeluhan), gbc);

        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Diagnosa"), gbc);
        gbc.gridy = y++;
        fields.add(txtDiagnosa, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Tindakan & Obat"), gbc);
        gbc.gridy = y++;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        fields.add(Theme.wrapTextArea(txtTindakan), gbc);

        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Biaya (Rp) *"), gbc);
        txtBiaya.setToolTipText("Masukkan nominal angka, contoh: 150000");
        gbc.gridy = y++;
        fields.add(txtBiaya, gbc);

        card.add(fields, BorderLayout.CENTER);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnSimpan.addActionListener(e -> saveKunjungan());
        btnUbah.addActionListener(e -> updateKunjungan());
        btnHapus.addActionListener(e -> deleteKunjungan());
        btnReset.addActionListener(e -> resetForm());

        btnGrid.add(btnSimpan);
        btnGrid.add(btnUbah);
        btnGrid.add(btnHapus);
        btnGrid.add(btnReset);
        card.add(btnGrid, BorderLayout.SOUTH);

        return card;
    }

    public void refreshData() {
        try {
            loadComboBoxes();
            currentList = kunjunganDAO.findAll();
            renderTable(currentList);
        } catch (SQLException ex) {
            showError("Gagal memuat data kunjungan: " + ex.getMessage());
        }
    }

    private void loadComboBoxes() throws SQLException {
        Pasien prevPasien = (Pasien) cmbPasien.getSelectedItem();
        Dokter prevDokter = (Dokter) cmbDokter.getSelectedItem();

        DefaultComboBoxModel<Pasien> pasienModel = new DefaultComboBoxModel<>();
        for (Pasien p : pasienDAO.findAll()) {
            pasienModel.addElement(p);
        }
        cmbPasien.setModel(pasienModel);
        if (prevPasien != null) {
            cmbPasien.setSelectedItem(prevPasien);
        }

        DefaultComboBoxModel<Dokter> dokterModel = new DefaultComboBoxModel<>();
        for (Dokter d : dokterDAO.findAll()) {
            dokterModel.addElement(d);
        }
        cmbDokter.setModel(dokterModel);
        if (prevDokter != null) {
            cmbDokter.setSelectedItem(prevDokter);
        }
    }

    private void searchData() {
        String keyword = txtCari.getText().trim();
        try {
            currentList = keyword.isEmpty() ? kunjunganDAO.findAll() : kunjunganDAO.search(keyword);
            renderTable(currentList);
        } catch (SQLException ex) {
            showError("Gagal mencari kunjungan: " + ex.getMessage());
        }
    }

    private void renderTable(List<Kunjungan> list) {
        tableModel.setRowCount(0);
        for (Kunjungan k : list) {
            tableModel.addRow(new Object[]{
                k.getIdKunjungan(),
                k.getTanggalKunjungan() != null ? k.getTanggalKunjungan().toString() : "-",
                k.getNoRmPasien(),
                k.getNamaPasien(),
                k.getNamaDokter(),
                k.getKeluhan(),
                k.getDiagnosa(),
                k.getTindakanObat(),
                Theme.formatRupiah(k.getBiaya())
            });
        }
    }

    private void populateFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return;

        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= 0 && modelRow < currentList.size()) {
            Kunjungan k = currentList.get(modelRow);
            selectedId = k.getIdKunjungan();

            selectPasienById(k.getIdPasien());
            selectDokterById(k.getIdDokter());

            txtTanggal.setText(k.getTanggalKunjungan() != null ? k.getTanggalKunjungan().toString() : "");
            txtKeluhan.setText(k.getKeluhan() != null ? k.getKeluhan() : "");
            txtDiagnosa.setText(k.getDiagnosa() != null ? k.getDiagnosa() : "");
            txtTindakan.setText(k.getTindakanObat() != null ? k.getTindakanObat() : "");
            txtBiaya.setText(k.getBiaya() != null ? k.getBiaya().stripTrailingZeros().toPlainString() : "0");
            updateButtonStates();
        }
    }

    private void selectPasienById(int idPasien) {
        for (int i = 0; i < cmbPasien.getItemCount(); i++) {
            if (cmbPasien.getItemAt(i).getId() == idPasien) {
                cmbPasien.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectDokterById(int idDokter) {
        for (int i = 0; i < cmbDokter.getItemCount(); i++) {
            if (cmbDokter.getItemAt(i).getId() == idDokter) {
                cmbDokter.setSelectedIndex(i);
                return;
            }
        }
    }

    private Kunjungan readFormOrNull() {
        Pasien pasien = (Pasien) cmbPasien.getSelectedItem();
        Dokter dokter = (Dokter) cmbDokter.getSelectedItem();
        String tglStr = txtTanggal.getText().trim();
        String keluhan = txtKeluhan.getText().trim();
        String diagnosa = txtDiagnosa.getText().trim();
        String tindakan = txtTindakan.getText().trim();
        String biayaStr = txtBiaya.getText().trim().replace(".", "").replace(",", "");

        if (pasien == null || dokter == null) {
            showError("Data Pasien dan Dokter harus tersedia dan dipilih terlebih dahulu.");
            return null;
        }
        if (tglStr.isEmpty() || keluhan.isEmpty() || biayaStr.isEmpty()) {
            showError("Tanggal Kunjungan, Keluhan, dan Biaya wajib diisi.");
            return null;
        }

        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(tglStr);
        } catch (DateTimeParseException ex) {
            showError("Format Tanggal tidak valid. Gunakan format YYYY-MM-DD.");
            return null;
        }

        BigDecimal biaya;
        try {
            biaya = new BigDecimal(biayaStr);
            if (biaya.compareTo(BigDecimal.ZERO) < 0) {
                showError("Biaya tidak boleh bernilai negatif.");
                return null;
            }
        } catch (NumberFormatException ex) {
            showError("Biaya harus berupa angka valid (contoh: 150000).");
            return null;
        }

        return new Kunjungan(selectedId, pasien.getId(), dokter.getId(), tanggal, keluhan, diagnosa, tindakan, biaya);
    }

    private void saveKunjungan() {
        Kunjungan kunjungan = readFormOrNull();
        if (kunjungan == null) return;

        try {
            if (kunjunganDAO.insert(kunjungan)) {
                JOptionPane.showMessageDialog(this, "Data kunjungan berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal menyimpan kunjungan: " + ex.getMessage());
        }
    }

    private void updateKunjungan() {
        if (selectedId == -1) {
            showError("Pilih data kunjungan pada tabel terlebih dahulu.");
            return;
        }
        Kunjungan kunjungan = readFormOrNull();
        if (kunjungan == null) return;

        try {
            if (kunjunganDAO.update(kunjungan)) {
                JOptionPane.showMessageDialog(this, "Data kunjungan berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal memperbarui kunjungan: " + ex.getMessage());
        }
    }

    private void deleteKunjungan() {
        if (selectedId == -1) {
            showError("Pilih data kunjungan yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus data kunjungan ini dari rekam medis?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            if (kunjunganDAO.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data kunjungan berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal menghapus kunjungan: " + ex.getMessage());
        }
    }

    public void resetForm() {
        selectedId = -1;
        txtTanggal.setText(LocalDate.now().toString());
        txtKeluhan.setText("");
        txtDiagnosa.setText("");
        txtTindakan.setText("");
        txtBiaya.setText("");
        table.clearSelection();
        updateButtonStates();
    }

    private void updateButtonStates() {
        boolean hasSelection = selectedId != -1;
        btnSimpan.setEnabled(!hasSelection);
        btnUbah.setEnabled(hasSelection);
        btnHapus.setEnabled(hasSelection);
    }

    private void notifyChange() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Perhatian", JOptionPane.ERROR_MESSAGE);
    }
}
