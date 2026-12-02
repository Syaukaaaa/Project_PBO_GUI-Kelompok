package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class Task {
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
    // Tugas yang sudah selesai tidak pernah Mendesak.
    public String getPriority() {
        if (!selesai) {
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

    public String getJudul() {
        return judul;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public boolean isSelesai() {
        return selesai;
    }
}