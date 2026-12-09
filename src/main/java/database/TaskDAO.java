package database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Task;
import model.TaskFactory;
public class TaskDAO {
    // INSERT, id yang dibuat database langsung disimpan ke objek Task
    public void tambah(Task task) throws SQLException {
        String sql = "INSERT INTO tasks (judul, deadline, selesai, jenis, detail) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, task.getJudul());
            if (task.punyaDeadline()) {
                ps.setDate(2, Date.valueOf(task.getDeadline()));
            } else {
                ps.setNull(2, Types.DATE);
            }
            ps.setBoolean(3, task.isSelesai());
            ps.setString(4, task.getJenis());
            ps.setString(5, task.getDetail());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    task.setId(keys.getInt("id"));
                }
            }
        }
    }
    // SELECT semua tugas
    public List<Task> getAll() throws SQLException {
        List<Task> hasil = new ArrayList<>();
        String sql = "SELECT id, judul, deadline, selesai, jenis, detail FROM tasks ORDER BY id";

        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Date tgl = rs.getDate("deadline");
                LocalDate deadline = (tgl == null) ? null : tgl.toLocalDate();

                Task task = TaskFactory.buat(
                    rs.getString("jenis"),
                    rs.getString("judul"),
                    deadline,
                    rs.getString("detail")
                );
                task.setId(rs.getInt("id"));
                task.setSelesai(rs.getBoolean("selesai"));
                hasil.add(task);
            }
        }
        return hasil;
    }
    // UPDATE status selesai
    public void tandaiSelesai(int id) throws SQLException {
        String sql = "UPDATE tasks SET selesai = TRUE WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
    // DELETE
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
