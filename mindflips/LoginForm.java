package mindflips;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginForm extends JFrame {

    private Koneksi kon;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;

    public LoginForm() {
        kon = new Koneksi();
        initComponents();
    }

    private void initComponents() {
        setTitle("MindFlips — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 440);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel utama
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Panel header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(99, 102, 241));  // indigo
        headerPanel.setPreferredSize(new Dimension(420, 80));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 20));

        JLabel lblTitle = new JLabel("🃏 MindFlips");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // Panel form
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(245, 247, 250));
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        // Label username
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Arial", Font.PLAIN, 13));
        formPanel.add(lblUser, gbc);

        // Field username
        gbc.gridy = 1;
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 13));
        txtUsername.setPreferredSize(new Dimension(300, 34));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        formPanel.add(txtUsername, gbc);

        // Label password
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 0, 5, 0);
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Arial", Font.PLAIN, 13));
        formPanel.add(lblPass, gbc);

        // Field password
        gbc.gridy = 3;
        gbc.insets = new Insets(5, 0, 5, 0);
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 13));
        txtPassword.setPreferredSize(new Dimension(300, 34));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        formPanel.add(txtPassword, gbc);

        // Panel tombol
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(new Color(245, 247, 250));

        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogin.setBackground(new Color(99, 102, 241));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(120, 36));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> handleLogin());

        btnRegister = new JButton("Register");
        btnRegister.setFont(new Font("Arial", Font.PLAIN, 13));
        btnRegister.setBackground(Color.WHITE);
        btnRegister.setForeground(new Color(99, 102, 241));
        btnRegister.setFocusPainted(false);
        btnRegister.setPreferredSize(new Dimension(120, 36));
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.addActionListener(e -> openRegister());

        btnPanel.add(btnLogin);
        btnPanel.add(btnRegister);

        gbc.gridy = 4;
        gbc.insets = new Insets(16, 0, 0, 0);
        formPanel.add(btnPanel, gbc);

        // Enter key di password field = trigger login
        txtPassword.addActionListener(e -> handleLogin());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username dan password tidak boleh kosong.");
            return;
        }

        try {
            // Cek apakah username ada
            String sqlUser = "SELECT * FROM user WHERE username = ?";
            PreparedStatement psUser = kon.con.prepareStatement(sqlUser);
            psUser.setString(1, username);
            ResultSet rsUser = psUser.executeQuery();

            if (!rsUser.next()) {
                // Username tidak ada — cek apakah password-nya ada di akun lain
                String sqlPass = "SELECT * FROM user WHERE password = ?";
                PreparedStatement psPass = kon.con.prepareStatement(sqlPass);
                psPass.setString(1, password);
                ResultSet rsPass = psPass.executeQuery();

                if (!rsPass.next()) {
                    showError("Username dan password salah.");
                } else {
                    showError("Username salah.");
                }
                return;
            }

            // Username ditemukan, cek password
            String dbPassword = rsUser.getString("password");
            if (!dbPassword.equals(password)) {
                showError("Password salah.");
                return;
            }

            // Login berhasil — buat object Player
            int    idUser  = rsUser.getInt("id_user");
            String role    = rsUser.getString("role");

            Player player;
            if ("admin".equals(role)) {
                player = new AdminPlayer(idUser, username, password);
            } else {
                player = new Player(idUser, username, password, role);
            }

            JOptionPane.showMessageDialog(this,
                "Selamat datang, " + username + "! 🎉",
                "Login Berhasil", JOptionPane.INFORMATION_MESSAGE);

            // Buka MainMenu, tutup LoginForm
            new MainMenu(player, kon).setVisible(true);
            this.dispose();

        } catch (SQLException e) {
            showError("Error database: " + e.getMessage());
        }
    }

    private void openRegister() {
        new RegisterForm(kon).setVisible(true);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Login Gagal", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
