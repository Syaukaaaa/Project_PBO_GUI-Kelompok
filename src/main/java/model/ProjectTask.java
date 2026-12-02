package model;

import java.time.LocalDate;

public class ProjectTask extends Task {
    public static final int BATAS_MENDESAK_HARI = 3;

    private String namaProyek;

    public ProjectTask(String judul, LocalDate deadline, String namaProyek) {
        super(judul, deadline);
        this.namaProyek = namaProyek;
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
        return "Proyek";
    }

    @Override
    public String getDetail() {
        return namaProyek;
    }
}