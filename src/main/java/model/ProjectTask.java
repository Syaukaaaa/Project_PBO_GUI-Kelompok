package model;
import java.time.LocalDate;
//Kelas turunan Task yang merepresentasikan tugas berbasis proyek.
public class ProjectTask extends Task {
    // Konstanta ambang batas hari mendesak (dapat diakses dari luar kelas)
    public static final int BATAS_MENDESAK_HARI = 3;
    // Atribut spesifik
    private final String namaProyek;
    // Constructor
    public ProjectTask(String judul, LocalDate deadline, String namaProyek) {
        super(judul, deadline);
        this.namaProyek = namaProyek;
    }
    // Implementasi hook methods dari kelas Task
    @Override
    protected String getPrioritasDasar() {
        return "Tinggi";
    }
    @Override
    protected int getBatasMendesakHari() {
        return BATAS_MENDESAK_HARI;
    }
    // Implementasi polymorphic getters
    @Override
    public String getJenis() {
        return "Proyek";
    }
    @Override
    public String getDetail() {
        return namaProyek;
    }
}