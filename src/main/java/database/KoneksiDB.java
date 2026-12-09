package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//Utility class untuk mengelola koneksi dan inisialisasi skema database PostgreSQL Sesuaikan konstanta USER dan PASS dengan konfigurasi PostgreSQL lokal.
public final class KoneksiDB {
    // Konfigurasi koneksi PostgreSQL
    private static final String HOST = "jdbc:postgresql://localhost:5432/";
    private static final String DB_DEFAULT = "postgres";
    private static final String NAMA_DB = "db_todo";
    private static final String USER = "postgres";
    private static final String PASS = "suksesmasamudaku137259694";
    // Mencegah instansiasi kelas utility
    private KoneksiDB() {
        throw new UnsupportedOperationException("Utility class tidak dapat diinstansiasi");
    }
//Membuka koneksi aktif menuju database aplikasi (db_todo).
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(HOST + NAMA_DB, USER, PASS);
    }
    //Menyiapkan database dan tabel utama secara otomatis jika belum tersedia.
    public static void siapkanDatabase() throws SQLException {
        buatDatabaseJikaBelumAda();
        buatTabelTasksJikaBelumAda();
    }
    // Membuat database db_todo melalui database bawaan "postgres"
    private static void buatDatabaseJikaBelumAda() throws SQLException {
        String cekDbSql = "SELECT 1 FROM pg_database WHERE datname = ?";
        try (Connection conn = DriverManager.getConnection(HOST + DB_DEFAULT, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(cekDbSql)) {

            ps.setString(1, NAMA_DB);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    try (Statement stmt = conn.createStatement()) {
                        stmt.executeUpdate("CREATE DATABASE " + NAMA_DB);
                    }
                }
            }
        }
    }
    // Membuat tabel tasks di dalam database db_todo
    private static void buatTabelTasksJikaBelumAda() throws SQLException {
        String createTableSql = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id SERIAL PRIMARY KEY,
                    judul VARCHAR(200) NOT NULL,
                    deadline DATE NULL,
                    selesai BOOLEAN NOT NULL DEFAULT FALSE,
                    jenis VARCHAR(20) NOT NULL,
                    detail VARCHAR(200)
                )
                """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createTableSql);
        }
    }
}