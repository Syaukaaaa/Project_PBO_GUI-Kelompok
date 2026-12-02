package service;

import model.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskManager {
    private final List<Task> daftar;

    public TaskManager() {
        this.daftar = new ArrayList<>();
    }

    public Task tambahTask(String judul, LocalDate deadline, String jenis, String detail) {
        Task taskBaru = switch (jenis) {
            case "Akademik" -> new AcademicTask(judul, deadline, detail);
            case "Harian" -> new DailyTask(judul, deadline, detail);
            case "Proyek" -> new ProjectTask(judul, deadline, detail);
            default -> throw new IllegalArgumentException("Jenis tugas tidak dikenal: " + jenis);
        };
        daftar.add(taskBaru);
        return taskBaru;
    }

    public void hapusTask(int index) {
        if (index >= 0 && index < daftar.size()) {
            daftar.remove(index);
        }
    }

    public void tandaiSelesai(int index) {
        if (index >= 0 && index < daftar.size()) {
            daftar.get(index).tandaiSelesai();
        }
    }

    public List<Task> getSemuaTask() {
        return daftar;
    }

    public List<Task> filterByJenis(String jenis) {
        return daftar.stream()
            .filter(t -> t.getJenis().equalsIgnoreCase(jenis))
            .collect(Collectors.toList());
    }
}