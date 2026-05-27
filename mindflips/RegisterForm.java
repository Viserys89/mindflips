package mindflips;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class RegisterForm extends JFrame {

    private Koneksi kon;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirm;
    private JButton btnDaftar;

    public RegisterForm(Koneksi kon) {
        this.kon = kon;
        initComponents();
    }

    private void initComponents() {
        setTitle("MindFlips — Register");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 380);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        headerPanel.setBackground(new Color(99, 102, 241));
        headerPanel.setPreferredSize(new Dimension(420, 80));

        JLabel lblTitle = new JLabel("🃏 MindFlips — Daftar Akun");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(245, 247, 250));
        formPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(makeLabel("Username"), gbc);
        gbc.gridy = 1;
        txtUsername = makeTextField();
        formPanel.add(txtUsername, gbc);

        // Password
        gbc.gridy = 2; gbc.insets = new Insets(10, 0, 5, 0);
        formPanel.add(makeLabel("Password"), gbc);
        gbc.gridy = 3; gbc.insets = new Insets(5, 0, 5, 0);
        txtPassword = new JPasswordField();
        styleField(txtPassword);
        formPanel.add(txtPassword, gbc);

        // Konfirmasi password
        gbc.gridy = 4; gbc.insets = new Insets(10, 0, 5, 0);
        formPanel.add(makeLabel("Konfirmasi Password"), gbc);
        gbc.gridy = 5; gbc.insets = new Insets(5, 0, 5, 0);
        txtConfirm = new JPasswordField();
        styleField(txtConfirm);
        formPanel.add(txtConfirm, gbc);

        // Tombol daftar
        btnDaftar = new JButton("Daftar");
        btnDaftar.setFont(new Font("Arial", Font.BOLD, 13));
        btnDaftar.setBackground(new Color(99, 102, 241));
        btnDaftar.setForeground(Color.WHITE);
        btnDaftar.setFocusPainted(false);
        btnDaftar.setPreferredSize(new Dimension(300, 36));
        btnDaftar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDaftar.addActionListener(e -> handleRegister());

        gbc.gridy = 6; gbc.insets = new Insets(16, 0, 0, 0);
        formPanel.add(btnDaftar, gbc);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void handleRegister() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirm  = new String(txtConfirm.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showMsg("Username dan password tidak boleh kosong.", "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (username.length() < 3) {
            showMsg("Username minimal 3 karakter.", "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 4) {
            showMsg("Password minimal 4 karakter.", "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            showMsg("Konfirmasi password tidak cocok.", "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Cek apakah username sudah dipakai
            String sqlCek = "SELECT id_user FROM user WHERE username = ?";
            PreparedStatement psCek = kon.con.prepareStatement(sqlCek);
            psCek.setString(1, username);
            ResultSet rs = psCek.executeQuery();
            if (rs.next()) {
                showMsg("Username '" + username + "' sudah digunakan.", "Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Simpan user baru
            String sqlInsert = "INSERT INTO user (username, password, role) VALUES (?, ?, 'user')";
            PreparedStatement psInsert = kon.con.prepareStatement(sqlInsert);
            psInsert.setString(1, username);
            psInsert.setString(2, password);
            psInsert.executeUpdate();

            showMsg("Akun berhasil dibuat! Silakan login.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            this.dispose();

        } catch (SQLException e) {
            showMsg("Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper UI
    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        return lbl;
    }

    private JTextField makeTextField() {
        JTextField tf = new JTextField();
        styleField(tf);
        return tf;
    }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Arial", Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(300, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    private void showMsg(String msg, String title, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }
}
