package service;

import database.KoneksiDB;
import database.TaskDAO;
import model.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskManager {
    private final List<Task> daftar;
    private final TaskDAO dao;
    private boolean pakaiDatabase;
    private String pesanDatabase = "";

    public TaskManager() {
        this.daftar = new ArrayList<>();
        this.dao = new TaskDAO();
        this.pakaiDatabase = false;
        hubungkanDatabase();
    }

    // Mencoba terhubung ke database dan memuat data. Jika gagal, aplikasi tetap jalan
    // memakai penyimpanan sementara di memori (data hilang saat aplikasi ditutup).
    private void hubungkanDatabase() {
        try {
            KoneksiDB.siapkanDatabase();
            daftar.addAll(dao.getAll());
            pakaiDatabase = true;
        } catch (Exception e) {
            pakaiDatabase = false;
            pesanDatabase = e.getMessage();
            System.out.println("Database tidak terhubung: " + e.getMessage());
        }
    }

    public boolean isPakaiDatabase() {
        return pakaiDatabase;
    }

    public String getPesanDatabase() {
        return pesanDatabase;
    }

    public Task tambahTask(String judul, LocalDate deadline, String jenis, String detail) {
        Task taskBaru = TaskFactory.buat(jenis, judul, deadline, detail);

        if (pakaiDatabase) {
            try {
                dao.tambah(taskBaru);
            } catch (Exception e) {
                System.out.println("Gagal menyimpan ke database: " + e.getMessage());
            }
        }

        daftar.add(taskBaru);
        return taskBaru;
    }

    public void hapusTask(int index) {
        if (index >= 0 && index < daftar.size()) {
            Task task = daftar.remove(index);

            if (pakaiDatabase && task.getId() > 0) {
                try {
                    dao.hapus(task.getId());
                } catch (Exception e) {
                    System.out.println("Gagal menghapus dari database: " + e.getMessage());
                }
            }
        }
    }

    public void tandaiSelesai(int index) {
        if (index >= 0 && index < daftar.size()) {
            Task task = daftar.get(index);
            task.tandaiSelesai();

            if (pakaiDatabase && task.getId() > 0) {
                try {
                    dao.tandaiSelesai(task.getId());
                } catch (Exception e) {
                    System.out.println("Gagal mengubah status di database: " + e.getMessage());
                }
            }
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
