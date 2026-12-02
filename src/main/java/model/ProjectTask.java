package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ProjectTask extends Task {
    private String namaProyek;

    public ProjectTask(String judul, LocalDate deadline, String namaProyek) {
        super(judul, deadline);
        this.namaProyek = namaProyek;
    }

    @Override
    public String getPriority() {
        long sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), getDeadline());
        if (sisaHari <= 3) {
            return "Mendesak";
        }
        return "Tinggi";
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