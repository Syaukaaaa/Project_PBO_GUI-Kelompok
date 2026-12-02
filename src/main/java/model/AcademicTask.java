package model;

import java.time.LocalDate;

public class AcademicTask extends Task {
    private String mataKuliah;

    public AcademicTask(String judul, LocalDate deadline, String mataKuliah) {
        super(judul, deadline);
        this.mataKuliah = mataKuliah;
    }

    @Override
    public String getPriority() {
        return "Tinggi";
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