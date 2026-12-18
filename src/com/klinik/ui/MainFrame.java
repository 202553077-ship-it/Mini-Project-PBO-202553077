package com.klinik.ui;

import com.klinik.config.DatabaseConnection;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jendela utama Aplikasi Manajemen Klinik dengan navigasi sidebar dan CardLayout.
 */
public class MainFrame extends JFrame {

    private static final String PAGE_DASHBOARD = "DASHBOARD";
    private static final String PAGE_PASIEN = "PASIEN";
    private static final String PAGE_DOKTER = "DOKTER";
    private static final String PAGE_KUNJUNGAN = "KUNJUNGAN";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    private final DashboardPanel dashboardPanel;
    private final PasienPanel pasienPanel;
    private final DokterPanel dokterPanel;
    private final KunjunganPanel kunjunganPanel;

    private final JLabel lblDbStatus = new JLabel("Memeriksa koneksi...");
    private final JLabel lblDbInfo = new JLabel(DatabaseConnection.getConnectionInfo());

    public MainFrame() {
        super("Klinik Sehat — Sistem Informasi Manajemen Klinik (Java + MySQL)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 760);
        setMinimumSize(new Dimension(1040, 660));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        dashboardPanel = new DashboardPanel();
        Runnable refreshDashboard = dashboardPanel::refreshData;
        pasienPanel = new PasienPanel(refreshDashboard);
        dokterPanel = new DokterPanel(refreshDashboard);
        kunjunganPanel = new KunjunganPanel(refreshDashboard);

        contentPanel.setBackground(Theme.BG_MAIN);
        contentPanel.add(dashboardPanel, PAGE_DASHBOARD);
        contentPanel.add(pasienPanel, PAGE_PASIEN);
        contentPanel.add(dokterPanel, PAGE_DOKTER);
        contentPanel.add(kunjunganPanel, PAGE_KUNJUNGAN);

        add(buildSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        updateDbStatusBadge();
        showPage(PAGE_DASHBOARD);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(22, 16, 20, 16));

        // Brand Header
        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBorder(new EmptyBorder(0, 6, 22, 6));

        JLabel lblBrand = new JLabel("+ KLINIK SEHAT");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblBrand.setForeground(new Color(45, 212, 191)); // Teal 400

        JLabel lblSub = new JLabel("Sistem Manajemen Klinik");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(Theme.SIDEBAR_TEXT);

        brandPanel.add(lblBrand);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(lblSub);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Navigation Menu
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        JLabel lblMenu = new JLabel("MENU UTAMA");
        lblMenu.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblMenu.setForeground(new Color(100, 116, 139));
        lblMenu.setBorder(new EmptyBorder(0, 10, 10, 0));
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuPanel.add(lblMenu);

        addNavButton(menuPanel, PAGE_DASHBOARD, "Dashboard");
        addNavButton(menuPanel, PAGE_PASIEN, "Data Pasien");
        addNavButton(menuPanel, PAGE_DOKTER, "Data Dokter");
        addNavButton(menuPanel, PAGE_KUNJUNGAN, "Kunjungan / RM");

        menuPanel.add(Box.createVerticalGlue());
        sidebar.add(menuPanel, BorderLayout.CENTER);

        // Bottom Database Status Card
        JPanel statusCard = new JPanel();
        statusCard.setBackground(Theme.SIDEBAR_HOVER);
        statusCard.setLayout(new BoxLayout(statusCard, BoxLayout.Y_AXIS));
        statusCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85), 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel lblDbHeader = new JLabel("STATUS DATABASE");
        lblDbHeader.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblDbHeader.setForeground(new Color(148, 163, 184));

        lblDbStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblDbInfo.setFont(new Font("Monospaced", Font.PLAIN, 10));
        lblDbInfo.setForeground(new Color(148, 163, 184));

        JButton btnReconnect = Theme.createButton("Tes & Sambungkan", Theme.PRIMARY);
        btnReconnect.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReconnect.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnReconnect.addActionListener(e -> reconnectDatabase());

        statusCard.add(lblDbHeader);
        statusCard.add(Box.createVerticalStrut(6));
        statusCard.add(lblDbStatus);
        statusCard.add(Box.createVerticalStrut(4));
        statusCard.add(lblDbInfo);
        statusCard.add(Box.createVerticalStrut(10));
        statusCard.add(btnReconnect);

        sidebar.add(statusCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel container, String key, String label) {
        NavButton btn = new NavButton(label);
        btn.addActionListener(e -> showPage(key));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    private void showPage(String pageKey) {
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(pageKey));
        }
        cardLayout.show(contentPanel, pageKey);

        switch (pageKey) {
            case PAGE_DASHBOARD -> dashboardPanel.refreshData();
            case PAGE_PASIEN -> pasienPanel.refreshData();
            case PAGE_DOKTER -> dokterPanel.refreshData();
            case PAGE_KUNJUNGAN -> kunjunganPanel.refreshData();
            default -> { }
        }
    }

    private void updateDbStatusBadge() {
        boolean connected = DatabaseConnection.testConnection();
        if (connected) {
            lblDbStatus.setText("● MySQL Terhubung");
            lblDbStatus.setForeground(new Color(52, 211, 153)); // Emerald 400
        } else {
            lblDbStatus.setText("● MySQL Terputus");
            lblDbStatus.setForeground(new Color(248, 113, 113)); // Red 400
        }
        lblDbInfo.setText(DatabaseConnection.getConnectionInfo());
    }

    private void reconnectDatabase() {
        DatabaseConnection.reloadConfig();
        try {
            DatabaseConnection.ensureSchemaInitialized();
            updateDbStatusBadge();
            dashboardPanel.refreshData();
            pasienPanel.refreshData();
            dokterPanel.refreshData();
            kunjunganPanel.refreshData();
            JOptionPane.showMessageDialog(
                this,
                "Berhasil terhubung ke MySQL (" + DatabaseConnection.getConnectionInfo() + ").",
                "Koneksi Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SQLException ex) {
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(
                this,
                "Gagal terhubung ke MySQL.\nPastikan service MySQL (XAMPP/MySQL Server) sedang berjalan\n" +
                "dan konfigurasi di db.properties sudah benar.\n\nDetail: " + ex.getMessage(),
                "Koneksi Gagal",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Custom tombol navigasi sidebar dengan tampilan aktif & hover modern.
     */
    private static class NavButton extends JButton {
        private boolean active = false;

        NavButton(String text) {
            super(text);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setForeground(Theme.SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(208, 42));
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (getModel().isRollover()) {
                g2.setColor(Theme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
