package view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import model.AcademicTask;
import model.DailyTask;
import model.ProjectTask;
import model.Task;
import service.TaskManager;

public class MainFrame extends JFrame {
    private final TaskManager manager;
    private final TaskTableModel model;

    // Formatter Tanggal DD-MM-YYYY
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // Navigasi Multi-Halaman (Sidebar + CardLayout)
    private CardLayout cardLayout;
    private JPanel pageContainer;
    private NavButton btnNavDashboard;
    private NavButton btnNavTasks;
    private NavButton btnNavCalendar;
    private JLabel lblBreadcrumb;
    private JLabel lblPageTitle;

    // Komponen Dashboard Overview
    private JLabel lblKpiSelesai;
    private JLabel lblKpiProgresInfo;
    private JLabel lblKpiMendesak;
    private JLabel lblKpiAktif;
    private JLabel lblKpiPersen;
    private RoundedProgressBar progressBar;
    private JPanel categoryChartContainer;
    private JPanel urgentFeedContainer;

    // Komponen Halaman Daftar Tugas (CRUD)
    private ModernTextField txtJudul;
    private ModernTextField txtDeadline;
    private JComboBox<String> cmbJenis;
    private JLabel lblDetail;
    private ModernTextField txtDetail;
    private JComboBox<String> cmbFilter;
    private JComboBox<String> cmbSort;
    private JTable table;
    private int hoveredRow = -1;

    // Komponen Halaman Kalender Tugas
    private YearMonth currentMonth;
    private LocalDate selectedCalendarDate;
    private JLabel lblCalendarMonth;
    private JPanel calendarGridPanel;
    private JLabel lblAgendaDateTitle;
    private JLabel lblAgendaSubTitle;
    private JPanel agendaListContainer;

    // Palet Warna Modern SaaS Web App
    private static final Color SIDEBAR_BG     = new Color(15, 23, 42);     // Slate 900
    private static final Color SIDEBAR_HOVER  = new Color(30, 41, 59);     // Slate 800
    private static final Color SIDEBAR_ACTIVE = new Color(79, 70, 229);    // Indigo 600
    private static final Color SIDEBAR_TEXT   = new Color(148, 163, 184);  // Slate 400

    private static final Color BG_CANVAS      = new Color(244, 246, 250);
    private static final Color BG_SURFACE     = Color.WHITE;
    private static final Color BORDER_SUBTLE  = new Color(226, 232, 240);
    private static final Color BORDER_FOCUS   = new Color(79, 70, 229);

    private static final Color INDIGO_PRIMARY = new Color(79, 70, 229);
    private static final Color INDIGO_HOVER   = new Color(67, 56, 202);
    private static final Color INDIGO_SOFT    = new Color(238, 242, 255);

    private static final Color EMERALD_MAIN   = new Color(5, 150, 105);
    private static final Color EMERALD_HOVER  = new Color(4, 120, 87);
    private static final Color EMERALD_SOFT   = new Color(236, 253, 245);

    private static final Color ROSE_MAIN      = new Color(225, 29, 72);
    private static final Color ROSE_HOVER     = new Color(190, 18, 60);
    private static final Color ROSE_SOFT      = new Color(255, 241, 242);

    private static final Color AMBER_MAIN     = new Color(217, 119, 6);
    private static final Color AMBER_SOFT     = new Color(255, 251, 235);

    private static final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    private static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    private static final Color TEXT_MUTED     = new Color(148, 163, 184);
    private static final Color ROW_HOVER      = new Color(248, 250, 252);
    private static final Color ROW_SELECTED   = new Color(238, 242, 255);

    private static final String FONT_FAMILY   = pilihFontModern();
    private static final Locale LOCALE_ID     = Locale.forLanguageTag("id-ID");

    public MainFrame() {
        this.manager = new TaskManager();
        this.currentMonth = YearMonth.now();
        this.selectedCalendarDate = LocalDate.now();
        isiDataContohAwal();
        this.model = new TaskTableModel(manager.getSemuaTask());

        setTitle("DO.IT — Daily Task Activity");
        setSize(1200, 780);
        setMinimumSize(new Dimension(1020, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initComponents();
        sinkronkanSemuaTampilan();
        tampilkanInfoDatabase();
    }

    // Memberi tahu pengguna jika database tidak terhubung (data hanya disimpan sementara)
    private void tampilkanInfoDatabase() {
        if (manager.isPakaiDatabase()) {
            return;
        }
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
            "Database PostgreSQL tidak terhubung.\n"
                + "Aplikasi tetap berjalan, tetapi data hanya disimpan sementara dan hilang saat aplikasi ditutup.\n\n"
                + "Penyebab: " + manager.getPesanDatabase(),
            "Database Tidak Terhubung", JOptionPane.WARNING_MESSAGE));
    }

    private static String pilihFontModern() {
        String[] kandidat = {"Inter", "SF Pro Display", "Segoe UI", "Noto Sans", "SansSerif"};
        String[] tersedia = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String f : kandidat) {
            for (String t : tersedia) {
                if (t.equalsIgnoreCase(f)) return f;
            }
        }
        return "SansSerif";
    }

    private void isiDataContohAwal() {
        // Jika memakai database, data berasal dari tabel tasks, jadi tidak perlu data contoh
        if (manager.isPakaiDatabase()) {
            return;
        }
        LocalDate today = LocalDate.now();
        manager.tambahTask("Project Akhir GUI OOP", today.plusDays(2), "Proyek", "DO.IT Web Dashboard");
        manager.tambahTask("Presentasi Demo PBO", today.plusDays(5), "Proyek", "Aplikasi Manajemen Tugas");
        manager.tambahTask("Laporan Praktikum Basis Data", today.plusDays(6), "Akademik", "Sistem Basis Data");
        manager.tambahTask("Quiz Algoritma & Struktur Data", today.plusDays(1), "Akademik", "Struktur Data");
        manager.tambahTask("Belanja Kebutuhan Kos", today, "Harian", "Kopi, kertas A4 & alat tulis");
        manager.tambahTask("Revisi Bab 1 Proposal", today.minusDays(1), "Akademik", "Metodologi Penelitian");
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_CANVAS);

        // 1. SIDEBAR KIRI
        root.add(buatSidebar(), BorderLayout.WEST);

        // 2. AREA UTAMA KANAN
        JPanel mainShell = new JPanel(new BorderLayout(0, 0));
        mainShell.setBackground(BG_CANVAS);

        mainShell.add(buatTopHeader(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        pageContainer = new JPanel(cardLayout);
        pageContainer.setBackground(BG_CANVAS);

        pageContainer.add(buatHalamanDashboard(), "DASHBOARD");
        pageContainer.add(buatHalamanTugas(), "TASKS");
        pageContainer.add(buatHalamanKalender(), "CALENDAR");

        mainShell.add(pageContainer, BorderLayout.CENTER);
        root.add(mainShell, BorderLayout.CENTER);
        setContentPane(root);
    }

    // =========================================================
    // NAVIGATION SIDEBAR (KIRI)
    // =========================================================
    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 16));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(new EmptyBorder(20, 16, 20, 16));

        // Brand Header
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JComponent logo = new JComponent() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(38, 38); }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INDIGO_PRIMARY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 11, 11));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("TF", (getWidth() - fm.stringWidth("TF")) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 1));
        brandText.setOpaque(false);
        JLabel lblName = new JLabel("DO.IT");
        lblName.setFont(new Font(FONT_FAMILY, Font.BOLD, 17));
        lblName.setForeground(Color.WHITE);
        JLabel lblTag = new JLabel("Daily Task Activity");
        lblTag.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        lblTag.setForeground(SIDEBAR_TEXT);
        brandText.add(lblName);
        brandText.add(lblTag);

        brandPanel.add(logo);
        brandPanel.add(brandText);

        // Menu Navigasi
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(14, 0, 0, 0));

        JLabel lblMenuCaption = new JLabel("MENU UTAMA");
        lblMenuCaption.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        lblMenuCaption.setForeground(new Color(100, 116, 139));
        lblMenuCaption.setBorder(new EmptyBorder(0, 10, 8, 0));
        lblMenuCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        navList.add(lblMenuCaption);

        btnNavDashboard = new NavButton("Dashboard", NavIconType.DASHBOARD, true);
        btnNavTasks = new NavButton("Daftar Tugas", NavIconType.TASKS, false);
        btnNavCalendar = new NavButton("Kalender Tugas", NavIconType.CALENDAR, false);

        btnNavDashboard.addActionListener(e -> pindahHalaman("DASHBOARD"));
        btnNavTasks.addActionListener(e -> pindahHalaman("TASKS"));
        btnNavCalendar.addActionListener(e -> pindahHalaman("CALENDAR"));

        navList.add(btnNavDashboard);
        navList.add(Box.createVerticalStrut(6));
        navList.add(btnNavTasks);
        navList.add(Box.createVerticalStrut(6));
        navList.add(btnNavCalendar);

        JPanel topGroup = new JPanel(new BorderLayout());
        topGroup.setOpaque(false);
        topGroup.add(brandPanel, BorderLayout.NORTH);
        topGroup.add(navList, BorderLayout.CENTER);

        // Kartu Panduan Prioritas di Bawah Sidebar (Ukuran Teks Rapi & Tidak Terpotong)
        RoundedPanel infoCard = new RoundedPanel(12, new Color(30, 41, 59), new Color(51, 65, 85));
        infoCard.setLayout(new BorderLayout(0, 6));
        infoCard.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel lblInfoTitle = new JLabel("Prioritas Otomatis");
        lblInfoTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        lblInfoTitle.setForeground(Color.WHITE);

        JLabel lblInfoDesc = new JLabel("<html><body style='width:148px; color:#94A3B8; font-size:10px; line-height:1.35;'>"
            + "Tugas aktif otomatis <b>Mendesak</b> jika tenggat: Proyek ≤ " + ProjectTask.BATAS_MENDESAK_HARI
            + " hari, Akademik ≤ " + AcademicTask.BATAS_MENDESAK_HARI + " hari, Harian ≤ " + DailyTask.BATAS_MENDESAK_HARI + " hari."
            + "</body></html>");

        infoCard.add(lblInfoTitle, BorderLayout.NORTH);
        infoCard.add(lblInfoDesc, BorderLayout.CENTER);

        sidebar.add(topGroup, BorderLayout.NORTH);
        sidebar.add(infoCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private void pindahHalaman(String pageKey) {
        cardLayout.show(pageContainer, pageKey);

        btnNavDashboard.setActive("DASHBOARD".equals(pageKey));
        btnNavTasks.setActive("TASKS".equals(pageKey));
        btnNavCalendar.setActive("CALENDAR".equals(pageKey));

        switch (pageKey) {
            case "DASHBOARD" -> {
                lblBreadcrumb.setText("Workspace  /  Dashboard Overview");
                lblPageTitle.setText("Dashboard Ringkasan Tugas");
            }
            case "TASKS" -> {
                lblBreadcrumb.setText("Workspace  /  Daftar Tugas");
                lblPageTitle.setText("Kelola & Tambah Tugas");
            }
            case "CALENDAR" -> {
                lblBreadcrumb.setText("Workspace  /  Kalender");
                lblPageTitle.setText("Kalender Jadwal & Deadline");
                renderKalender();
                updateAgendaPanel();
            }
        }
    }

    // =========================================================
    // TOP HEADER BAR (ATAS KANAN)
    // =========================================================
    private JPanel buatTopHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(BORDER_SUBTLE);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        header.setBackground(BG_SURFACE);
        header.setBorder(new EmptyBorder(14, 26, 14, 26));

        JPanel leftTitles = new JPanel(new GridLayout(2, 1, 0, 2));
        leftTitles.setOpaque(false);

        lblBreadcrumb = new JLabel("Workspace  /  Dashboard Overview");
        lblBreadcrumb.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        lblBreadcrumb.setForeground(TEXT_MUTED);

        lblPageTitle = new JLabel("Dashboard Ringkasan Tugas");
        lblPageTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        lblPageTitle.setForeground(TEXT_PRIMARY);

        leftTitles.add(lblBreadcrumb);
        leftTitles.add(lblPageTitle);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 2));
        rightActions.setOpaque(false);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", LOCALE_ID);
        JLabel lblTodayBadge = new JLabel("  " + LocalDate.now().format(fmt) + "  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(241, 245, 249));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblTodayBadge.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        lblTodayBadge.setForeground(TEXT_SECONDARY);
        lblTodayBadge.setBorder(new EmptyBorder(7, 10, 7, 10));

        ModernButton btnQuickCreate = new ModernButton("+ Buat Tugas", INDIGO_PRIMARY, INDIGO_HOVER, Color.WHITE);
        btnQuickCreate.addActionListener(e -> {
            pindahHalaman("TASKS");
            txtJudul.requestFocus();
        });

        rightActions.add(lblTodayBadge);
        rightActions.add(btnQuickCreate);

        header.add(leftTitles, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);
        return header;
    }

    // =========================================================
    // HALAMAN 1: DASHBOARD OVERVIEW
    // =========================================================
    private JPanel buatHalamanDashboard() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(BG_CANVAS);
        page.setBorder(new EmptyBorder(20, 26, 24, 26));

        // 1. 4 Kartu KPI Atas
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);

        lblKpiSelesai = new JLabel("0");
        lblKpiMendesak = new JLabel("0");
        lblKpiAktif = new JLabel("0");
        lblKpiPersen = new JLabel("0%");

        kpiGrid.add(buatKartuKpi("SELESAI", lblKpiSelesai, "Tugas yang sudah dikerjakan", EMERALD_MAIN, EMERALD_SOFT));
        kpiGrid.add(buatKartuKpi("BELUM SELESAI", lblKpiAktif, "Perlu segera dikerjakan", AMBER_MAIN, AMBER_SOFT));
        kpiGrid.add(buatKartuKpi("MENDESAK", lblKpiMendesak, "Tugas aktif yang mendekati tenggat", ROSE_MAIN, ROSE_SOFT));

        // Kartu KPI ke-4: Progress Bar
        RoundedPanel progressCard = new RoundedPanel(16, BG_SURFACE, BORDER_SUBTLE);
        progressCard.setLayout(new BorderLayout(0, 8));
        progressCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel lblCap = new JLabel("PROGRES SELESAI");
        lblCap.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        lblCap.setForeground(TEXT_SECONDARY);
        lblKpiPersen.setFont(new Font(FONT_FAMILY, Font.BOLD, 22));
        lblKpiPersen.setForeground(EMERALD_MAIN);
        topRow.add(lblCap, BorderLayout.WEST);
        topRow.add(lblKpiPersen, BorderLayout.EAST);

        progressBar = new RoundedProgressBar();
        progressBar.setPreferredSize(new Dimension(100, 10));

        lblKpiProgresInfo = new JLabel("0 dari 0 tugas selesai");
        lblKpiProgresInfo.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        lblKpiProgresInfo.setForeground(TEXT_MUTED);
        JLabel lblFoot = lblKpiProgresInfo;

        progressCard.add(topRow, BorderLayout.NORTH);
        progressCard.add(progressBar, BorderLayout.CENTER);
        progressCard.add(lblFoot, BorderLayout.SOUTH);
        kpiGrid.add(progressCard);

        page.add(kpiGrid, BorderLayout.NORTH);

        // 2. Bagian Bawah: 2 Kolom (Kiri: Distribusi Kategori & Prioritas, Kanan: Radar Tugas Terdekat)
        JPanel splitGrid = new JPanel(new GridLayout(1, 2, 18, 0));
        splitGrid.setOpaque(false);

        // Card Kiri
        RoundedPanel leftCard = new RoundedPanel(16, BG_SURFACE, BORDER_SUBTLE);
        leftCard.setLayout(new BorderLayout(0, 14));
        leftCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel leftHead = new JPanel(new GridLayout(2, 1, 0, 2));
        leftHead.setOpaque(false);
        JLabel lblChartTitle = new JLabel("Distribusi Kategori & Prioritas");
        lblChartTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        lblChartTitle.setForeground(TEXT_PRIMARY);
        JLabel lblChartSub = new JLabel("Perbandingan jumlah tugas berdasarkan kategori yang terdaftar");
        lblChartSub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lblChartSub.setForeground(TEXT_MUTED);
        leftHead.add(lblChartTitle);
        leftHead.add(lblChartSub);

        categoryChartContainer = new JPanel();
        categoryChartContainer.setLayout(new BoxLayout(categoryChartContainer, BoxLayout.Y_AXIS));
        categoryChartContainer.setOpaque(false);

        leftCard.add(leftHead, BorderLayout.NORTH);
        leftCard.add(categoryChartContainer, BorderLayout.CENTER);

        // Card Kanan
        RoundedPanel rightCard = new RoundedPanel(16, BG_SURFACE, BORDER_SUBTLE);
        rightCard.setLayout(new BorderLayout(0, 12));
        rightCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel rightHead = new JPanel(new BorderLayout());
        rightHead.setOpaque(false);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        JLabel lblFeedTitle = new JLabel("Prioritas Terdekat & Terlambat");
        lblFeedTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        lblFeedTitle.setForeground(TEXT_PRIMARY);
        JLabel lblFeedSub = new JLabel("Tugas aktif diurutkan berdasarkan urgensi & deadline");
        lblFeedSub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lblFeedSub.setForeground(TEXT_MUTED);
        titleStack.add(lblFeedTitle);
        titleStack.add(lblFeedSub);

        ModernButton btnLihatSemua = new ModernButton("Lihat Tabel >", INDIGO_SOFT, new Color(224, 231, 255), INDIGO_PRIMARY);
        btnLihatSemua.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnLihatSemua.addActionListener(e -> pindahHalaman("TASKS"));

        rightHead.add(titleStack, BorderLayout.WEST);
        rightHead.add(btnLihatSemua, BorderLayout.EAST);

        urgentFeedContainer = new JPanel();
        urgentFeedContainer.setLayout(new BoxLayout(urgentFeedContainer, BoxLayout.Y_AXIS));
        urgentFeedContainer.setOpaque(false);

        JScrollPane feedScroll = new JScrollPane(urgentFeedContainer);
        feedScroll.setBorder(BorderFactory.createEmptyBorder());
        feedScroll.getViewport().setBackground(BG_SURFACE);
        feedScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        feedScroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));

        rightCard.add(rightHead, BorderLayout.NORTH);
        rightCard.add(feedScroll, BorderLayout.CENTER);

        splitGrid.add(leftCard);
        splitGrid.add(rightCard);

        page.add(splitGrid, BorderLayout.CENTER);
        return page;
    }

    private void perbaruiDashboardWidgets() {
        // Semua statistik di bawah hanya menghitung tugas AKTIF (belum selesai),
        // sehingga jumlahnya selalu sama dengan kartu "Belum Selesai".
        List<Task> semua = manager.getSemuaTask().stream()
            .filter(t -> !t.isSelesai())
            .collect(Collectors.toList());
        int total = Math.max(semua.size(), 1);

        long jmlAkademik = semua.stream().filter(t -> "Akademik".equals(t.getJenis())).count();
        long jmlHarian   = semua.stream().filter(t -> "Harian".equals(t.getJenis())).count();
        long jmlProyek   = semua.stream().filter(t -> "Proyek".equals(t.getJenis())).count();

        long jmlMendesak = semua.stream().filter(t -> "Mendesak".equals(t.getPriority())).count();
        long jmlTinggi   = semua.stream().filter(t -> "Tinggi".equals(t.getPriority())).count();
        long jmlSedang   = semua.stream().filter(t -> "Sedang".equals(t.getPriority())).count();

        categoryChartContainer.removeAll();
        categoryChartContainer.add(buatBarStatistik("Tugas Akademik (Tinggi / Mendesak ≤ " + AcademicTask.BATAS_MENDESAK_HARI + " hari)", (int) jmlAkademik, total, AMBER_MAIN));
        categoryChartContainer.add(Box.createVerticalStrut(14));
        categoryChartContainer.add(buatBarStatistik("Tugas Harian (Sedang / Mendesak ≤ " + DailyTask.BATAS_MENDESAK_HARI + " hari)", (int) jmlHarian, total, INDIGO_PRIMARY));
        categoryChartContainer.add(Box.createVerticalStrut(14));
        categoryChartContainer.add(buatBarStatistik("Tugas Proyek (Tinggi / Mendesak ≤ " + ProjectTask.BATAS_MENDESAK_HARI + " hari)", (int) jmlProyek, total, ROSE_MAIN));
        categoryChartContainer.add(Box.createVerticalStrut(20));

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_SUBTLE);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        categoryChartContainer.add(sep);
        categoryChartContainer.add(Box.createVerticalStrut(16));

        JLabel lblRingkasanPrioritas = new JLabel("Ringkasan Prioritas (Tugas Belum Selesai):");
        lblRingkasanPrioritas.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        lblRingkasanPrioritas.setForeground(TEXT_SECONDARY);
        lblRingkasanPrioritas.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryChartContainer.add(lblRingkasanPrioritas);
        categoryChartContainer.add(Box.createVerticalStrut(10));

        JPanel pillSummary = new JPanel(new GridLayout(1, 3, 10, 0));
        pillSummary.setOpaque(false);
        pillSummary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        pillSummary.setAlignmentX(Component.LEFT_ALIGNMENT);
        pillSummary.add(buatMiniBoxPrioritas("Mendesak", (int) jmlMendesak, ROSE_MAIN, ROSE_SOFT));
        pillSummary.add(buatMiniBoxPrioritas("Tinggi", (int) jmlTinggi, AMBER_MAIN, AMBER_SOFT));
        pillSummary.add(buatMiniBoxPrioritas("Sedang", (int) jmlSedang, INDIGO_PRIMARY, INDIGO_SOFT));
        categoryChartContainer.add(pillSummary);

        categoryChartContainer.revalidate();
        categoryChartContainer.repaint();

        // Update Urgent Feed di Card Kanan
        urgentFeedContainer.removeAll();
        List<Task> aktifTerurut = semua.stream()
            .filter(t -> !t.isSelesai())
            .sorted(Comparator.comparingInt(this::skorPrioritas)
                .thenComparing(Task::getDeadline, Comparator.nullsLast(Comparator.naturalOrder())))
            .limit(6)
            .collect(Collectors.toList());

        if (aktifTerurut.isEmpty()) {
            JLabel emptyLbl = new JLabel("Semua tugas sudah selesai! Tidak ada tanggungan aktif.");
            emptyLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
            emptyLbl.setForeground(TEXT_MUTED);
            emptyLbl.setBorder(new EmptyBorder(20, 0, 0, 0));
            urgentFeedContainer.add(emptyLbl);
        } else {
            for (Task t : aktifTerurut) {
                urgentFeedContainer.add(buatItemFeedDashboard(t));
                urgentFeedContainer.add(Box.createVerticalStrut(10));
            }
        }
        urgentFeedContainer.revalidate();
        urgentFeedContainer.repaint();
    }

    private JPanel buatBarStatistik(String label, int count, int total, Color barColor) {
        JPanel wrap = new JPanel(new BorderLayout(0, 6));
        wrap.setOpaque(false);
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblName = new JLabel(label);
        lblName.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        lblName.setForeground(TEXT_PRIMARY);

        int pct = (int) Math.round((count * 100.0) / total);
        JLabel lblVal = new JLabel(count + " tugas (" + pct + "%)");
        lblVal.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lblVal.setForeground(TEXT_SECONDARY);

        top.add(lblName, BorderLayout.WEST);
        top.add(lblVal, BorderLayout.EAST);

        JComponent bar = new JComponent() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(100, 10); }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(241, 245, 249));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                int w = (int) Math.round(getWidth() * (count / (double) total));
                if (w > 0) {
                    g2.setColor(barColor);
                    g2.fill(new RoundRectangle2D.Float(0, 0, Math.max(w, 10), getHeight(), 10, 10));
                }
                g2.dispose();
            }
        };

        wrap.add(top, BorderLayout.NORTH);
        wrap.add(bar, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buatMiniBoxPrioritas(String nama, int jumlah, Color fg, Color bg) {
        RoundedPanel box = new RoundedPanel(12, bg, null);
        box.setLayout(new GridLayout(2, 1, 0, 2));
        box.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel lblNum = new JLabel(String.valueOf(jumlah), SwingConstants.CENTER);
        lblNum.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        lblNum.setForeground(fg);

        JLabel lblTxt = new JLabel(nama, SwingConstants.CENTER);
        lblTxt.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        lblTxt.setForeground(fg);

        box.add(lblNum);
        box.add(lblTxt);
        return box;
    }

    private JPanel buatItemFeedDashboard(Task t) {
        RoundedPanel item = new RoundedPanel(12, new Color(248, 250, 252), BORDER_SUBTLE);
        item.setLayout(new BorderLayout(12, 0));
        item.setBorder(new EmptyBorder(10, 14, 10, 14));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false);

        JLabel lblJudul = new JLabel(t.getJudul());
        lblJudul.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        lblJudul.setForeground(TEXT_PRIMARY);

        String teksDeadline = t.punyaDeadline() ? t.getDeadline().format(FORMAT_TANGGAL) : "Tanpa deadline";
        String meta = t.getJenis() + " (" + t.getDetail() + ")  •  Deadline: " + teksDeadline;
        JLabel lblMeta = new JLabel(meta);
        lblMeta.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        lblMeta.setForeground(t.punyaDeadline() && t.getDeadline().isBefore(LocalDate.now()) ? ROSE_MAIN : TEXT_SECONDARY);

        info.add(lblJudul);
        info.add(lblMeta);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        right.setOpaque(false);

        JLabel badge = buatPillLabel(t.getPriority());
        ModernButton btnDone = new ModernButton("Selesai", EMERALD_SOFT, new Color(209, 250, 229), EMERALD_MAIN);
        btnDone.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        btnDone.setBorder(new EmptyBorder(6, 10, 6, 10));
        btnDone.addActionListener(e -> konfirmasiDanSelesaikanTask(t));

        right.add(badge);
        right.add(btnDone);

        item.add(info, BorderLayout.CENTER);
        item.add(right, BorderLayout.EAST);
        return item;
    }

    private JPanel buatKartuKpi(String judul, JLabel lblAngka, String subtext, Color accent, Color tintBg) {
        RoundedPanel card = new RoundedPanel(16, BG_SURFACE, BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        lblTitle.setForeground(TEXT_SECONDARY);

        JComponent dot = new JComponent() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(24, 24); }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(tintBg);
                g2.fillOval(0, 0, 24, 24);
                g2.setColor(accent);
                g2.fillOval(8, 8, 8, 8);
                g2.dispose();
            }
        };

        header.add(lblTitle, BorderLayout.WEST);
        header.add(dot, BorderLayout.EAST);

        lblAngka.setFont(new Font(FONT_FAMILY, Font.BOLD, 26));
        lblAngka.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel(subtext);
        lblSub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        lblSub.setForeground(TEXT_MUTED);

        card.add(header, BorderLayout.NORTH);
        card.add(lblAngka, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    // =========================================================
    // HALAMAN 2: DAFTAR TUGAS (FORM INPUT + JTABLE)
    // =========================================================
    private JPanel buatHalamanTugas() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(BG_CANVAS);
        page.setBorder(new EmptyBorder(18, 26, 22, 26));

        page.add(buatFormCard(), BorderLayout.NORTH);
        page.add(buatTabelCard(), BorderLayout.CENTER);
        return page;
    }

    private JPanel buatFormCard() {
        RoundedPanel card = new RoundedPanel(16, BG_SURFACE, BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel formHeader = new JPanel(new BorderLayout());
        formHeader.setOpaque(false);

        JLabel lblSection = new JLabel("Tambah Tugas Baru");
        lblSection.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        lblSection.setForeground(TEXT_PRIMARY);

        JLabel lblShortcutHint = new JLabel("Tekan Enter untuk langsung menyimpan");
        lblShortcutHint.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        lblShortcutHint.setForeground(TEXT_MUTED);

        formHeader.add(lblSection, BorderLayout.WEST);
        formHeader.add(lblShortcutHint, BorderLayout.EAST);
        card.add(formHeader, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtJudul = new ModernTextField("Contoh: Presentasi Akhir PBO...");
        cmbJenis = buatModernComboBox(new String[]{"Akademik", "Harian", "Proyek"});
        cmbJenis.addActionListener(e -> updateLabelDetail());

        txtDeadline = new ModernTextField("DD-MM-YYYY (kosongkan jika tanpa deadline)");

        lblDetail = buatLabelForm("Mata Kuliah");
        txtDetail = new ModernTextField("Masukkan nama mata kuliah...");

        ActionListener enterAction = e -> tambahTask();
        txtJudul.addActionListener(enterAction);
        txtDeadline.addActionListener(enterAction);
        txtDetail.addActionListener(enterAction);

        // Baris Label Atas
        gbc.insets = new Insets(0, 0, 5, 16);
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.55;
        grid.add(buatLabelForm("Judul Tugas"), gbc);

        gbc.insets = new Insets(0, 0, 5, 0);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.45;
        grid.add(buatLabelForm("Kategori Tugas"), gbc);

        // Baris Input Atas
        gbc.insets = new Insets(0, 0, 12, 16);
        gbc.gridx = 0; gbc.gridy = 1;
        grid.add(txtJudul, gbc);

        gbc.insets = new Insets(0, 0, 12, 0);
        gbc.gridx = 1; gbc.gridy = 1;
        grid.add(cmbJenis, gbc);

        // Baris Label Bawah
        gbc.insets = new Insets(0, 0, 5, 16);
        gbc.gridx = 0; gbc.gridy = 2;
        grid.add(buatLabelForm("Batas Waktu (opsional)"), gbc);

        gbc.insets = new Insets(0, 0, 5, 0);
        gbc.gridx = 1; gbc.gridy = 2;
        grid.add(lblDetail, gbc);

        // Baris Input Bawah
        gbc.insets = new Insets(0, 0, 8, 16);
        gbc.gridx = 0; gbc.gridy = 3;
        grid.add(txtDeadline, gbc);

        gbc.insets = new Insets(0, 0, 8, 0);
        gbc.gridx = 1; gbc.gridy = 3;
        grid.add(txtDetail, gbc);

        // Quick-Pick Deadline Chips + Action Buttons
        JPanel bottomBar = new JPanel(new BorderLayout(12, 0));
        bottomBar.setOpaque(false);

        JPanel quickPickBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quickPickBox.setOpaque(false);
        JLabel lblQuick = new JLabel("Set cepat:");
        lblQuick.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lblQuick.setForeground(TEXT_SECONDARY);
        quickPickBox.add(lblQuick);
        quickPickBox.add(buatChipTanggal("Hari Ini", 0));
        quickPickBox.add(buatChipTanggal("Besok", 1));
        quickPickBox.add(buatChipTanggal("+3 Hari", 3));
        quickPickBox.add(buatChipTanggal("+7 Hari", 7));

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBox.setOpaque(false);

        ModernButton btnReset = new ModernButton("Reset", new Color(241, 245, 249), new Color(226, 232, 240), TEXT_PRIMARY);
        btnReset.addActionListener(e -> resetForm());

        ModernButton btnTambah = new ModernButton("+ Tambah Tugas", INDIGO_PRIMARY, INDIGO_HOVER, Color.WHITE);
        btnTambah.addActionListener(e -> tambahTask());

        actionBox.add(btnReset);
        actionBox.add(btnTambah);

        bottomBar.add(quickPickBox, BorderLayout.WEST);
        bottomBar.add(actionBox, BorderLayout.EAST);

        card.add(grid, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatTabelCard() {
        RoundedPanel card = new RoundedPanel(16, BG_SURFACE, BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        leftTitle.setOpaque(false);
        JLabel lblDaftar = new JLabel("Daftar Tugas");
        lblDaftar.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        lblDaftar.setForeground(TEXT_PRIMARY);
        leftTitle.add(lblDaftar);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        JLabel lblSort = new JLabel("Urutkan:");
        lblSort.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lblSort.setForeground(TEXT_SECONDARY);

        cmbSort = buatModernComboBox(new String[]{
            "Default (Urutan Input)", "Deadline Terdekat", "Prioritas Tertinggi"
        });
        cmbSort.setPreferredSize(new Dimension(175, 34));
        cmbSort.addActionListener(e -> refreshTabel());

        JLabel lblFilter = new JLabel("Kategori:");
        lblFilter.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lblFilter.setForeground(TEXT_SECONDARY);

        cmbFilter = buatModernComboBox(new String[]{"Semua", "Akademik", "Harian", "Proyek"});
        cmbFilter.setPreferredSize(new Dimension(130, 34));
        cmbFilter.addActionListener(e -> filterJenis());

        controls.add(lblSort);
        controls.add(cmbSort);
        controls.add(lblFilter);
        controls.add(cmbFilter);

        toolbar.add(leftTitle, BorderLayout.WEST);
        toolbar.add(controls, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        table = new JTable(model);
        table.setRowHeight(42);
        table.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(BG_SURFACE);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, BORDER_SUBTLE));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        aturKolomDanRenderer();
        pasangInteraksiTabel();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(BG_SURFACE);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));

        card.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel lblHint = new JLabel("Klik 2x baris untuk ubah status selesai  •  Tekan tombol Delete untuk menghapus");
        lblHint.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lblHint.setForeground(TEXT_MUTED);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnGroup.setOpaque(false);

        ModernButton btnSelesai = new ModernButton("Tandai Selesai", EMERALD_MAIN, EMERALD_HOVER, Color.WHITE);
        btnSelesai.addActionListener(e -> tandaiSelesai());

        ModernButton btnHapus = new ModernButton("Hapus Tugas", ROSE_MAIN, ROSE_HOVER, Color.WHITE);
        btnHapus.addActionListener(e -> hapusTask());

        btnGroup.add(btnSelesai);
        btnGroup.add(btnHapus);

        footer.add(lblHint, BorderLayout.WEST);
        footer.add(btnGroup, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    // =========================================================
    // HALAMAN 3: KALENDER TUGAS INTERAKTIF
    // =========================================================
    private JPanel buatHalamanKalender() {
        JPanel page = new JPanel(new BorderLayout(18, 0));
        page.setBackground(BG_CANVAS);
        page.setBorder(new EmptyBorder(18, 26, 22, 26));

        RoundedPanel calendarCard = new RoundedPanel(16, BG_SURFACE, BORDER_SUBTLE);
        calendarCard.setLayout(new BorderLayout(0, 12));
        calendarCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel calToolbar = new JPanel(new BorderLayout());
        calToolbar.setOpaque(false);

        lblCalendarMonth = new JLabel("Desember 2026");
        lblCalendarMonth.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        lblCalendarMonth.setForeground(TEXT_PRIMARY);

        JPanel navControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navControls.setOpaque(false);

        ModernButton btnPrev = new ModernButton("< Bulan Lalu", new Color(241, 245, 249), new Color(226, 232, 240), TEXT_PRIMARY);
        btnPrev.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnPrev.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            renderKalender();
        });

        ModernButton btnToday = new ModernButton("Hari Ini", INDIGO_SOFT, new Color(224, 231, 255), INDIGO_PRIMARY);
        btnToday.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnToday.addActionListener(e -> {
            currentMonth = YearMonth.now();
            selectedCalendarDate = LocalDate.now();
            renderKalender();
            updateAgendaPanel();
        });

        ModernButton btnNext = new ModernButton("Bulan Depan >", new Color(241, 245, 249), new Color(226, 232, 240), TEXT_PRIMARY);
        btnNext.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnNext.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            renderKalender();
        });

        navControls.add(btnPrev);
        navControls.add(btnToday);
        navControls.add(btnNext);

        calToolbar.add(lblCalendarMonth, BorderLayout.WEST);
        calToolbar.add(navControls, BorderLayout.EAST);

        JPanel calendarBody = new JPanel(new BorderLayout(0, 6));
        calendarBody.setOpaque(false);

        JPanel dayHeaders = new JPanel(new GridLayout(1, 7, 6, 0));
        dayHeaders.setOpaque(false);
        String[] namaHari = {"MIN", "SEN", "SEL", "RAB", "KAM", "JUM", "SAB"};
        for (int i = 0; i < namaHari.length; i++) {
            JLabel lblH = new JLabel(namaHari[i], SwingConstants.CENTER);
            lblH.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
            lblH.setForeground(i == 0 ? ROSE_MAIN : TEXT_SECONDARY);
            lblH.setBorder(new EmptyBorder(4, 0, 4, 0));
            dayHeaders.add(lblH);
        }

        calendarGridPanel = new JPanel(new GridLayout(6, 7, 6, 6));
        calendarGridPanel.setOpaque(false);

        calendarBody.add(dayHeaders, BorderLayout.NORTH);
        calendarBody.add(calendarGridPanel, BorderLayout.CENTER);

        calendarCard.add(calToolbar, BorderLayout.NORTH);
        calendarCard.add(calendarBody, BorderLayout.CENTER);

        // Panel Agenda Kanan
        RoundedPanel agendaCard = new RoundedPanel(16, BG_SURFACE, BORDER_SUBTLE);
        agendaCard.setLayout(new BorderLayout(0, 12));
        agendaCard.setPreferredSize(new Dimension(310, 0));
        agendaCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel agendaHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        agendaHeader.setOpaque(false);

        lblAgendaDateTitle = new JLabel("Agenda Tanggal");
        lblAgendaDateTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        lblAgendaDateTitle.setForeground(TEXT_PRIMARY);

        lblAgendaSubTitle = new JLabel("0 tugas jatuh tempo");
        lblAgendaSubTitle.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        lblAgendaSubTitle.setForeground(TEXT_MUTED);

        agendaHeader.add(lblAgendaDateTitle);
        agendaHeader.add(lblAgendaSubTitle);

        agendaListContainer = new JPanel();
        agendaListContainer.setLayout(new BoxLayout(agendaListContainer, BoxLayout.Y_AXIS));
        agendaListContainer.setOpaque(false);

        JScrollPane agendaScroll = new JScrollPane(agendaListContainer);
        agendaScroll.setBorder(BorderFactory.createEmptyBorder());
        agendaScroll.getViewport().setBackground(BG_SURFACE);
        agendaScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        agendaScroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));

        ModernButton btnAddOnDate = new ModernButton("+ Tambah Tugas di Tanggal Ini", INDIGO_PRIMARY, INDIGO_HOVER, Color.WHITE);
        btnAddOnDate.addActionListener(e -> {
            pindahHalaman("TASKS");
            txtDeadline.setText(selectedCalendarDate.format(FORMAT_TANGGAL));
            txtJudul.requestFocus();
        });

        agendaCard.add(agendaHeader, BorderLayout.NORTH);
        agendaCard.add(agendaScroll, BorderLayout.CENTER);
        agendaCard.add(btnAddOnDate, BorderLayout.SOUTH);

        page.add(calendarCard, BorderLayout.CENTER);
        page.add(agendaCard, BorderLayout.EAST);
        return page;
    }

    private void renderKalender() {
        if (calendarGridPanel == null) return;

        DateTimeFormatter monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_ID);
        String title = currentMonth.format(monthFmt);
        lblCalendarMonth.setText(title.substring(0, 1).toUpperCase() + title.substring(1));

        calendarGridPanel.removeAll();

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int startOffset = firstOfMonth.getDayOfWeek().getValue() % 7;
        LocalDate gridStart = firstOfMonth.minusDays(startOffset);
        LocalDate today = LocalDate.now();
        List<Task> semua = manager.getSemuaTask();

        for (int i = 0; i < 42; i++) {
            LocalDate cellDate = gridStart.plusDays(i);
            boolean isCurrentMonth = cellDate.getMonth().equals(currentMonth.getMonth());
            boolean isToday = cellDate.equals(today);
            boolean isSelected = cellDate.equals(selectedCalendarDate);

            List<Task> tasksOnDate = semua.stream()
                .filter(t -> cellDate.equals(t.getDeadline()))
                .collect(Collectors.toList());

            JPanel cell = buatSelKalender(cellDate, isCurrentMonth, isToday, isSelected, tasksOnDate);
            calendarGridPanel.add(cell);
        }

        calendarGridPanel.revalidate();
        calendarGridPanel.repaint();
    }

    private JPanel buatSelKalender(LocalDate date, boolean inMonth, boolean isToday, boolean isSelected, List<Task> tasks) {
        Color bg = inMonth ? Color.WHITE : new Color(248, 250, 252);
        Color border = isSelected ? INDIGO_PRIMARY : BORDER_SUBTLE;

        RoundedPanel cell = new RoundedPanel(10, bg, border) {
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected) {
                    g2.setColor(INDIGO_PRIMARY);
                    g2.setStroke(new BasicStroke(2.0f));
                } else {
                    g2.setColor(BORDER_SUBTLE);
                    g2.setStroke(new BasicStroke(1.0f));
                }
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.dispose();
            }
        };

        cell.setLayout(new BorderLayout(0, 3));
        cell.setBorder(new EmptyBorder(5, 6, 5, 6));
        cell.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel topNum = new JPanel(new BorderLayout());
        topNum.setOpaque(false);

        JLabel lblDay = new JLabel(String.valueOf(date.getDayOfMonth()), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                if (isToday) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(INDIGO_PRIMARY);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        lblDay.setPreferredSize(new Dimension(22, 22));
        lblDay.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        if (isToday) {
            lblDay.setForeground(Color.WHITE);
        } else if (!inMonth) {
            lblDay.setForeground(TEXT_MUTED);
        } else {
            lblDay.setForeground(TEXT_PRIMARY);
        }

        topNum.add(lblDay, BorderLayout.WEST);
        cell.add(topNum, BorderLayout.NORTH);

        JPanel pillsWrap = new JPanel();
        pillsWrap.setLayout(new BoxLayout(pillsWrap, BoxLayout.Y_AXIS));
        pillsWrap.setOpaque(false);

        int maxTampil = 2;
        for (int i = 0; i < Math.min(tasks.size(), maxTampil); i++) {
            Task t = tasks.get(i);
            pillsWrap.add(buatMiniCalendarPill(t));
            pillsWrap.add(Box.createVerticalStrut(2));
        }

        if (tasks.size() > maxTampil) {
            JLabel lblMore = new JLabel("+" + (tasks.size() - maxTampil) + " lainnya");
            lblMore.setFont(new Font(FONT_FAMILY, Font.BOLD, 9));
            lblMore.setForeground(TEXT_SECONDARY);
            pillsWrap.add(lblMore);
        }

        cell.add(pillsWrap, BorderLayout.CENTER);

        cell.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedCalendarDate = date;
                if (!date.getMonth().equals(currentMonth.getMonth())) {
                    currentMonth = YearMonth.from(date);
                }
                renderKalender();
                updateAgendaPanel();
            }
        });

        return cell;
    }

    private JLabel buatMiniCalendarPill(Task t) {
        Color bg;
        Color fg;
        if (t.isSelesai()) {
            bg = new Color(241, 245, 249);
            fg = TEXT_MUTED;
        } else {
            switch (t.getPriority()) {
                case "Mendesak" -> { bg = ROSE_SOFT; fg = ROSE_MAIN; }
                case "Tinggi"   -> { bg = AMBER_SOFT; fg = AMBER_MAIN; }
                default         -> { bg = INDIGO_SOFT; fg = INDIGO_PRIMARY; }
            }
        }

        String text = t.isSelesai() ? "<html><s>" + escapeHtml(t.getJudul()) + "</s></html>" : t.getJudul();
        JLabel pill = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 6, 6));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        pill.setForeground(fg);
        pill.setBorder(new EmptyBorder(2, 5, 2, 5));
        pill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        pill.setAlignmentX(Component.LEFT_ALIGNMENT);
        return pill;
    }

    private void updateAgendaPanel() {
        if (agendaListContainer == null) return;

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM yyyy", LOCALE_ID);
        lblAgendaDateTitle.setText(selectedCalendarDate.format(fmt));

        List<Task> tasksHariIni = manager.getSemuaTask().stream()
            .filter(t -> selectedCalendarDate.equals(t.getDeadline()))
            .sorted(Comparator.comparing(Task::isSelesai))
            .collect(Collectors.toList());

        lblAgendaSubTitle.setText(tasksHariIni.size() + " tugas terjadwal pada tanggal ini");
        agendaListContainer.removeAll();

        if (tasksHariIni.isEmpty()) {
            JLabel empty = new JLabel("<html><body style='width:220px; color:#94A3B8;'>"
                + "Tidak ada deadline tugas pada tanggal ini. Klik tombol di bawah untuk menambahkan jadwal baru."
                + "</body></html>");
            empty.setBorder(new EmptyBorder(16, 4, 0, 4));
            agendaListContainer.add(empty);
        } else {
            for (Task t : tasksHariIni) {
                agendaListContainer.add(buatKartuAgendaItem(t));
                agendaListContainer.add(Box.createVerticalStrut(10));
            }
        }

        agendaListContainer.revalidate();
        agendaListContainer.repaint();
    }

    private JPanel buatKartuAgendaItem(Task t) {
        RoundedPanel card = new RoundedPanel(12, new Color(248, 250, 252), BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(12, 12, 12, 12));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        String judulHtml = t.isSelesai()
            ? "<html><s>" + escapeHtml(t.getJudul()) + "</s></html>"
            : t.getJudul();

        JLabel lblJ = new JLabel(judulHtml);
        lblJ.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        lblJ.setForeground(t.isSelesai() ? TEXT_MUTED : TEXT_PRIMARY);

        JLabel lblD = new JLabel(t.getJenis() + "  •  " + t.getDetail());
        lblD.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        lblD.setForeground(TEXT_SECONDARY);

        JPanel topInfo = new JPanel(new GridLayout(2, 1, 0, 2));
        topInfo.setOpaque(false);
        topInfo.add(lblJ);
        topInfo.add(lblD);

        JPanel botBar = new JPanel(new BorderLayout());
        botBar.setOpaque(false);
        botBar.add(buatPillLabel(t.getPriority()), BorderLayout.WEST);

        if (!t.isSelesai()) {
            ModernButton btnDone = new ModernButton("Selesai", EMERALD_SOFT, new Color(209, 250, 229), EMERALD_MAIN);
            btnDone.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
            btnDone.setBorder(new EmptyBorder(4, 10, 4, 10));
            btnDone.addActionListener(e -> konfirmasiDanSelesaikanTask(t));
            botBar.add(btnDone, BorderLayout.EAST);
        } else {
            JLabel lblDone = new JLabel("Selesai");
            lblDone.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
            lblDone.setForeground(EMERALD_MAIN);
            botBar.add(lblDone, BorderLayout.EAST);
        }

        card.add(topInfo, BorderLayout.CENTER);
        card.add(botBar, BorderLayout.SOUTH);
        return card;
    }

    private JLabel buatPillLabel(String prioritas) {
        Color bg;
        Color fg;
        switch (prioritas) {
            case "Mendesak" -> { bg = ROSE_SOFT; fg = ROSE_MAIN; }
            case "Tinggi"   -> { bg = AMBER_SOFT; fg = AMBER_MAIN; }
            default         -> { bg = INDIGO_SOFT; fg = INDIGO_PRIMARY; }
        }
        JLabel lbl = new JLabel("• " + prioritas) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        lbl.setForeground(fg);
        lbl.setBorder(new EmptyBorder(4, 10, 4, 10));
        return lbl;
    }

    // =========================================================
    // TABEL INTERACTION & RENDERERS
    // =========================================================
    private void pasangInteraksiTabel() {
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r != hoveredRow) {
                    hoveredRow = r;
                    table.repaint();
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredRow = -1;
                table.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    tandaiSelesai();
                }
            }
        });

        InputMap im = table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap am = table.getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusBaris");
        am.put("hapusBaris", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (table.getSelectedRow() != -1) {
                    hapusTask();
                }
            }
        });
    }

    private void aturKolomDanRenderer() {
        table.getColumnModel().getColumn(0).setMaxWidth(45);      // No
        table.getColumnModel().getColumn(1).setPreferredWidth(200); // Judul
        table.getColumnModel().getColumn(2).setPreferredWidth(85);  // Jenis
        table.getColumnModel().getColumn(3).setPreferredWidth(155); // Detail
        table.getColumnModel().getColumn(4).setPreferredWidth(195); // Deadline
        table.getColumnModel().getColumn(5).setPreferredWidth(110); // Prioritas
        table.getColumnModel().getColumn(6).setPreferredWidth(115); // Status

        DefaultTableCellRenderer textRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                Task task = model.getTaskAt(row);
                String text = val != null ? val.toString() : "";

                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                lbl.setHorizontalAlignment(col == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                lbl.setFont(new Font(FONT_FAMILY, col == 1 ? Font.BOLD : Font.PLAIN, 13));

                if (isSel) {
                    lbl.setBackground(ROW_SELECTED);
                    lbl.setForeground(TEXT_PRIMARY);
                } else if (row == hoveredRow) {
                    lbl.setBackground(ROW_HOVER);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(BG_SURFACE);
                    lbl.setForeground(col == 0 ? TEXT_MUTED : TEXT_PRIMARY);
                }

                if (task != null && task.isSelesai()) {
                    if (col == 1 || col == 3) {
                        lbl.setText("<html><s>" + escapeHtml(text) + "</s></html>");
                    }
                    lbl.setForeground(TEXT_MUTED);
                    if (!isSel && row != hoveredRow) {
                        lbl.setBackground(new Color(250, 251, 253));
                    }
                } else if (task != null && col == 4 && task.punyaDeadline()) {
                    if (task.getDeadline().isBefore(LocalDate.now())) {
                        lbl.setForeground(ROSE_MAIN);
                        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
                    } else if (task.getDeadline().isEqual(LocalDate.now())) {
                        lbl.setForeground(AMBER_MAIN);
                        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
                    } else {
                        lbl.setForeground(TEXT_SECONDARY);
                    }
                }
                return lbl;
            }
        };

        for (int i = 0; i <= 4; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(textRenderer);
        }

        table.getColumnModel().getColumn(5).setCellRenderer(new PillBadgeRenderer(true));
        table.getColumnModel().getColumn(6).setCellRenderer(new PillBadgeRenderer(false));
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void updateLabelDetail() {
        String jenis = cmbJenis.getSelectedItem().toString();
        switch (jenis) {
            case "Akademik" -> {
                lblDetail.setText("Mata Kuliah");
                txtDetail.setPlaceholder("Masukkan nama mata kuliah...");
            }
            case "Harian" -> {
                lblDetail.setText("Catatan");
                txtDetail.setPlaceholder("Tambahkan catatan singkat...");
            }
            case "Proyek" -> {
                lblDetail.setText("Nama Proyek");
                txtDetail.setPlaceholder("Masukkan nama proyek tim...");
            }
        }
    }

    // =========================================================
    // VERIFIKASI DUA LANGKAH PENYELESAIAN TUGAS
    // =========================================================
    private void konfirmasiDanSelesaikanTask(Task task) {
        if (task == null) return;

        if (task.isSelesai()) {
            JOptionPane.showMessageDialog(
                this,
                "Tugas \"" + task.getJudul() + "\" sudah berstatus Selesai.",
                "Informasi Tugas",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Object[] opsi = {"Ya, Tandai Selesai", "Batal"};
        int pilihan = JOptionPane.showOptionDialog(
            this,
            "Apakah Anda yakin tugas ini sudah benar-benar selesai?\n\n"
                + "• Judul Tugas   : " + task.getJudul() + "\n"
                + "• Kategori        : " + task.getJenis() + " (" + task.getDetail() + ")\n"
                + "• Batas Waktu  : " + (task.punyaDeadline() ? task.getDeadline().format(FORMAT_TANGGAL) : "Tanpa deadline"),
            "Konfirmasi Penyelesaian Tugas",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            opsi,
            opsi[1] // Default tombol aktif adalah "Batal" untuk mencegah kepencet tidak sengaja
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            int realIndex = manager.getSemuaTask().indexOf(task);
            if (realIndex != -1) {
                manager.tandaiSelesai(realIndex);
                sinkronkanSemuaTampilan();
            }
        }
    }

    // =========================================================
    // METHOD UTAMA SESUAI CLASS DIAGRAM
    // =========================================================

    public void tambahTask() {
        String judul = txtJudul.getText().trim();
        String deadlineStr = txtDeadline.getText().trim();
        String jenis = cmbJenis.getSelectedItem().toString();
        String detail = txtDetail.getText().trim();

        if (judul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul tugas tidak boleh kosong!", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtJudul.requestFocus();
            return;
        }

        // Deadline opsional: kosong berarti tugas tanpa deadline
        LocalDate deadline = null;
        if (!deadlineStr.isEmpty()) {
            try {
                deadline = LocalDate.parse(deadlineStr, FORMAT_TANGGAL);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                    "Format deadline tidak valid! Gunakan format DD-MM-YYYY (contoh: 05-12-2026), atau kosongkan jika tanpa deadline.",
                    "Format Tanggal Salah", JOptionPane.ERROR_MESSAGE);
                txtDeadline.requestFocus();
                return;
            }
        }

        if (detail.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                lblDetail.getText() + " wajib diisi!",
                "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtDetail.requestFocus();
            return;
        }

        manager.tambahTask(judul, deadline, jenis, detail);
        if (deadline != null) {
            selectedCalendarDate = deadline;
            currentMonth = YearMonth.from(deadline);
        }

        sinkronkanSemuaTampilan();
        resetForm();
        JOptionPane.showMessageDialog(this, "Tugas berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
    }

    public void hapusTask() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tugas pada tabel yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task terpilih = model.getTaskAt(selectedRow);
        int realIndex = manager.getSemuaTask().indexOf(terpilih);

        int konfirmasi = JOptionPane.showConfirmDialog(this,
            "Hapus tugas \"" + terpilih.getJudul() + "\"?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION && realIndex != -1) {
            manager.hapusTask(realIndex);
            sinkronkanSemuaTampilan();
        }
    }

    public void tandaiSelesai() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tugas pada tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task terpilih = model.getTaskAt(selectedRow);
        konfirmasiDanSelesaikanTask(terpilih);
    }

    public void filterJenis() {
        refreshTabel();
    }

    private void sinkronkanSemuaTampilan() {
        refreshTabel();
        perbaruiStatistik();
        perbaruiDashboardWidgets();
        renderKalender();
        updateAgendaPanel();
    }

    private void refreshTabel() {
        String pilihanJenis = cmbFilter.getSelectedItem().toString();
        List<Task> hasil = "Semua".equals(pilihanJenis)
            ? new ArrayList<>(manager.getSemuaTask())
            : new ArrayList<>(manager.filterByJenis(pilihanJenis));

        String pilihanSort = cmbSort.getSelectedItem().toString();
        Comparator<Task> urutDeadline = Comparator.comparing(Task::getDeadline,
            Comparator.nullsLast(Comparator.naturalOrder()));

        if ("Deadline Terdekat".equals(pilihanSort)) {
            hasil.sort(urutDeadline);
        } else if ("Prioritas Tertinggi".equals(pilihanSort)) {
            hasil.sort(Comparator
                .comparingInt(this::skorPrioritas)
                .thenComparing(urutDeadline));
        }

        // Tugas yang sudah selesai ditaruh di bagian akhir (sort stabil, urutan lain tetap)
        hasil.sort(Comparator.comparing(Task::isSelesai));

        model.setTasks(hasil);
    }

    private int skorPrioritas(Task t) {
        return switch (t.getPriority()) {
            case "Mendesak" -> 1;
            case "Tinggi" -> 2;
            case "Sedang" -> 3;
            default -> 4;
        };
    }

    private void resetForm() {
        txtJudul.setText("");
        txtDeadline.setText("");
        cmbJenis.setSelectedIndex(0);
        txtDetail.setText("");
        txtJudul.requestFocus();
    }

    private void perbaruiStatistik() {
        List<Task> semua = manager.getSemuaTask();
        int total = semua.size();
        long mendesak = semua.stream().filter(t -> "Mendesak".equals(t.getPriority()) && !t.isSelesai()).count();
        long aktif = semua.stream().filter(t -> !t.isSelesai()).count();
        long selesai = semua.stream().filter(Task::isSelesai).count();

        lblKpiSelesai.setText(String.valueOf(selesai));
        lblKpiMendesak.setText(String.valueOf(mendesak));
        lblKpiAktif.setText(String.valueOf(aktif));

        int persen = (total == 0) ? 0 : (int) Math.round((selesai * 100.0) / total);
        lblKpiPersen.setText(persen + "%");
        progressBar.setValue(persen);
        lblKpiProgresInfo.setText(selesai + " dari " + total + " tugas selesai");

        btnNavTasks.setBadgeCount((int) aktif);
        btnNavCalendar.setBadgeCount((int) mendesak);
    }

    // =========================================================
    // CUSTOM JAVA2D COMPONENTS & STYLING HELPERS
    // =========================================================

    private enum NavIconType { DASHBOARD, TASKS, CALENDAR }

    private static class NavButton extends JButton {
        private final NavIconType iconType;
        private boolean active;
        private boolean hovered = false;
        private int badgeCount = 0;

        public NavButton(String label, NavIconType iconType, boolean active) {
            super(label);
            this.iconType = iconType;
            this.active = active;
            setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
            setForeground(active ? Color.WHITE : SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 38, 11, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : SIDEBAR_TEXT);
            repaint();
        }

        public void setBadgeCount(int count) {
            this.badgeCount = count;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(SIDEBAR_ACTIVE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            } else if (hovered) {
                g2.setColor(SIDEBAR_HOVER);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            }

            g2.setColor(active ? Color.WHITE : SIDEBAR_TEXT);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int ix = 14;
            int iy = (getHeight() - 14) / 2;

            switch (iconType) {
                case DASHBOARD -> {
                    g2.drawRoundRect(ix, iy, 5, 5, 2, 2);
                    g2.drawRoundRect(ix + 8, iy, 5, 5, 2, 2);
                    g2.drawRoundRect(ix, iy + 8, 5, 5, 2, 2);
                    g2.drawRoundRect(ix + 8, iy + 8, 5, 5, 2, 2);
                }
                case TASKS -> {
                    g2.drawLine(ix, iy + 2, ix + 13, iy + 2);
                    g2.drawLine(ix, iy + 7, ix + 13, iy + 7);
                    g2.drawLine(ix, iy + 12, ix + 9, iy + 12);
                }
                case CALENDAR -> {
                    g2.drawRoundRect(ix, iy + 2, 13, 11, 3, 3);
                    g2.drawLine(ix + 3, iy, ix + 3, iy + 3);
                    g2.drawLine(ix + 10, iy, ix + 10, iy + 3);
                    g2.drawLine(ix, iy + 6, ix + 13, iy + 6);
                }
            }

            if (badgeCount > 0) {
                String bTxt = String.valueOf(badgeCount);
                g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                int bw = Math.max(20, fm.stringWidth(bTxt) + 10);
                int bh = 18;
                int bx = getWidth() - bw - 10;
                int by = (getHeight() - bh) / 2;

                g2.setColor(active ? new Color(255, 255, 255, 45) : new Color(51, 65, 85));
                g2.fill(new RoundRectangle2D.Float(bx, by, bw, bh, bh, bh));
                g2.setColor(Color.WHITE);
                g2.drawString(bTxt, bx + (bw - fm.stringWidth(bTxt)) / 2,
                    by + (bh + fm.getAscent() - fm.getDescent()) / 2);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JLabel buatLabelForm(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    private ModernButton buatChipTanggal(String label, int tambahHari) {
        ModernButton chip = new ModernButton(label, new Color(248, 250, 252), INDIGO_SOFT, TEXT_SECONDARY);
        chip.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        chip.setBorder(new EmptyBorder(5, 11, 5, 11));
        chip.setBorderColor(BORDER_SUBTLE);
        chip.addActionListener(e -> txtDeadline.setText(LocalDate.now().plusDays(tambahHari).format(FORMAT_TANGGAL)));
        return chip;
    }

    private JComboBox<String> buatModernComboBox(String[] items) {
        JComboBox<String> cmb = new JComboBox<>(items);
        cmb.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        cmb.setForeground(TEXT_PRIMARY);
        cmb.setBackground(Color.WHITE);
        cmb.setFocusable(false);
        cmb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cmb.setPreferredSize(new Dimension(180, 38));
        cmb.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            new EmptyBorder(2, 8, 2, 4)
        ));

        cmb.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(Color.WHITE);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.setColor(TEXT_SECONDARY);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                btn.setBorder(BorderFactory.createEmptyBorder());
                btn.setContentAreaFilled(false);
                btn.setFocusPainted(false);
                return btn;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(Color.WHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });

        cmb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                if (index == -1) {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_PRIMARY);
                } else if (isSelected) {
                    lbl.setBackground(INDIGO_SOFT);
                    lbl.setForeground(INDIGO_PRIMARY);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        });

        return cmb;
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ModernTextField extends JTextField {
        private String placeholder;

        public ModernTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
            setForeground(TEXT_PRIMARY);
            setCaretColor(INDIGO_PRIMARY);
            setBorder(new EmptyBorder(9, 12, 9, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) { repaint(); }
                @Override
                public void focusLost(FocusEvent e) { repaint(); }
            });
        }

        public void setPlaceholder(String placeholder) {
            this.placeholder = placeholder;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
                Graphics2D gHint = (Graphics2D) g.create();
                gHint.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gHint.setColor(TEXT_MUTED);
                gHint.setFont(getFont());
                Insets ins = getInsets();
                FontMetrics fm = gHint.getFontMetrics();
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                gHint.drawString(placeholder, ins.left, y);
                gHint.dispose();
            }
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isFocusOwner()) {
                g2.setColor(BORDER_FOCUS);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 10, 10));
            } else {
                g2.setColor(new Color(203, 213, 225));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            }
            g2.dispose();
        }
    }

    private static class ModernButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private Color borderColor = null;
        private boolean isHovered = false;

        public ModernButton(String text, Color normalBg, Color hoverBg, Color fg) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            setForeground(fg);
            setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 18, 9, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { isHovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { isHovered = false; repaint(); }
            });
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isHovered ? hoverBg : normalBg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedProgressBar extends JProgressBar {
        public RoundedProgressBar() {
            super(0, 100);
            setOpaque(false);
            setBorderPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(226, 232, 240));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));

            int fillW = (int) Math.round(w * (getValue() / 100.0));
            if (fillW > 0) {
                g2.setColor(EMERALD_MAIN);
                g2.fill(new RoundRectangle2D.Float(0, 0, Math.max(fillW, h), h, h, h));
            }
            g2.dispose();
        }
    }

    private class PillBadgeRenderer extends DefaultTableCellRenderer {
        private final boolean isPriorityCol;
        private Color pillBg = INDIGO_SOFT;
        private Color pillFg = INDIGO_PRIMARY;
        private String badgeText = "";

        public PillBadgeRenderer(boolean isPriorityCol) {
            this.isPriorityCol = isPriorityCol;
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel,
                                                       boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(tbl, "", isSel, hasFocus, row, col);
            Task task = model.getTaskAt(row);
            String raw = val != null ? val.toString() : "";

            if (isSel) {
                setBackground(ROW_SELECTED);
            } else if (row == hoveredRow) {
                setBackground(ROW_HOVER);
            } else if (task != null && task.isSelesai()) {
                setBackground(new Color(250, 251, 253));
            } else {
                setBackground(BG_SURFACE);
            }

            if (isPriorityCol) {
                if (task != null && task.isSelesai()) {
                    pillBg = new Color(241, 245, 249);
                    pillFg = TEXT_MUTED;
                    badgeText = "• " + raw;
                } else {
                    switch (raw) {
                        case "Mendesak" -> { pillBg = ROSE_SOFT; pillFg = ROSE_MAIN; badgeText = "• Mendesak"; }
                        case "Tinggi"   -> { pillBg = AMBER_SOFT; pillFg = AMBER_MAIN; badgeText = "• Tinggi"; }
                        default         -> { pillBg = INDIGO_SOFT; pillFg = INDIGO_PRIMARY; badgeText = "• Sedang"; }
                    }
                }
            } else {
                if ("Selesai".equals(raw)) {
                    pillBg = EMERALD_SOFT;
                    pillFg = EMERALD_MAIN;
                    badgeText = "Selesai";
                } else {
                    pillBg = new Color(241, 245, 249);
                    pillFg = TEXT_SECONDARY;
                    badgeText = "Aktif";
                }
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int pillW = fm.stringWidth(badgeText) + 22;
            int pillH = 24;
            int x = (getWidth() - pillW) / 2;
            int y = (getHeight() - pillH) / 2;

            g2.setColor(pillBg);
            g2.fill(new RoundRectangle2D.Float(x, y, pillW, pillH, pillH, pillH));

            g2.setColor(pillFg);
            int textX = x + (pillW - fm.stringWidth(badgeText)) / 2;
            int textY = y + (pillH + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(badgeText, textX, textY);
            g2.dispose();
        }
    }

    private static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(203, 213, 225);
            this.trackColor = BG_SURFACE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) { return zeroButton(); }

        @Override
        protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fill(new RoundRectangle2D.Float(r.x + 1, r.y + 2, r.width - 2, r.height - 4, 8, 8));
            g2.dispose();
        }
    }
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}