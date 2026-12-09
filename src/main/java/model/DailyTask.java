package model;
import java.time.LocalDate;
//Kelas turunan Task yang merepresentasikan tugas harian atau aktivitas pribadi.
public class DailyTask extends Task {
    // Konstanta ambang batas hari mendesak (dapat diakses dari luar kelas)
    public static final int BATAS_MENDESAK_HARI = 1;
    // Atribut spesifik
    private final String catatan;
    // Constructor
    public DailyTask(String judul, LocalDate deadline, String catatan) {
        super(judul, deadline);
        this.catatan = catatan;
    }
    // Implementasi hook methods dari kelas Task
    @Override
    protected String getPrioritasDasar() {
        return "Sedang";
    }
    @Override
    protected int getBatasMendesakHari() {
        return BATAS_MENDESAK_HARI;
    }
    // Implementasi polymorphic getters
    @Override
    public String getJenis() {
        return "Harian";
    }
    @Override
    public String getDetail() {
        return catatan;
    }
}