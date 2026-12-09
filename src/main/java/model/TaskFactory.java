package model;
import java.time.LocalDate;

//Factory class untuk membuat instansiasi subclass Task berdasarkan jenisnya. Digunakan oleh lapisan service (TaskManager) dan persistence (TaskDAO).
public final class TaskFactory {
    // Mencegah instansiasi kelas utility/factory
    private TaskFactory() {
        throw new UnsupportedOperationException("Utility class tidak dapat diinstansiasi");
    }
    public static Task buat(String jenis, String judul, LocalDate deadline, String detail) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis tugas tidak boleh null");
        }
        return switch (jenis) {
            case "Akademik" -> new AcademicTask(judul, deadline, detail);
            case "Harian" -> new DailyTask(judul, deadline, detail);
            case "Proyek" -> new ProjectTask(judul, deadline, detail);
            default -> throw new IllegalArgumentException("Jenis tugas tidak dikenal: " + jenis);
        };
    }
}