package model;
import java.time.LocalDate;
//Kelas turunan Task yang merepresentasikan tugas perkuliahan/akademik.
public class AcademicTask extends Task {
    // Konstanta ambang batas hari mendesak (dapat diakses dari luar kelas)
    public static final int BATAS_MENDESAK_HARI = 2;
    // Atribut spesifik
    private final String mataKuliah;
    // Constructor
    public AcademicTask(String judul, LocalDate deadline, String mataKuliah) {
        super(judul, deadline);
        this.mataKuliah = mataKuliah;
    }
    // Implementasi methods dari kelas Task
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
        return "Akademik";
    }
    @Override
    public String getDetail() {
        return mataKuliah;
    }
}