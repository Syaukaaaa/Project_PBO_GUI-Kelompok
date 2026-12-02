package model;

import java.time.LocalDate;

// Membuat objek Task sesuai jenisnya (dipakai TaskManager dan TaskDAO)
public class TaskFactory {

    public static Task buat(String jenis, String judul, LocalDate deadline, String detail) {
        return switch (jenis) {
            case "Akademik" -> new AcademicTask(judul, deadline, detail);
            case "Harian" -> new DailyTask(judul, deadline, detail);
            case "Proyek" -> new ProjectTask(judul, deadline, detail);
            default -> throw new IllegalArgumentException("Jenis tugas tidak dikenal: " + jenis);
        };
    }
}
