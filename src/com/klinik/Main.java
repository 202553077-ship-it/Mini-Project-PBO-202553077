package com.klinik;

import com.klinik.config.DatabaseConnection;
import com.klinik.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.SQLException;

/**
 * Entry point Aplikasi Manajemen Klinik (Java Swing + MySQL).
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan Look & Feel default jika gagal
        }

        SwingUtilities.invokeLater(() -> {
            String dbWarning = null;
            try {
                DatabaseConnection.ensureSchemaInitialized();
            } catch (SQLException ex) {
                dbWarning = "Aplikasi tidak dapat terhubung ke MySQL saat startup.\n" +
                    "Pastikan MySQL / XAMPP sudah dijalankan, lalu klik tombol 'Tes & Sambungkan' di sidebar.\n\n" +
                    "Detail: " + ex.getMessage();
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);

            if (dbWarning != null) {
                JOptionPane.showMessageDialog(
                    frame,
                    dbWarning,
                    "Peringatan Koneksi Database",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        });
    }
}
