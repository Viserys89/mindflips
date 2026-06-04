package mindflips;

import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class PilihKategoriForm extends JFrame {

    private Player player;
    private Koneksi kon;
    private JList<String> listKategori;
    private DefaultListModel<String> listModel;
    private List<Integer> idList; // menyimpan id_kategori sesuai urutan list

    public PilihKategoriForm(Player player, Koneksi kon) {
        this.player  = player;
        this.kon     = kon;
        this.idList  = new ArrayList<>();
        initComponents();
        loadKategori();
    }

    private void initComponents() {
        setTitle("MindFlips — Pilih Kategori");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        headerPanel.setBackground(new Color(99, 102, 241));
        headerPanel.setPreferredSize(new Dimension(420, 70));

        JLabel lblTitle = new JLabel("Pilih Kategori Permainan");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // List kategori
        listModel = new DefaultListModel<>();
        listKategori = new JList<>(listModel);
        listKategori.setFont(new Font("Arial", Font.PLAIN, 14));
        listKategori.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listKategori.setFixedCellHeight(44);
        listKategori.setSelectionBackground(new Color(199, 210, 254));
        listKategori.setSelectionForeground(new Color(55, 48, 163));
        listKategori.setBorder(new EmptyBorder(8, 16, 8, 16));

        JScrollPane scrollPane = new JScrollPane(listKategori);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        scrollPane.setBackground(new Color(245, 247, 250));

        // Info jumlah kartu
        JLabel lblInfo = new JLabel("Setiap sesi: 6 pasang kartu (12 kartu di papan)");
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 12));
        lblInfo.setForeground(new Color(120, 120, 140));
        lblInfo.setHorizontalAlignment(SwingConstants.CENTER);

        // Panel tombol
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.setBackground(new Color(245, 247, 250));

        JButton btnMain = new JButton("Mulai Bermain");
        btnMain.setFont(new Font("Arial", Font.BOLD, 14));
        btnMain.setBackground(new Color(99, 102, 241));
        btnMain.setForeground(Color.WHITE);
        btnMain.setFocusPainted(false);
        btnMain.setPreferredSize(new Dimension(160, 40));
        btnMain.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMain.setBorderPainted(false);
        btnMain.addActionListener(e -> handleMulai());

        JButton btnBack = new JButton("Kembali");
        btnBack.setFont(new Font("Arial", Font.PLAIN, 13));
        btnBack.setBackground(Color.WHITE);
        btnBack.setForeground(new Color(99, 102, 241));
        btnBack.setFocusPainted(false);
        btnBack.setPreferredSize(new Dimension(120, 40));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> handleBack());

        btnPanel.add(btnBack);
        btnPanel.add(btnMain);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(new Color(245, 247, 250));
        southPanel.add(lblInfo, BorderLayout.NORTH);
        southPanel.add(btnPanel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void loadKategori() {
        String sql = "SELECT id_kategori, nama_kategori, level FROM kategori ORDER BY level, nama_kategori";
        try {
            PreparedStatement ps = kon.con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int    id    = rs.getInt("id_kategori");
                String nama  = rs.getString("nama_kategori");
                int    level = rs.getInt("level");
                idList.add(id);
                listModel.addElement("  Level " + level + "  |  " + nama);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load kategori: " + e.getMessage());
        }
    }

    private void handleMulai() {
        int selectedIndex = listKategori.getSelectedIndex();
        if (selectedIndex < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori terlebih dahulu!",
                "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idKategori = idList.get(selectedIndex);

        // Load kartu dari database
        List<Card> cards = loadKartu(idKategori);
        if (cards.size() < 2) {
            JOptionPane.showMessageDialog(this,
                "Kategori ini belum punya cukup kartu (minimal 2 pasang).",
                "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Acak dan ambil maks 6 kartu sumber
        Collections.shuffle(cards);

        // Buat sesi dan buka papan permainan
        GameSession session = new GameSession(player, idKategori, cards);
        new GameBoard(session, kon).setVisible(true);
        this.dispose();
    }

    private List<Card> loadKartu(int idKategori) {
        List<Card> cards = new ArrayList<>();
        String sql = "SELECT id_kartu, front_text, back_text, id_kategori FROM kartu WHERE id_kategori = ?";
        try {
            PreparedStatement ps = kon.con.prepareStatement(sql);
            ps.setInt(1, idKategori);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cards.add(new Card(
                    rs.getInt("id_kartu"),
                    rs.getString("front_text"),
                    rs.getString("back_text"),
                    rs.getInt("id_kategori")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load kartu: " + e.getMessage());
        }
        return cards;
    }

    private void handleBack() {
        new MainMenu(player, kon).setVisible(true);
        this.dispose();
    }
}
