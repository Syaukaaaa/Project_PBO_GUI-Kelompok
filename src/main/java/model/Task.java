package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class Task {
    private int id; // diisi database, 0 berarti belum tersimpan
    private String judul;
    private LocalDate deadline;
    private boolean selesai;

    public Task(String judul, LocalDate deadline) {
        this.judul = judul;
        this.deadline = deadline;
        this.selesai = false;
    }

    // Diisi oleh subclass (polymorphism)
    protected abstract String getPrioritasDasar();
    protected abstract int getBatasMendesakHari();

    public abstract String getJenis();
    public abstract String getDetail();

    // Tugas aktif yang sisa waktunya <= ambang subclass (termasuk yang terlambat) = Mendesak.
    // Tugas yang sudah selesai atau tanpa deadline tidak pernah Mendesak.
    public String getPriority() {
        if (!selesai && deadline != null) {
            long sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
            if (sisaHari <= getBatasMendesakHari()) {
                return "Mendesak";
            }
        }
        return getPrioritasDasar();
    }

    public void tandaiSelesai() {
        this.selesai = true;
    }

    // Dipakai saat memuat data dari database
    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    // Deadline bersifat opsional, bisa bernilai null (tugas tanpa deadline)
    public boolean punyaDeadline() {
        return deadline != null;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public boolean isSelesai() {
        return selesai;
    }
}