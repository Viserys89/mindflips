package mindflips;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class GameBoard extends JFrame {

    private GameSession session;
    private Koneksi kon;

    private JPanel cardPanel;       // grid kartu
    private JButton[] cardButtons;  // tombol untuk setiap kartu
    private JLabel lblTimer;
    private JLabel lblScore;
    private JLabel lblPasangan;
    private Timer uiTimer;          // timer update setiap detik
    private boolean waitingReset;   // true saat menunggu jeda setelah nomatch

    // Warna kartu
    private static final Color COLOR_BACK     = new Color(99, 102, 241);    // belum dibalik
    private static final Color COLOR_FLIPPED  = new Color(255, 255, 255);   // sedang dibalik
    private static final Color COLOR_MATCHED  = new Color(16, 185, 129);    // sudah cocok
    private static final Color COLOR_NOMATCH  = new Color(239, 68, 68);     // tidak cocok (sebentar)

    public GameBoard(GameSession session, Koneksi kon) {
        this.session      = session;
        this.kon          = kon;
        this.waitingReset = false;
        initComponents();
        renderCards();
        startTimer();
    }

    private void initComponents() {
        setTitle("MindFlips — " + session.getPlayer().getUsername());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(620, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        // Konfirmasi keluar
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleQuit();
            }
        });

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // === Panel atas: info skor & timer ===
        JPanel infoPanel = new JPanel(new GridLayout(1, 3));
        infoPanel.setBackground(new Color(99, 102, 241));
        infoPanel.setPreferredSize(new Dimension(620, 64));
        infoPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        lblScore = makeInfoLabel("Skor: 0");
        lblPasangan = makeInfoLabel("Pasangan: 0 / " + session.getTotalPairs());
        lblTimer = makeInfoLabel("⏱ 0 detik");

        infoPanel.add(lblScore);
        infoPanel.add(lblPasangan);
        infoPanel.add(lblTimer);

        // === Panel kartu: grid 4 kolom ===
        cardPanel = new JPanel();
        int cols = 4;
        int rows = (int) Math.ceil(session.getCards().size() / (double) cols);
        cardPanel.setLayout(new GridLayout(rows, cols, 10, 10));
        cardPanel.setBackground(new Color(245, 247, 250));
        cardPanel.setBorder(new EmptyBorder(20, 20, 10, 20));

        // === Panel bawah: tombol keluar ===
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        bottomPanel.setBackground(new Color(245, 247, 250));

        JButton btnQuit = new JButton("Keluar");
        btnQuit.setFont(new Font("Arial", Font.PLAIN, 12));
        btnQuit.setBackground(Color.WHITE);
        btnQuit.setForeground(new Color(239, 68, 68));
        btnQuit.setFocusPainted(false);
        btnQuit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnQuit.addActionListener(e -> handleQuit());
        bottomPanel.add(btnQuit);

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(cardPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private JLabel makeInfoLabel(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void renderCards() {
        cardPanel.removeAll();
        List<Card> cards = session.getCards();
        cardButtons = new JButton[cards.size()];

        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            final int index = i;

            JButton btn = new JButton("?");
            btn.setFont(new Font("Arial", Font.BOLD, 16));
            btn.setBackground(COLOR_BACK);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(120, 80));

            btn.addActionListener(e -> handleCardClick(index));
            cardButtons[i] = btn;
        }

        for (JButton btn : cardButtons) cardPanel.add(btn);
        cardPanel.revalidate();
        cardPanel.repaint();
    }

    private void handleCardClick(int index) {
        if (waitingReset) return;

        Card card = session.getCards().get(index);
        String result = session.flipCard(card);

        switch (result) {
            case "wait" -> {
                // Tampilkan teks kartu
                cardButtons[index].setText(card.getFrontText());
                cardButtons[index].setBackground(COLOR_FLIPPED);
                cardButtons[index].setForeground(new Color(30, 30, 30));
            }
            case "match" -> {
                // Warnai kedua kartu hijau
                updateMatchedButtons();
                updateInfoPanel();
                if (session.isGameOver()) {
                    uiTimer.stop();
                    showGameOver();
                }
            }
            case "nomatch" -> {
                // Tampilkan kartu ke-2, warnai merah, lalu tutup setelah 800ms
                cardButtons[index].setText(card.getFrontText());
                cardButtons[index].setBackground(COLOR_NOMATCH);
                cardButtons[index].setForeground(Color.WHITE);

                // Cari kartu pertama dan warnai juga merah
                int firstIdx = session.getCards().indexOf(session.getFirstFlipped());
                // firstFlipped sudah di-set sebelum checkMatch, tapi sudah direset — pakai secondFlipped trick:
                // Cari tombol yang warna FLIPPED (bukan tombol ini)
                for (int i = 0; i < cardButtons.length; i++) {
                    if (i != index && cardButtons[i].getBackground().equals(COLOR_FLIPPED)) {
                        cardButtons[i].setBackground(COLOR_NOMATCH);
                    }
                }

                waitingReset = true;
                Timer delay = new Timer(800, ev -> {
                    session.resetUnmatched();
                    refreshAllButtons();
                    waitingReset = false;
                });
                delay.setRepeats(false);
                delay.start();
            }
            // "ignore" — tidak ada aksi
        }
    }

    private void updateMatchedButtons() {
        List<Card> cards = session.getCards();
        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i).isMatched()) {
                cardButtons[i].setBackground(COLOR_MATCHED);
                cardButtons[i].setForeground(Color.WHITE);
                cardButtons[i].setText(cards.get(i).getFrontText());
                cardButtons[i].setEnabled(false);
            }
        }
    }

    private void refreshAllButtons() {
        List<Card> cards = session.getCards();
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            if (c.isMatched()) {
                cardButtons[i].setBackground(COLOR_MATCHED);
                cardButtons[i].setForeground(Color.WHITE);
                cardButtons[i].setText(c.getFrontText());
                cardButtons[i].setEnabled(false);
            } else if (!c.isFlipped()) {
                cardButtons[i].setBackground(COLOR_BACK);
                cardButtons[i].setForeground(Color.WHITE);
                cardButtons[i].setText("?");
                cardButtons[i].setEnabled(true);
            }
        }
    }

    private void updateInfoPanel() {
        lblScore.setText("Skor: " + session.getScore());
        lblPasangan.setText("Pasangan: " + session.getMatchedPairs() + " / " + session.getTotalPairs());
    }

    private void startTimer() {
        uiTimer = new Timer(1000, e -> {
            lblTimer.setText("⏱ " + session.getElapsedSeconds() + " detik");
        });
        uiTimer.start();
    }

    private void showGameOver() {
        int waktu = session.getElapsedSeconds();
        int skor  = session.getScore();

        // Simpan skor ke database
        saveSkor(skor, waktu);

        String msg = "🎉 Selesai!\n\n"
                   + "Skor     : " + skor + "\n"
                   + "Waktu    : " + waktu + " detik\n"
                   + "Percobaan: " + session.getAttempts() + "x\n\n"
                   + "Skor tersimpan!";

        int opt = JOptionPane.showOptionDialog(this, msg, "Game Over",
            JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
            null, new String[]{"Main Lagi", "Menu Utama"}, "Main Lagi");

        if (opt == 0) {
            new PilihKategoriForm(session.getPlayer(), kon).setVisible(true);
        } else {
            new MainMenu(session.getPlayer(), kon).setVisible(true);
        }
        this.dispose();
    }

    private void saveSkor(int skor, int waktu) {
        String sql = "INSERT INTO skor (id_user, id_kategori, nilai, waktu_selesai, tanggal) VALUES (?,?,?,?,?)";
        try {
            PreparedStatement ps = kon.con.prepareStatement(sql);
            ps.setInt(1, session.getPlayer().getIdUser());
            ps.setInt(2, session.getIdKategori());
            ps.setInt(3, skor);
            ps.setInt(4, waktu);
            ps.setDate(5, java.sql.Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Gagal simpan skor: " + e.getMessage());
        }
    }

    private void handleQuit() {
        uiTimer.stop();
        int opt = JOptionPane.showConfirmDialog(this,
            "Yakin ingin keluar? Skor tidak akan tersimpan.",
            "Keluar", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            new MainMenu(session.getPlayer(), kon).setVisible(true);
            this.dispose();
        } else {
            uiTimer.start();
        }
    }
}
