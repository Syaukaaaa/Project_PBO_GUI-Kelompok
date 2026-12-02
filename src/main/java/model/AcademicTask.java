package model;

import java.time.LocalDate;

public class AcademicTask extends Task {
    public static final int BATAS_MENDESAK_HARI = 2;

    private String mataKuliah;

    public AcademicTask(String judul, LocalDate deadline, String mataKuliah) {
        super(judul, deadline);
        this.mataKuliah = mataKuliah;
    }

    @Override
    protected String getPrioritasDasar() {
        return "Tinggi";
    }

    @Override
    protected int getBatasMendesakHari() {
        return BATAS_MENDESAK_HARI;
    }

    @Override
    public String getJenis() {
        return "Akademik";
    }

    @Override
    public String getDetail() {
        return mataKuliah;
    }
}