package view;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Task;
// Model tabel Swing untuk menampilkan daftar objek Task pada JTable
public class TaskTableModel extends AbstractTableModel {
    // Konstanta format tanggal dan struktur kolom
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String[] KOLOM = {
        "No", "Judul Tugas", "Jenis", "Detail", "Deadline", "Prioritas", "Status"
    };
    private static final int COL_NO = 0;
    private static final int COL_JUDUL = 1;
    private static final int COL_JENIS = 2;
    private static final int COL_DETAIL = 3;
    private static final int COL_DEADLINE = 4;
    private static final int COL_PRIORITAS = 5;
    private static final int COL_STATUS = 6;
    // Data sumber tabel
    private List<Task> tasks;
    // Constructor
    public TaskTableModel(List<Task> tasks) {
        this.tasks = new ArrayList<>(tasks);
    }
    // Pembaruan data dan akses baris
    public void setTasks(List<Task> tasks) {
        this.tasks = new ArrayList<>(tasks);
        fireTableDataChanged();
    }
    public Task getTaskAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < tasks.size()) {
            return tasks.get(rowIndex);
        }
        return null;
    }
    // Implementasi kontrak AbstractTableModel
    @Override
    public int getRowCount() {
        return tasks.size();
    }
    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }
    @Override
    public String getColumnName(int column) {
        return KOLOM[column];
    }
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Task task = tasks.get(rowIndex);
        return switch (columnIndex) {
            case COL_NO -> rowIndex + 1;
            case COL_JUDUL -> task.getJudul();
            case COL_JENIS -> task.getJenis();
            case COL_DETAIL -> task.getDetail();
            case COL_DEADLINE -> formatDeadline(task);
            case COL_PRIORITAS -> task.getPriority();
            case COL_STATUS -> task.isSelesai() ? "Selesai" : "Belum Selesai";
            default -> "";
        };
    }
    // Helper pemformatan tampilan deadline beserta sisa hari
    private String formatDeadline(Task task) {
        if (!task.punyaDeadline()) {
            return "Tanpa deadline";
        }
        LocalDate deadline = task.getDeadline();
        String tanggalStr = deadline.format(FORMAT_TANGGAL);

        if (task.isSelesai()) {
            return tanggalStr;
        }
        long sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
        if (sisaHari < 0) {
            return tanggalStr + "  •  Terlambat " + Math.abs(sisaHari) + " hari";
        }
        if (sisaHari == 0) {
            return tanggalStr + "  •  Hari ini!";
        }
        if (sisaHari == 1) {
            return tanggalStr + "  •  Besok";
        }
        return tanggalStr + "  •  " + sisaHari + " hari lagi";
    }
}