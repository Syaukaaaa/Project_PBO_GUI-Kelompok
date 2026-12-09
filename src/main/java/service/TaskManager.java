package service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import database.KoneksiDB;
import database.TaskDAO;
import model.Task;
import model.TaskFactory;
//Service layer yang mengelola logika bisnis daftar tugas (Task) serta sinkronisasi dengan lapisan database (fallback ke memori jika offline).
public class TaskManager {
    // Atribut utama
    private final List<Task> daftar;
    private final TaskDAO dao;
    private boolean pakaiDatabase;
    private String pesanDatabase;
    // Constructor
    public TaskManager() {
        this.daftar = new ArrayList<>();
        this.dao = new TaskDAO();
        this.pakaiDatabase = false;
        this.pesanDatabase = "";
        hubungkanDatabase();
    }
    // Inisialisasi koneksi & pemuatan data awal dari database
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
    // Operasi CRUD & manipulasi state tugas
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
        if (!isIndexValid(index)) {
            return;
        }
        Task task = daftar.remove(index);
        if (bisaSinkronDatabase(task)) {
            try {
                dao.hapus(task.getId());
            } catch (Exception e) {
                System.out.println("Gagal menghapus dari database: " + e.getMessage());
            }
        }
    }
    public void tandaiSelesai(int index) {
        if (!isIndexValid(index)) {
            return;
        }
        Task task = daftar.get(index);
        task.tandaiSelesai();
        if (bisaSinkronDatabase(task)) {
            try {
                dao.tandaiSelesai(task.getId());
            } catch (Exception e) {
                System.out.println("Gagal mengubah status di database: " + e.getMessage());
            }
        }
    }
    // Query & filter data
    public List<Task> getSemuaTask() {
        return daftar;
    }
    public List<Task> filterByJenis(String jenis) {
        return daftar.stream()
                .filter(t -> t.getJenis().equalsIgnoreCase(jenis))
                .collect(Collectors.toList());
    }
    // Status getters
    public boolean isPakaiDatabase() {
        return pakaiDatabase;
    }
    public String getPesanDatabase() {
        return pesanDatabase;
    }
    // Helper methods internal
    private boolean isIndexValid(int index) {
        return index >= 0 && index < daftar.size();
    }
    private boolean bisaSinkronDatabase(Task task) {
        return pakaiDatabase && task.getId() > 0;
    }
}