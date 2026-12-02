package model;

import java.time.LocalDate;

public class DailyTask extends Task {
    private String catatan;

    public DailyTask(String judul, LocalDate deadline, String catatan) {
        super(judul, deadline);
        this.catatan = catatan;
    }

    @Override
    public String getPriority() {
        return "Sedang";
    }

    @Override
    public String getJenis() {
        return "Harian";
    }

    @Override
    public String getDetail() {
        return catatan;
    }
}