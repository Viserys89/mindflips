package mindflips;

public class Card {

    private int idKartu;
    private String frontText;
    private String backText;
    private int idKategori;
    private boolean isFlipped;
    private boolean isMatched;

    public Card(int idKartu, String frontText, String backText, int idKategori) {
        this.idKartu    = idKartu;
        this.frontText  = frontText;
        this.backText   = backText;
        this.idKategori = idKategori;
        this.isFlipped  = false;
        this.isMatched  = false;
    }

    // Balik kartu
    public void flip() {
        if (!isMatched) {
            isFlipped = !isFlipped;
        }
    }

    // Reset kartu ke posisi tertutup
    public void reset() {
        if (!isMatched) {
            isFlipped = false;
        }
    }

    // Getters
    public int getIdKartu()     { return idKartu; }
    public String getFrontText(){ return frontText; }
    public String getBackText() { return backText; }
    public int getIdKategori()  { return idKategori; }
    public boolean isFlipped()  { return isFlipped; }
    public boolean isMatched()  { return isMatched; }

    // Setters
    public void setMatched(boolean matched) { this.isMatched = matched; }
    public void setFlipped(boolean flipped) { this.isFlipped = flipped; }

    @Override
    public String toString() {
        return "Card{id=" + idKartu + ", front='" + frontText + "', back='" + backText + "'}";
    }
}
