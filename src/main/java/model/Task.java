package model;

import java.time.LocalDate;

public abstract class Task {
    private String judul;
    private LocalDate deadline;
    private boolean selesai;

    public Task(String judul, LocalDate deadline) {
        this.judul = judul;
        this.deadline = deadline;
        this.selesai = false;
    }

    public abstract String getPriority();
    public abstract String getJenis();
    public abstract String getDetail();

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