package view;

import model.Task;
import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class TaskTableModel extends AbstractTableModel {
    private List<Task> tasks;
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final String[] kolom = {
        "No", "Judul Tugas", "Jenis", "Detail", "Deadline", "Prioritas", "Status"
    };

    public TaskTableModel(List<Task> tasks) {
        this.tasks = new ArrayList<>(tasks);
    }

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

    @Override
    public int getRowCount() {
        return tasks.size();
    }

    @Override
    public int getColumnCount() {
        return kolom.length;
    }

    @Override
    public String getColumnName(int column) {
        return kolom[column];
    }

    @Override
    public Object getValueAt(int r, int c) {
        Task task = tasks.get(r);
        return switch (c) {
            case 0 -> r + 1;
            case 1 -> task.getJudul();
            case 2 -> task.getJenis();
            case 3 -> task.getDetail();
            case 4 -> formatDeadline(task);
            case 5 -> task.getPriority();
            case 6 -> task.isSelesai() ? "Selesai" : "Belum Selesai";
            default -> "";
        };
    }

    private String formatDeadline(Task task) {
        LocalDate deadline = task.getDeadline();
        if (deadline == null) {
            return "Tanpa deadline";
        }
        String tanggalStr = deadline.format(FORMAT_TANGGAL);

        if (task.isSelesai()) {
            return tanggalStr;
        }

        long sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
        if (sisaHari < 0) {
            return tanggalStr + "  •  Terlambat " + Math.abs(sisaHari) + " hari";
        } else if (sisaHari == 0) {
            return tanggalStr + "  •  Hari ini!";
        } else if (sisaHari == 1) {
            return tanggalStr + "  •  Besok";
        } else {
            return tanggalStr + "  •  " + sisaHari + " hari lagi";
        }
    }
}