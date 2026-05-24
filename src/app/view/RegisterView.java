package app.view;

import app.controller.AuthController;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

// View untuk halaman registrasi user baru.
public class RegisterView extends JFrame {
    private static final Color PRIMARY = new Color(74, 108, 247);
    private static final Color PRIMARY_DARK = new Color(58, 86, 198);
    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField nameField;
    private final AuthController authController;

    public RegisterView() {
        authController = new AuthController();
        initComponents();
    }

    private void initComponents() {
        setTitle("Daily Tracker - Register");
        setSize(450, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BG_COLOR);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
        ));

        // Logo
        JLabel logoLabel = new JLabel("Daily Tracker");
        logoLabel.setFont(FONT_TITLE);
        logoLabel.setForeground(PRIMARY);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Buat akun baru");
        subtitleLabel.setFont(FONT_SUBTITLE);
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Name
        JLabel nameLabel = new JLabel("Nama Lengkap");
        nameLabel.setFont(FONT_LABEL);
        nameLabel.setForeground(TEXT_DARK);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new JTextField();
        styleTextField(nameField);

        // Username
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(FONT_LABEL);
        usernameLabel.setForeground(TEXT_DARK);
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        styleTextField(usernameField);

        // Password
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(FONT_LABEL);
        passwordLabel.setForeground(TEXT_DARK);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(FONT_INPUT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setPreferredSize(new Dimension(350, 42));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Register button
        JButton registerButton = createStyledButton("Daftar", PRIMARY);
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        registerButton.addActionListener(e -> handleRegister());

        // Login link
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel loginText = new JLabel("Sudah punya akun? ");
        loginText.setFont(FONT_SUBTITLE);
        loginText.setForeground(TEXT_MUTED);
        JLabel loginLink = new JLabel("Masuk");
        loginLink.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginLink.setForeground(PRIMARY);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new LoginView().setVisible(true);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                loginLink.setForeground(PRIMARY_DARK);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                loginLink.setForeground(PRIMARY);
            }
        });
        loginPanel.add(loginText);
        loginPanel.add(loginLink);

        // Add components
        mainPanel.add(logoLabel);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(nameLabel);
        mainPanel.add(Box.createVerticalStrut(6));
        mainPanel.add(nameField);
        mainPanel.add(Box.createVerticalStrut(16));
        mainPanel.add(usernameLabel);
        mainPanel.add(Box.createVerticalStrut(6));
        mainPanel.add(usernameField);
        mainPanel.add(Box.createVerticalStrut(16));
        mainPanel.add(passwordLabel);
        mainPanel.add(Box.createVerticalStrut(6));
        mainPanel.add(passwordField);
        mainPanel.add(Box.createVerticalStrut(24));
        mainPanel.add(registerButton);
        mainPanel.add(Box.createVerticalStrut(16));
        mainPanel.add(loginPanel);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_COLOR);
        wrapper.add(mainPanel);

        setContentPane(wrapper);

        // Enter key
        passwordField.addActionListener(e -> handleRegister());
    }

    private void styleTextField(JTextField field) {
        field.setFont(FONT_INPUT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setPreferredSize(new Dimension(350, 42));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void handleRegister() {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username tidak boleh kosong!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password tidak boleh kosong!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String result = authController.register(username, password, name);
        if ("SUCCESS".equals(result)) {
            JOptionPane.showMessageDialog(this, "Registrasi berhasil! Silakan login.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginView().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, result,
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                } else {
                    g2.setColor(bgColor);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(350, 44));
        return button;
    }
}
