package model;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
//Kelas abstrak dasar yang merepresentasikan entitas tugas (Task). Menggunakan Template Method Pattern untuk kalkulasi prioritas dinamis.
public abstract class Task {
    // Atribut utama
    private int id; // 0 berarti belum tersimpan di database
    private final String judul;
    private final LocalDate deadline;
    private boolean selesai;
    // Constructor
    public Task(String judul, LocalDate deadline) {
        this.judul = judul;
        this.deadline = deadline;
        this.selesai = false;
    }
    protected abstract String getPrioritasDasar();

    protected abstract int getBatasMendesakHari();

    public abstract String getJenis();

    public abstract String getDetail();
    // Template method untuk kalkulasi prioritas dinamis
    public String getPriority() {
        if (!selesai && punyaDeadline()) {
            long sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
            if (sisaHari <= getBatasMendesakHari()) {
                return "Mendesak";
            }
        }
        return getPrioritasDasar();
    }
    // State mutators & setters
    public void tandaiSelesai() {
        this.selesai = true;
    }
    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }
    public void setId(int id) {
        this.id = id;
    }
    // Getters & helper query
    public int getId() {
        return id;
    }
    public String getJudul() {
        return judul;
    }
    public boolean punyaDeadline() {
        return deadline != null;
    }
    public LocalDate getDeadline() {
        return deadline;
    }
    public boolean isSelesai() {
        return selesai;
    }
}