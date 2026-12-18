package com.klinik.ui;

import com.klinik.dao.DokterDAO;
import com.klinik.dao.KunjunganDAO;
import com.klinik.dao.PasienDAO;
import com.klinik.model.Kunjungan;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel Dashboard yang menampilkan ringkasan statistik klinik dan riwayat kunjungan terbaru.
 */
public class DashboardPanel extends JPanel {

    private final PasienDAO pasienDAO = new PasienDAO();
    private final DokterDAO dokterDAO = new DokterDAO();
    private final KunjunganDAO kunjunganDAO = new KunjunganDAO();

    private final JLabel lblTotalPasien = new JLabel("0");
    private final JLabel lblTotalDokter = new JLabel("0");
    private final JLabel lblTotalKunjungan = new JLabel("0");
    private final JLabel lblTotalPendapatan = new JLabel("Rp 0");
    private final JLabel lblStatusInfo = new JLabel(" ");

    private final DefaultTableModel recentTableModel;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG_MAIN);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Dashboard Klinik Sehat");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Ringkasan data pasien, dokter, kunjungan medis, dan pendapatan klinik");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);

        JButton btnRefresh = Theme.createButton("Muat Ulang Data", Theme.PRIMARY);
        btnRefresh.addActionListener(e -> refreshData());

        header.add(titleBox, BorderLayout.WEST);
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Center content (KPI cards + Recent Visits table)
        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        kpiGrid.setOpaque(false);
        kpiGrid.add(createStatCard("Total Pasien", lblTotalPasien, "Terdaftar di sistem", Theme.PRIMARY));
        kpiGrid.add(createStatCard("Total Dokter", lblTotalDokter, "Tenaga medis aktif", Theme.INFO));
        kpiGrid.add(createStatCard("Total Kunjungan", lblTotalKunjungan, "Rekam medis tercatat", Theme.PURPLE));
        kpiGrid.add(createStatCard("Total Pendapatan", lblTotalPendapatan, "Akumulasi biaya layanan", Theme.SUCCESS));

        center.add(kpiGrid, BorderLayout.NORTH);

        // Recent table card
        JPanel tableCard = Theme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel tblTitle = new JLabel("Kunjungan Medis Terbaru");
        tblTitle.setFont(Theme.FONT_SECTION);
        tblTitle.setForeground(Theme.TEXT_PRIMARY);

        lblStatusInfo.setFont(Theme.FONT_SUBTITLE);
        lblStatusInfo.setForeground(Theme.TEXT_MUTED);

        tableHeader.add(tblTitle, BorderLayout.WEST);
        tableHeader.add(lblStatusInfo, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        recentTableModel = new DefaultTableModel(
            new String[]{"Tanggal", "No. RM", "Nama Pasien", "Dokter Pemeriksa", "Diagnosa", "Biaya"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable recentTable = new JTable(recentTableModel);
        Theme.styleTable(recentTable);
        tableCard.add(Theme.wrapTable(recentTable), BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String caption, Color accent) {
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(200, 118));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(0, 4));
        card.add(accentBar, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.FONT_LABEL);
        lblTitle.setForeground(Theme.TEXT_MUTED);

        valueLabel.setFont(Theme.FONT_KPI);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        JLabel lblCaption = new JLabel(caption);
        lblCaption.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblCaption.setForeground(Theme.TEXT_MUTED);

        body.add(lblTitle);
        body.add(Box.createVerticalStrut(6));
        body.add(valueLabel);
        body.add(Box.createVerticalStrut(4));
        body.add(lblCaption);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        try {
            int totalPasien = pasienDAO.countAll();
            int totalDokter = dokterDAO.countAll();
            int totalKunjungan = kunjunganDAO.countAll();
            BigDecimal totalPendapatan = kunjunganDAO.getTotalPendapatan();
            List<Kunjungan> recentList = kunjunganDAO.findRecent(10);

            lblTotalPasien.setText(String.valueOf(totalPasien));
            lblTotalDokter.setText(String.valueOf(totalDokter));
            lblTotalKunjungan.setText(String.valueOf(totalKunjungan));
            lblTotalPendapatan.setText(Theme.formatRupiah(totalPendapatan));

            recentTableModel.setRowCount(0);
            for (Kunjungan k : recentList) {
                recentTableModel.addRow(new Object[]{
                    k.getTanggalKunjungan() != null ? k.getTanggalKunjungan().toString() : "-",
                    k.getNoRmPasien(),
                    k.getNamaPasien(),
                    k.getNamaDokter(),
                    k.getDiagnosa() != null && !k.getDiagnosa().isEmpty() ? k.getDiagnosa() : "-",
                    Theme.formatRupiah(k.getBiaya())
                });
            }
            lblStatusInfo.setText("Menampilkan " + recentList.size() + " kunjungan terakhir");
            lblStatusInfo.setForeground(Theme.TEXT_MUTED);
        } catch (SQLException ex) {
            lblStatusInfo.setText("Gagal memuat data MySQL: " + ex.getMessage());
            lblStatusInfo.setForeground(Theme.DANGER);
        }
    }
}
