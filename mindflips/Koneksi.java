package mindflips;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    public Connection con;

    private static final String URL  = "jdbc:mysql://localhost:3306/mindflips";
    private static final String USER = "root";
    private static final String PASS = "";
    public Koneksi() {
        try {
            con = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Koneksi ke database mindflips berhasil!");
        } catch (SQLException e) {
            System.out.println("Koneksi GAGAL: " + e.getMessage());
        }
    }

    // Tutup koneksi saat aplikasi ditutup
    public void closeConnection() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
                System.out.println("Koneksi ditutup.");
            }
        } catch (SQLException e) {
            System.out.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Koneksi k = new Koneksi();
        if (k.con != null) {
            System.out.println("✓ Database mindflips siap digunakan.");
        } else {
            System.out.println("✗ Periksa: XAMPP nyala? Database 'mindflips' sudah dibuat?");
        }
        k.closeConnection();
    }
}