package mindflips;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class KelolaKartuForm extends JFrame {

    private AdminPlayer admin;
    private Koneksi kon;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtFront, txtBack;
    private JComboBox<String> cmbKategori;
    private java.util.List<Integer> kategoriIds = new java.util.ArrayList<>();

    public KelolaKartuForm(AdminPlayer admin, Koneksi kon) {
        this.admin = admin;
        this.kon   = kon;
        initComponents();
        loadKategoriCombo();
        loadTableData();
    }

    private void initComponents() {
        setTitle("MindFlips — Kelola Kartu Soal");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(680, 580);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 18));
        headerPanel.setBackground(new Color(16, 185, 129));
        headerPanel.setPreferredSize(new Dimension(680, 70));
        JLabel lblTitle = new JLabel("⚙  Kelola Kartu Soal");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // Panel form tambah kartu
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(245, 247, 250));
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Tambah Kartu Baru", 0, 0,
            new Font("Arial", Font.BOLD, 12), new Color(80, 80, 80)
        ));
        formPanel.setBorder(new CompoundBorder(
            new EmptyBorder(10, 16, 6, 16),
            formPanel.getBorder()
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Kategori
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Kategori:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        cmbKategori = new JComboBox<>();
        cmbKategori.setFont(new Font("Arial", Font.PLAIN, 13));
        formPanel.add(cmbKategori, gbc);

        // Front text
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Teks Depan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtFront = new JTextField();
        txtFront.setFont(new Font("Arial", Font.PLAIN, 13));
        formPanel.add(txtFront, gbc);

        // Back text
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Teks Belakang:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtBack = new JTextField();
        txtBack.setFont(new Font("Arial", Font.PLAIN, 13));
        formPanel.add(txtBack, gbc);

        // Tombol Tambah
        gbc.gridx = 1; gbc.gridy = 3;
        JButton btnTambah = new JButton("Tambah Kartu");
        btnTambah.setFont(new Font("Arial", Font.BOLD, 13));
        btnTambah.setBackground(new Color(16, 185, 129));
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setFocusPainted(false);
        btnTambah.setBorderPainted(false);
        btnTambah.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTambah.addActionListener(e -> handleTambah());
        formPanel.add(btnTambah, gbc);

        // Tabel kartu
        String[] cols = {"ID", "Teks Depan", "Teks Belakang", "Kategori"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(187, 247, 208));

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 16, 0, 16));

        // Panel tombol bawah
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        btnPanel.setBackground(new Color(245, 247, 250));

        JButton btnHapus = new JButton("Hapus Kartu Terpilih");
        btnHapus.setFont(new Font("Arial", Font.PLAIN, 13));
        btnHapus.setBackground(new Color(239, 68, 68));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFocusPainted(false);
        btnHapus.setBorderPainted(false);
        btnHapus.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHapus.addActionListener(e -> handleHapus());

        JButton btnTutup = new JButton("Tutup");
        btnTutup.setFont(new Font("Arial", Font.PLAIN, 13));
        btnTutup.setBackground(Color.WHITE);
        btnTutup.setForeground(new Color(99, 102, 241));
        btnTutup.setFocusPainted(false);
        btnTutup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTutup.addActionListener(e -> this.dispose());

        btnPanel.add(btnHapus);
        btnPanel.add(btnTutup);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.PAGE_START);
        mainPanel.add(scroll, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void loadKategoriCombo() {
        String sql = "SELECT id_kategori, nama_kategori FROM kategori ORDER BY level, nama_kategori";
        try {
            PreparedStatement ps = kon.con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                kategoriIds.add(rs.getInt("id_kategori"));
                cmbKategori.addItem(rs.getString("nama_kategori"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load kategori: " + e.getMessage());
        }
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        String sql = "SELECT k.id_kartu, k.front_text, k.back_text, kat.nama_kategori "
                   + "FROM kartu k JOIN kategori kat ON k.id_kategori = kat.id_kategori "
                   + "ORDER BY kat.nama_kategori, k.id_kartu";
        try {
            PreparedStatement ps = kon.con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_kartu"),
                    rs.getString("front_text"),
                    rs.getString("back_text"),
                    rs.getString("nama_kategori")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load data kartu: " + e.getMessage());
        }
    }

    private void handleTambah() {
        String front = txtFront.getText().trim();
        String back  = txtBack.getText().trim();
        if (front.isEmpty() || back.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Teks depan dan belakang tidak boleh kosong.");
            return;
        }
        int idKategori = kategoriIds.get(cmbKategori.getSelectedIndex());
        admin.tambahKartu(kon, front, back, idKategori);
        JOptionPane.showMessageDialog(this, "Kartu berhasil ditambahkan!");
        txtFront.setText("");
        txtBack.setText("");
        loadTableData();
    }

    private void handleHapus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kartu yang ingin dihapus.");
            return;
        }
        int idKartu = (int) tableModel.getValueAt(row, 0);
        int konfirm = JOptionPane.showConfirmDialog(this,
            "Hapus kartu ID " + idKartu + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirm == JOptionPane.YES_OPTION) {
            admin.hapusKartu(kon, idKartu);
            JOptionPane.showMessageDialog(this, "Kartu berhasil dihapus.");
            loadTableData();
        }
    }
}
