package com.klinik.ui;

import com.klinik.dao.DokterDAO;
import com.klinik.model.Dokter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Panel CRUD lengkap untuk mengelola data Dokter.
 */
public class DokterPanel extends JPanel {

    private final DokterDAO dokterDAO = new DokterDAO();
    private final Runnable onDataChanged;

    private final JTextField txtKode = Theme.createTextField();
    private final JTextField txtNama = Theme.createTextField();
    private final JComboBox<String> cmbSpesialis = Theme.styleComboBox(new JComboBox<>(new String[]{
        "Dokter Umum",
        "Dokter Gigi",
        "Spesialis Anak",
        "Penyakit Dalam",
        "Spesialis Kandungan",
        "Spesialis THT",
        "Spesialis Mata",
        "Spesialis Kulit & Kelamin"
    }));
    private final JTextField txtNoTelepon = Theme.createTextField();
    private final JTextField txtJadwal = Theme.createTextField();
    private final JTextField txtCari = Theme.createTextField();

    private final JButton btnSimpan = Theme.createButton("Simpan", Theme.PRIMARY);
    private final JButton btnUbah = Theme.createButton("Ubah", Theme.WARNING);
    private final JButton btnHapus = Theme.createButton("Hapus", Theme.DANGER);
    private final JButton btnReset = Theme.createButton("Reset", Theme.SECONDARY);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Dokter> currentList = new ArrayList<>();
    private int selectedId = -1;

    public DokterPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        cmbSpesialis.setEditable(true);

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_MAIN);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setOpaque(false);

        JPanel formCard = buildFormCard();
        formCard.setPreferredSize(new Dimension(340, 0));
        content.add(formCard, BorderLayout.WEST);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Kode", "Nama Dokter", "Spesialis", "No. Telepon", "Jadwal Praktik"}, 0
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
        table.getColumnModel().getColumn(1).setPreferredWidth(75);
        table.getColumnModel().getColumn(2).setPreferredWidth(165);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(180);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel lblTable = new JLabel("Daftar Dokter & Jadwal Praktik");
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

        JLabel title = new JLabel("Manajemen Data Dokter");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Kelola daftar tenaga medis, spesialisasi, dan jadwal praktik klinik");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        txtCari.setPreferredSize(new Dimension(220, 36));
        txtCari.setToolTipText("Cari berdasarkan kode, nama dokter, spesialis, atau jadwal");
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

        JLabel formTitle = new JLabel("Form Data Dokter");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.TEXT_PRIMARY);
        card.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int y = 0;
        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Kode Dokter *"), gbc);

        JPanel kodeRow = new JPanel(new BorderLayout(6, 0));
        kodeRow.setOpaque(false);
        kodeRow.add(txtKode, BorderLayout.CENTER);
        JButton btnAuto = Theme.createButton("Auto", Theme.INFO);
        btnAuto.setToolTipText("Generate kode dokter otomatis");
        btnAuto.addActionListener(e -> generateKode());
        kodeRow.add(btnAuto, BorderLayout.EAST);
        gbc.gridy = y++;
        fields.add(kodeRow, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Nama Dokter *"), gbc);
        gbc.gridy = y++;
        fields.add(txtNama, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Spesialis *"), gbc);
        gbc.gridy = y++;
        fields.add(cmbSpesialis, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("No. Telepon"), gbc);
        gbc.gridy = y++;
        fields.add(txtNoTelepon, gbc);

        gbc.gridy = y++;
        fields.add(Theme.createFieldLabel("Jadwal Praktik"), gbc);
        txtJadwal.setToolTipText("Contoh: Senin - Jumat, 08:00 - 15:00");
        gbc.gridy = y++;
        fields.add(txtJadwal, gbc);

        // Spacer
        gbc.gridy = y;
        gbc.weighty = 1.0;
        fields.add(Box.createVerticalGlue(), gbc);

        card.add(fields, BorderLayout.CENTER);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnSimpan.addActionListener(e -> saveDokter());
        btnUbah.addActionListener(e -> updateDokter());
        btnHapus.addActionListener(e -> deleteDokter());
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
            currentList = dokterDAO.findAll();
            renderTable(currentList);
            if (selectedId == -1 && txtKode.getText().trim().isEmpty()) {
                generateKode();
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data dokter: " + ex.getMessage());
        }
    }

    private void searchData() {
        String keyword = txtCari.getText().trim();
        try {
            currentList = keyword.isEmpty() ? dokterDAO.findAll() : dokterDAO.search(keyword);
            renderTable(currentList);
        } catch (SQLException ex) {
            showError("Gagal mencari data dokter: " + ex.getMessage());
        }
    }

    private void renderTable(List<Dokter> list) {
        tableModel.setRowCount(0);
        for (Dokter d : list) {
            tableModel.addRow(new Object[]{
                d.getId(),
                d.getKodeDokter(),
                d.getNama(),
                d.getSpesialis(),
                d.getNoTelepon(),
                d.getJadwalPraktik()
            });
        }
    }

    private void populateFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return;

        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= 0 && modelRow < currentList.size()) {
            Dokter d = currentList.get(modelRow);
            selectedId = d.getId();
            txtKode.setText(d.getKodeDokter());
            txtNama.setText(d.getNama());
            cmbSpesialis.setSelectedItem(d.getSpesialis());
            txtNoTelepon.setText(d.getNoTelepon() != null ? d.getNoTelepon() : "");
            txtJadwal.setText(d.getJadwalPraktik() != null ? d.getJadwalPraktik() : "");
            updateButtonStates();
        }
    }

    private Dokter readFormOrNull() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        Object spObj = cmbSpesialis.getEditor().getItem();
        String spesialis = spObj != null ? spObj.toString().trim() : "";
        String telp = txtNoTelepon.getText().trim();
        String jadwal = txtJadwal.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || spesialis.isEmpty()) {
            showError("Kode Dokter, Nama Dokter, dan Spesialis wajib diisi.");
            return null;
        }
        return new Dokter(selectedId, kode, nama, spesialis, telp, jadwal);
    }

    private void saveDokter() {
        Dokter dokter = readFormOrNull();
        if (dokter == null) return;

        try {
            if (dokterDAO.insert(dokter)) {
                JOptionPane.showMessageDialog(this, "Data dokter berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal menyimpan dokter: " + ex.getMessage());
        }
    }

    private void updateDokter() {
        if (selectedId == -1) {
            showError("Pilih data dokter pada tabel terlebih dahulu.");
            return;
        }
        Dokter dokter = readFormOrNull();
        if (dokter == null) return;

        try {
            if (dokterDAO.update(dokter)) {
                JOptionPane.showMessageDialog(this, "Data dokter berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal memperbarui dokter: " + ex.getMessage());
        }
    }

    private void deleteDokter() {
        if (selectedId == -1) {
            showError("Pilih data dokter yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus dokter \"" + txtNama.getText().trim() + "\"?\nRiwayat kunjungan yang terkait juga akan terhapus.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            if (dokterDAO.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data dokter berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                refreshData();
                notifyChange();
            }
        } catch (SQLException ex) {
            showError("Gagal menghapus dokter: " + ex.getMessage());
        }
    }

    private void generateKode() {
        try {
            txtKode.setText(dokterDAO.generateNextKodeDokter());
        } catch (SQLException ignored) {
            txtKode.setText("DR-001");
        }
    }

    public void resetForm() {
        selectedId = -1;
        txtKode.setText("");
        txtNama.setText("");
        cmbSpesialis.setSelectedIndex(0);
        txtNoTelepon.setText("");
        txtJadwal.setText("");
        table.clearSelection();
        generateKode();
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
