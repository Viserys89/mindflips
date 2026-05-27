package mindflips;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class MainMenu extends JFrame {

    private Player player;
    private Koneksi kon;

    public MainMenu(Player player, Koneksi kon) {
        this.player = player;
        this.kon    = kon;
        initComponents();
    }

    private void initComponents() {
        setTitle("MindFlips — Menu Utama");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(99, 102, 241));
        headerPanel.setPreferredSize(new Dimension(480, 100));
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel lblTitle = new JLabel("🃏 MindFlips");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);

        String roleText = player.isAdmin() ? "Admin" : "Player";
        JLabel lblWelcome = new JLabel("Halo, " + player.getUsername() + "! (" + roleText + ")");
        lblWelcome.setFont(new Font("Arial", Font.PLAIN, 13));
        lblWelcome.setForeground(new Color(199, 210, 254));

        headerPanel.add(lblTitle, BorderLayout.CENTER);
        headerPanel.add(lblWelcome, BorderLayout.SOUTH);

        // Panel tombol menu
        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(new Color(245, 247, 250));
        menuPanel.setLayout(new GridLayout(0, 1, 0, 12));
        menuPanel.setBorder(new EmptyBorder(30, 60, 30, 60));

        // Tombol Mulai Bermain
        JButton btnMain = makeMenuButton("▶  Mulai Bermain", new Color(99, 102, 241), Color.WHITE);
        btnMain.addActionListener(e -> openPilihKategori());
        menuPanel.add(btnMain);

        // Tombol Leaderboard
        JButton btnLeaderboard = makeMenuButton("🏆  Leaderboard", new Color(245, 158, 11), Color.WHITE);
        btnLeaderboard.addActionListener(e -> openLeaderboard());
        menuPanel.add(btnLeaderboard);

        // Tombol Kelola Soal — hanya muncul untuk admin
        if (player.isAdmin()) {
            JButton btnKelola = makeMenuButton("⚙  Kelola Soal (Admin)", new Color(16, 185, 129), Color.WHITE);
            btnKelola.addActionListener(e -> openKelolaKartu());
            menuPanel.add(btnKelola);
        }

        // Tombol Logout
        JButton btnLogout = makeMenuButton("↩  Logout", Color.WHITE, new Color(99, 102, 241));
        btnLogout.setBorder(BorderFactory.createLineBorder(new Color(99, 102, 241)));
        btnLogout.addActionListener(e -> handleLogout());
        menuPanel.add(btnLogout);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(menuPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JButton makeMenuButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(360, 48));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorderPainted(false);
        return btn;
    }

    private void openPilihKategori() {
        new PilihKategoriForm(player, kon).setVisible(true);
        this.dispose();
    }

    private void openLeaderboard() {
        new LeaderboardForm(kon).setVisible(true);
    }

    private void openKelolaKartu() {
        new KelolaKartuForm((AdminPlayer) player, kon).setVisible(true);
    }

    private void handleLogout() {
        int konfirm = JOptionPane.showConfirmDialog(this,
            "Yakin ingin logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (konfirm == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }
}
