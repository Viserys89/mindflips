package mindflips;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class LeaderboardForm extends JFrame {

    private Koneksi kon;

    public LeaderboardForm(Koneksi kon) {
        this.kon = kon;
        initComponents();
        loadData();
    }

    private void initComponents() {
        setTitle("MindFlips — Leaderboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 18));
        headerPanel.setBackground(new Color(245, 158, 11));
        headerPanel.setPreferredSize(new Dimension(560, 70));

        JLabel lblTitle = new JLabel("🏆  Leaderboard — Top 20");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // Tabel
        String[] columns = {"#", "Username", "Kategori", "Skor", "Waktu", "Tanggal"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 235));
        table.setSelectionBackground(new Color(199, 210, 254));

        // Style header tabel
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(245, 158, 11));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        // Lebar kolom
        table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(16, 20, 10, 20));

        // Simpan model ke field agar loadData bisa akses
        this.tableModel = model;

        // Tombol tutup
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(new Color(245, 247, 250));
        JButton btnTutup = new JButton("Tutup");
        btnTutup.setFont(new Font("Arial", Font.PLAIN, 13));
        btnTutup.setBackground(new Color(99, 102, 241));
        btnTutup.setForeground(Color.WHITE);
        btnTutup.setFocusPainted(false);
        btnTutup.setBorderPainted(false);
        btnTutup.setPreferredSize(new Dimension(120, 36));
        btnTutup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTutup.addActionListener(e -> this.dispose());
        btnPanel.add(btnTutup);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scroll, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private DefaultTableModel tableModel;

    private void loadData() {
        String sql = "SELECT u.username, k.nama_kategori, s.nilai, s.waktu_selesai, s.tanggal "
                   + "FROM skor s "
                   + "JOIN user u ON s.id_user = u.id_user "
                   + "JOIN kategori k ON s.id_kategori = k.id_kategori "
                   + "ORDER BY s.nilai DESC, s.waktu_selesai ASC "
                   + "LIMIT 20";
        try {
            PreparedStatement ps = kon.con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            int rank = 1;
            while (rs.next()) {
                String rankStr = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : String.valueOf(rank);
                tableModel.addRow(new Object[]{
                    rankStr,
                    rs.getString("username"),
                    rs.getString("nama_kategori"),
                    rs.getInt("nilai"),
                    rs.getInt("waktu_selesai") + " dtk",
                    rs.getDate("tanggal").toString()
                });
                rank++;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load leaderboard: " + e.getMessage());
        }
    }
}
