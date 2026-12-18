package com.klinik.ui;

import com.klinik.dao.PasienDAO;
import com.klinik.model.Pasien;

import javax.swing.Box;
import javax.swing.BoxLayout;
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
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel CRUD lengkap untuk mengelola data Pasien.
 */
public class PasienPanel extends JPanel {

    private final PasienDAO pasienDAO = new PasienDAO();
    private final Runnable onDataChanged;

    private final JTextField txtNoRm = Theme.createTextField();
    private final JTextField txtNama = Theme.createTextField();
    private final JComboBox<String> cmbJenisKelamin = Theme.styleComboBox(
        new JComboBox<>(new String[]{"Laki-laki", "Perempuan"})
    );
    private final JTextField txtTanggalLahir = Theme.createTextField();
    private final JTextField txtNoTelepon = Theme.createTextField();
    private final JTextArea txtAlamat = Theme.createTextArea(3);
    private final JTextField txtCari = Theme.createTextField();

    private final JButton btnSimpan = Theme.createButton("Simpan", Theme.PRIMARY);
    private final JButton btnUbah = Theme.createButton("Ubah", Theme.WARNING);
    private final JButton btnHapus = Theme.createButton("Hapus", Theme.DANGER);
    private final JButton btnReset = Theme.createButton("Reset", Theme.SECONDARY);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Pasien> currentList = new ArrayList<>();
    private int selectedId = -1;

    public PasienPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_MAIN);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header + Search Bar
        add(buildHeader(), BorderLayout.NORTH);

        // Main Split Content: Left Form + Right Table
        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setOpaque(false);

        JPanel formCard = buildFormCard();
        formCard.setPreferredSize(new Dimension(340, 0));
        content.add(formCard, BorderLayout.WEST);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "No. RM", "Nama Pasien", "L/P", "Tgl Lahir", "No. Telepon", "Alamat"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(95);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel lblTable = new JLabel("Daftar Pasien Terdaftar");
        lblTable.setFont(Theme.FONT_SECTION);
        lblTable.setForeground(Theme.TEXT_PRIMARY);
        tableCard.add(lblTable, BorderLayout.NORTH);
        tableCard.add(Theme.wrapTable(table), BorderLayout.CENTER);

        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        updateButtonStates();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Manajemen Data Pasien");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Tambah, cari, perbarui, dan hapus data rekam medis pasien");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        txtCari.setPreferredSize(new Dimension(220, 36));
        txtCari.setToolTipText("Cari berdasarkan No. RM, nama, telepon, atau alamat");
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
        card.setLayout(new BorderLayout(0, 14));

        JLabel formTitle = new JLabel("Form Data Pasien");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.TEXT_PRIMARY);
        card.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int y = 0;
        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("No. Rekam Medis (No. RM) *"), gbc);

        JPanel rmRow = new JPanel(new BorderLayout(6, 0));
        rmRow.setOpaque(false);
        rmRow.add(txtNoRm, BorderLayout.CENTER);
        JButton btnAuto = Theme.createButton("Auto", Theme.INFO);
        btnAuto.setToolTipText("Generate No. RM otomatis");
        btnAuto.addActionListener(e -> generateNoRm());
        rmRow.add(btnAuto, BorderLayout.EAST);
        gbc.gridy = y++;
        fields.add(rmRow, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Nama Lengkap *"), gbc);
        gbc.gridy = y++;
        fields.add(txtNama, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Jenis Kelamin *"), gbc);
        gbc.gridy = y++;
        fields.add(cmbJenisKelamin, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Tanggal Lahir (YYYY-MM-DD) *"), gbc);
        txtTanggalLahir.setToolTipText("Contoh: 1998-05-20");
        gbc.gridy = y++;
        fields.add(txtTanggalLahir, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("No. Telepon"), gbc);
        gbc.gridy = y++;
        fields.add(txtNoTelepon, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Alamat"), gbc);
        gbc.gridy = y++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        fields.add(Theme.wrapTextArea(txtAlamat), gbc);

        card.add(fields, BorderLayout.CENTER);

        // Action buttons
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnSimpan.addActionListener(e -> savePasien());
        btnUbah.addActionListener(e -> updatePasien());
        btnHapus.addActionListener(e -> deletePasien());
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
            currentList = pasienDAO.findAll();
            renderTable(currentList);
            if (selectedId == -1 && txtNoRm.getText().trim().isEmpty()) {
                generateNoRm();
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data pasien: " + ex.getMessage());
        }
    }

    private void searchData() {
        String keyword = txtCari.getText().trim();
        try {
            currentList = keyword.isEmpty() ? pasienDAO.findAll() : pasienDAO.search(keyword);
            renderTable(currentList);
        } catch (SQLException ex) {
            showError("Gagal mencari data pasien: " + ex.getMessage());
        }
    }

    private void renderTable(List<Pasien> list) {
        tableModel.setRowCount(0);
        for (Pasien p : list) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getNoRm(),
                p.getNama(),
                p.getJenisKelamin(),
                p.getTanggalLahir() != null ? p.getTanggalLahir().toString() : "-",
                p.getNoTelepon(),
                p.getAlamat()
            });
        }
    }

    private void populateFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= 0 && modelRow < currentList.size()) {
            Pasien p = currentList.get(modelRow);
            selectedId = p.getId();
            txtNoRm.setText(p.getNoRm());
            txtNama.setText(p.getNama());
            cmbJenisKelamin.setSelectedItem(p.getJenisKelamin());
            txtTanggalLahir.setText(p.getTanggalLahir() != null ? p.getTanggalLahir().toString() : "");
            txtNoTelepon.setText(p.getNoTelepon() != null ? p.getNoTelepon() : "");
            txtAlamat.setText(p.getAlamat() != null ? p.getAlamat() : "");
            updateButtonStates();
        }
    }

    private Pasien readFormOrNull() {
        String noRm = txtNoRm.getText().trim();
        String nama = txtNama.getText().trim();
        String jk = (String) cmbJenisKelamin.getSelectedItem();
        String tglStr = txtTanggalLahir.getText().trim();
        String telp = txtNoTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (noRm.isEmpty() || nama.isEmpty() || tglStr.isEmpty()) {
            showError("No. RM, Nama Lengkap, dan Tanggal Lahir wajib diisi.");
            return null;
        }

        LocalDate tglLahir;
        try {
            tglLahir = LocalDate.parse(tglStr);
        } catch (DateTimeParseException ex) {
            showError("Format Tanggal Lahir tidak valid. Gunakan format YYYY-MM-DD (contoh: 1998-05-20).");
            return null;
        }

        return new Pasien(selectedId, noRm, nama, jk, tglLahir, telp, alamat);
    }

    private void savePasien() {
        Pasien pasien = readFormOrNull();
        if (pasien == null) return;

        try {
            if (pasienDAO.insert(pasien)) {
                JOptionPane.showMessageDialog(this, "Data pasien berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal menyimpan pasien: " + ex.getMessage());
        }
    }

    private void updatePasien() {
        if (selectedId == -1) {
            showError("Pilih data pasien pada tabel terlebih dahulu.");
            return;
        }
        Pasien pasien = readFormOrNull();
        if (pasien == null) return;

        try {
            if (pasienDAO.update(pasien)) {
                JOptionPane.showMessageDialog(this, "Data pasien berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal memperbarui pasien: " + ex.getMessage());
        }
    }

    private void deletePasien() {
        if (selectedId == -1) {
            showError("Pilih data pasien yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus pasien \"" + txtNama.getText().trim() + "\"?\nSemua riwayat kunjungan pasien ini juga akan terhapus.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            if (pasienDAO.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data pasien berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal menghapus pasien: " + ex.getMessage());
        }
    }

    private void generateNoRm() {
        try {
            txtNoRm.setText(pasienDAO.generateNextNoRm());
        } catch (SQLException ignored) {
            txtNoRm.setText("RM-001");
        }
    }

    public void resetForm() {
        selectedId = -1;
        txtNoRm.setText("");
        txtNama.setText("");
        cmbJenisKelamin.setSelectedIndex(0);
        txtTanggalLahir.setText("");
        txtNoTelepon.setText("");
        txtAlamat.setText("");
        table.clearSelection();
        generateNoRm();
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
