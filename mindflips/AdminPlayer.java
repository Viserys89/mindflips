package mindflips;

// Inheritance: AdminPlayer extends Player
// Admin bisa tambah, ubah, dan hapus kartu soal dari database
public class AdminPlayer extends Player {

    public AdminPlayer(int idUser, String username, String password) {
        super(idUser, username, password, "admin");
    }

    // Method khusus admin
    public void tambahKartu(Koneksi kon, String frontText, String backText, int idKategori) {
        String sql = "INSERT INTO kartu (front_text, back_text, id_kategori) VALUES (?, ?, ?)";
        try {
            var ps = kon.con.prepareStatement(sql);
            ps.setString(1, frontText);
            ps.setString(2, backText);
            ps.setInt(3, idKategori);
            ps.executeUpdate();
            System.out.println("Kartu berhasil ditambahkan.");
        } catch (Exception e) {
            System.out.println("Gagal tambah kartu: " + e.getMessage());
        }
    }

    public void hapusKartu(Koneksi kon, int idKartu) {
        String sql = "DELETE FROM kartu WHERE id_kartu = ?";
        try {
            var ps = kon.con.prepareStatement(sql);
            ps.setInt(1, idKartu);
            ps.executeUpdate();
            System.out.println("Kartu id=" + idKartu + " berhasil dihapus.");
        } catch (Exception e) {
            System.out.println("Gagal hapus kartu: " + e.getMessage());
        }
    }

    @Override
    public String toString() {
        return "AdminPlayer{id=" + idUser + ", username='" + username + "'}";
    }
}
