package mindflips;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameSession {

    private Player player;
    private int idKategori;
    private List<Card> cards;       // semua kartu di papan (front + back versi)
    private Card firstFlipped;      // kartu pertama yang dibalik
    private Card secondFlipped;     // kartu kedua yang dibalik
    private int score;
    private int attempts;           // jumlah percobaan pasang
    private int matchedPairs;       // pasangan yang sudah cocok
    private int totalPairs;         // total pasangan di sesi ini
    private long startTime;         // waktu mulai (ms)
    private boolean gameOver;

    public GameSession(Player player, int idKategori, List<Card> sourceCards) {
        this.player      = player;
        this.idKategori  = idKategori;
        this.score       = 0;
        this.attempts    = 0;
        this.matchedPairs = 0;
        this.gameOver    = false;
        this.firstFlipped  = null;
        this.secondFlipped = null;

        // Ambil maks 6 pasang kartu (12 kartu di papan) dari sourceCards
        int maxPairs = Math.min(6, sourceCards.size());
        List<Card> selected = new ArrayList<>(sourceCards.subList(0, maxPairs));
        this.totalPairs = maxPairs;

        // Buat daftar kartu papan:
        // Setiap kartu sumber dipecah jadi 2 — satu kartu "front" dan satu kartu "back"
        // Pasangan dikenali dari idKartu yang sama
        this.cards = new ArrayList<>();
        for (Card c : selected) {
            // Kartu sisi depan (tampil frontText, sisi tersembunyi = frontText)
            Card front = new Card(c.getIdKartu(), c.getFrontText(), c.getFrontText(), c.getIdKategori());
            // Kartu sisi belakang (tampil backText, sisi tersembunyi = backText)
            Card back  = new Card(c.getIdKartu(), c.getBackText(), c.getBackText(), c.getIdKategori());
            this.cards.add(front);
            this.cards.add(back);
        }

        // Acak urutan kartu di papan
        Collections.shuffle(this.cards);

        this.startTime = System.currentTimeMillis();
    }

    // Dipanggil saat pemain klik sebuah kartu
    // Return: "wait" = tunggu kartu ke-2, "match" = pasangan cocok, "nomatch" = tidak cocok, "ignore" = kartu tidak valid diklik
    public String flipCard(Card card) {
        if (card.isMatched() || card.isFlipped() || gameOver) return "ignore";

        card.flip();

        if (firstFlipped == null) {
            firstFlipped = card;
            return "wait";
        } else {
            secondFlipped = card;
            attempts++;
            return checkMatch();
        }
    }

    private String checkMatch() {
        // Pasangan cocok jika idKartu sama DAN kartu berbeda objek
        if (firstFlipped.getIdKartu() == secondFlipped.getIdKartu()
                && firstFlipped != secondFlipped) {
            firstFlipped.setMatched(true);
            secondFlipped.setMatched(true);
            matchedPairs++;

            // Skor: +100 per pasangan, bonus -5 per percobaan gagal sebelumnya
            score += Math.max(50, 100 - (attempts - matchedPairs) * 5);

            firstFlipped  = null;
            secondFlipped = null;

            if (matchedPairs == totalPairs) {
                gameOver = true;
            }
            return "match";
        } else {
            // Tidak cocok — kartu akan di-reset dari luar setelah jeda sebentar
            return "nomatch";
        }
    }

    // Dipanggil setelah jeda animasi "nomatch" — tutup kembali dua kartu
    public void resetUnmatched() {
        if (firstFlipped != null)  firstFlipped.reset();
        if (secondFlipped != null) secondFlipped.reset();
        firstFlipped  = null;
        secondFlipped = null;
    }

    // Hitung waktu bermain dalam detik
    public int getElapsedSeconds() {
        return (int) ((System.currentTimeMillis() - startTime) / 1000);
    }

    // Getters
    public List<Card> getCards()     { return cards; }
    public int getScore()            { return score; }
    public int getAttempts()         { return attempts; }
    public int getMatchedPairs()     { return matchedPairs; }
    public int getTotalPairs()       { return totalPairs; }
    public boolean isGameOver()      { return gameOver; }
    public Player getPlayer()        { return player; }
    public int getIdKategori()       { return idKategori; }
    public Card getFirstFlipped()    { return firstFlipped; }
    public Card getSecondFlipped()   { return secondFlipped; }
}
