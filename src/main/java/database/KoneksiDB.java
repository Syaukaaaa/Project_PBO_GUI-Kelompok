package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Koneksi ke PostgreSQL. Sesuaikan USER dan PASS dengan PostgreSQL di laptop masing-masing.
public class KoneksiDB {
    private static final String HOST = "jdbc:postgresql://localhost:5432/";
    private static final String NAMA_DB = "db_todo";
    private static final String USER = "postgres";
    private static final String PASS = "suksesmasamudaku137259694";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(HOST + NAMA_DB, USER, PASS);
    }

    // Membuat database dan tabel jika belum ada, supaya tidak perlu menjalankan SQL manual
    public static void siapkanDatabase() throws SQLException {
        // 1) Buat database db_todo lewat database bawaan "postgres"
        try (Connection conn = DriverManager.getConnection(HOST + "postgres", USER, PASS);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1 FROM pg_database WHERE datname = '" + NAMA_DB + "'")) {

            if (!rs.next()) {
                try (Statement buat = conn.createStatement()) {
                    buat.executeUpdate("CREATE DATABASE " + NAMA_DB);
                }
            }
        }

        // 2) Buat tabel tasks di dalam db_todo
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS tasks ("
                + "id SERIAL PRIMARY KEY, "
                + "judul VARCHAR(200) NOT NULL, "
                + "deadline DATE NULL, "
                + "selesai BOOLEAN NOT NULL DEFAULT FALSE, "
                + "jenis VARCHAR(20) NOT NULL, "
                + "detail VARCHAR(200))"
            );
        }
    }
}
