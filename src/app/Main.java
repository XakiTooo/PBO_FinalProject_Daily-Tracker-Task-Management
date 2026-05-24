package app;

import app.view.LoginView;

import javax.swing.*;

// Kelas utama untuk menjalankan aplikasi Daily Tracker. Entry point aplikasi - menampilkan halaman login.
public class Main {
    public static void main(String[] args) {
        // Gunakan Swing thread untuk UI
        SwingUtilities.invokeLater(() -> {
            try {
                // Set Look and Feel agar tampilan lebih modern
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                // Kustomisasi UIManager defaults
                UIManager.put("OptionPane.messageFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
                UIManager.put("OptionPane.buttonFont", new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
                UIManager.put("TextField.font", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
                UIManager.put("ComboBox.font", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
                UIManager.put("Table.font", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
                UIManager.put("TableHeader.font", new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Tampilkan halaman login
            LoginView loginView = new LoginView();
            loginView.setVisible(true);
        });
    }
}
