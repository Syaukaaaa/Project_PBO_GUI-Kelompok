package model;

import java.time.LocalDate;

public class DailyTask extends Task {
    public static final int BATAS_MENDESAK_HARI = 1;

    private String catatan;

    public DailyTask(String judul, LocalDate deadline, String catatan) {
        super(judul, deadline);
        this.catatan = catatan;
    }

    @Override
    protected String getPrioritasDasar() {
        return "Sedang";
    }

    @Override
    protected int getBatasMendesakHari() {
        return BATAS_MENDESAK_HARI;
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