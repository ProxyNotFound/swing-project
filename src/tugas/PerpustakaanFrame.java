package tugas;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class PerpustakaanFrame extends JFrame {
    private static final Color PRIMARY = new Color(14, 165, 233);
    private static final Color PRIMARY_DARK = new Color(15, 76, 129);
    private static final Color ACCENT = new Color(20, 184, 166);
    private static final Color CANVAS = new Color(241, 245, 249);
    private static final Color SURFACE = Color.WHITE;
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(203, 213, 225);
    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_MEDIUM = new Font("Segoe UI", Font.BOLD, 13);

    private final KoleksiDAO dao = new KoleksiDAO();
    private final ArrayList<Koleksi> daftarKoleksi = new ArrayList<>();
    private final ArrayList<Koleksi> daftarTampilBuku = new ArrayList<>();
    private final ArrayList<Koleksi> daftarTampilMajalah = new ArrayList<>();

    private final JTextField txtKode = buatField();
    private final JTextField txtJudul = buatField();
    private final JTextField txtPenulis = buatField();
    private final JTextField txtInfo = buatField();
    private final JTextField txtJumlahHalaman = buatField();
    private final JTextField txtTahunRilis = buatField();
    private final JTextField txtCari = buatField();
    private final JTextField txtStok = buatField();
    private final JLabel lblInfo = new JLabel("Penerbit");
    private final JLabel lblJumlahHalaman = new JLabel("Jumlah halaman");
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Buku", "Majalah"});

    private final DefaultTableModel modelBuku = new DefaultTableModel(
            new Object[]{"Kode", "Judul", "Penerbit", "Penulis", "Halaman", "Tahun Rilis", "Status", "Tanggal Dipinjam", "Stok"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column >= 1 && column <= 5 || column == 8; }
    };
    private final DefaultTableModel modelMajalah = new DefaultTableModel(
            new Object[]{"Kode", "Judul", "Edisi", "Penulis", "Tahun Rilis", "Status", "Tanggal Dipinjam", "Stok"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column >= 1 && column <= 4 || column == 7; }
    };

    private final JTable tabelBuku = new JTable(modelBuku);
    private final JTable tabelMajalah = new JTable(modelMajalah);
    private final JTabbedPane tabKoleksi = new JTabbedPane();
    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblBuku = new JLabel("0");
    private final JLabel lblMajalah = new JLabel("0");
    private final JLabel lblDipinjam = new JLabel("0");
    private final JLabel lblJudulHalaman = new JLabel("Katalog Koleksi");
    private final JLabel lblSubjudulHalaman = new JLabel("Kelola koleksi buku dan majalah dalam satu tempat");
    private final ArrayList<JButton> tombolMenu = new ArrayList<>();
    private String modeFilter = "Semua";
    private boolean sedangMemuatTabel;

    public PerpustakaanFrame() {
        pasangTemaFlatLaf();
        setTitle("Perpustakaan Digital");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1280, 760));
        setSize(1440, 860);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buatNavigationBar(), BorderLayout.NORTH);
        add(buatAreaUtama(), BorderLayout.CENTER);

        pasangEvent();
        pasangTableModelListener();
        muatDataDariDB();
        SwingUtilities.invokeLater(() -> txtCari.requestFocusInWindow());
    }

    private void pasangTemaFlatLaf() {
        try {
            FlatLightLaf.setup();
        } catch (Exception ignored) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored2) {}
        }
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TabbedPane.selectedBackground", SURFACE);
        UIManager.put("TabbedPane.underlineColor", PRIMARY);
        UIManager.put("TabbedPane.tabInsets", new Insets(10, 18, 10, 18));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
    }

    private JPanel buatNavigationBar() {
        JPanel navbar = new JPanel(new BorderLayout(12, 0));
        navbar.setBackground(PRIMARY_DARK);
        navbar.setBorder(new EmptyBorder(10, 18, 10, 18));

        JPanel identitas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        identitas.setOpaque(false);
        JLabel logo = new JLabel("P");
        logo.setOpaque(true);
        logo.setBackground(Color.WHITE);
        logo.setForeground(PRIMARY_DARK);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setPreferredSize(new Dimension(38, 38));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        JLabel nama = new JLabel("Perpustakaan Digital");
        nama.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nama.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Terhubung MySQL (JDBC)");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(new Color(191, 219, 254));
        judul.add(nama);
        judul.add(sub);
        identitas.add(logo);
        identitas.add(judul);
        navbar.add(identitas, BorderLayout.WEST);

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        menu.setOpaque(false);
        JButton menuKatalog = buatMenu("Katalog Koleksi", true);
        JButton menuPeminjaman = buatMenu("Peminjaman", false);
        JButton menuPengembalian = buatMenu("Pengembalian", false);
        tombolMenu.clear();
        tombolMenu.add(menuKatalog);
        tombolMenu.add(menuPeminjaman);
        tombolMenu.add(menuPengembalian);

        menuKatalog.addActionListener(e -> pilihMode("Semua", "Katalog Koleksi",
                "Kelola koleksi buku dan majalah dalam satu tempat"));
        menuPeminjaman.addActionListener(e -> pilihMode("Dipinjam", "Peminjaman",
                "Tampilkan koleksi yang sedang dipinjam"));
        menuPengembalian.addActionListener(e -> pilihMode("Tersedia", "Pengembalian",
                "Tampilkan koleksi yang tersedia untuk dipinjam"));
        menu.add(menuKatalog);
        menu.add(menuPeminjaman);
        menu.add(menuPengembalian);
        navbar.add(menu, BorderLayout.CENTER);

        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pencarian.setOpaque(false);
        txtCari.setPreferredSize(new Dimension(240, 38));
        pencarian.add(txtCari);
        JButton btnCari = buatTombol("Cari", PRIMARY, true);
        JButton btnReset = buatTombol("Reset", new Color(219, 234, 254), false);
        btnReset.setForeground(PRIMARY_DARK);
        btnCari.addActionListener(e -> cariKoleksi());
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            pilihMode("Semua", "Katalog Koleksi",
                    "Kelola koleksi buku dan majalah dalam satu tempat");
        });
        pencarian.add(btnCari);
        pencarian.add(btnReset);
        navbar.add(pencarian, BorderLayout.EAST);
        return navbar;
    }

    private JButton buatMenu(String text, boolean aktif) {
        JButton menu = new JButton(text);
        menu.setOpaque(true);
        menu.setContentAreaFilled(true);
        menu.setBorderPainted(false);
        menu.setFocusPainted(false);
        menu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menu.setFont(FONT_MEDIUM);
        menu.setForeground(aktif ? PRIMARY_DARK : Color.WHITE);
        menu.setBackground(aktif ? Color.WHITE : new Color(37, 99, 235));
        menu.setBorder(new EmptyBorder(9, 14, 9, 14));
        return menu;
    }

    private JPanel buatAreaUtama() {
        JPanel area = new JPanel(new BorderLayout(0, 12));
        area.setBackground(CANVAS);
        area.setBorder(new EmptyBorder(14, 18, 18, 18));

        JPanel toolbar = new RoundedPanel(SURFACE, SURFACE);
        toolbar.setLayout(new BorderLayout(12, 0));
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        lblJudulHalaman.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudulHalaman.setForeground(TEXT);
        lblSubjudulHalaman.setFont(FONT_REGULAR);
        lblSubjudulHalaman.setForeground(MUTED);
        judul.add(lblJudulHalaman);
        judul.add(lblSubjudulHalaman);
        toolbar.add(judul, BorderLayout.WEST);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        JButton btnTambah = buatTombol("+ Tambah Koleksi", PRIMARY, true);
        JButton btnPinjam = buatTombol("Pinjam", new Color(204, 251, 241), false);
        JButton btnKembali = buatTombol("Kembalikan", new Color(224, 231, 255), false);
        JButton btnHapus = buatTombol("Hapus", new Color(254, 226, 226), false);
        btnPinjam.setForeground(new Color(15, 118, 110));
        btnKembali.setForeground(PRIMARY_DARK);
        btnHapus.setForeground(new Color(185, 28, 28));
        btnTambah.addActionListener(e -> bukaDialogTambah());
        btnPinjam.addActionListener(e -> pinjamKoleksi());
        btnKembali.addActionListener(e -> kembalikanKoleksi());
        btnHapus.addActionListener(e -> hapusKoleksi());
        aksi.add(btnTambah);
        aksi.add(btnPinjam);
        aksi.add(btnKembali);
        aksi.add(btnHapus);
        toolbar.add(aksi, BorderLayout.EAST);

        area.add(toolbar, BorderLayout.NORTH);
        area.add(buatPanelTabel(), BorderLayout.CENTER);
        return area;
    }

    private JPanel buatPanelTabel() {
        JPanel panel = new RoundedPanel(SURFACE, SURFACE);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(8, 10, 10, 10));

        aturTabel(tabelBuku, modelBuku);
        aturTabel(tabelMajalah, modelMajalah);
        tabKoleksi.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabKoleksi.setBorder(new EmptyBorder(6, 0, 0, 0));
        tabKoleksi.addTab("Buku", buatScroll(tabelBuku));
        tabKoleksi.addTab("Majalah", buatScroll(tabelMajalah));
        panel.add(tabKoleksi, BorderLayout.CENTER);
        return panel;
    }

    private JLabel labelField(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_MEDIUM);
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(0, 0, 5, 0));
        return label;
    }

    private static JTextField buatField() {
        JTextField field = new JTextField();
        field.setFont(FONT_REGULAR);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(7, 10, 7, 10)));
        return field;
    }

    private JButton buatTombol(String text, Color background, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(FONT_MEDIUM);
        button.setBackground(background);
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 14, 9, 14));
        return button;
    }

    private JScrollPane buatScroll(JTable tabel) {
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        return scroll;
    }

    private void aturTabel(JTable tabel, DefaultTableModel model) {
        tabel.setRowHeight(54);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabel.setForeground(TEXT);
        tabel.setBackground(SURFACE);
        tabel.setSelectionBackground(new Color(191, 219, 254));
        tabel.setSelectionForeground(new Color(30, 64, 175));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setShowHorizontalLines(true);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(new Color(226, 232, 240));
        tabel.setFillsViewportHeight(true);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = tabel.getTableHeader();
        header.setPreferredSize(new Dimension(0, 48));
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setForeground(new Color(51, 65, 85));
        header.setBackground(new Color(224, 242, 254));
        header.setReorderingAllowed(false);

        if (model == modelBuku) aturLebar(tabel, new int[]{85, 280, 170, 150, 90, 110, 110, 150, 90});
        else aturLebar(tabel, new int[]{85, 300, 180, 150, 110, 110, 150, 90});

        DefaultTableCellRenderer isi = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
                if (!selected) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                c.setForeground(selected ? new Color(30, 64, 175) : TEXT);
                setBorder(new EmptyBorder(7, 10, 7, 10));
                return c;
            }
        };
        isi.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        for (int i = 0; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(isi);
        }

        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        tengah.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        for (int i = 0; i < tabel.getColumnCount(); i++) {
            if (i == 0 || i == 4 || i == 5 || i == 6 || i == 7 || i == 8) {
                tabel.getColumnModel().getColumn(i).setCellRenderer(tengah);
            }
        }

        int kolomStatus = model == modelBuku ? 6 : 5;
        tabel.getColumnModel().getColumn(kolomStatus).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focused, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setOpaque(true);
                boolean dipinjam = "Dipinjam".equals(String.valueOf(value));
                label.setText(dipinjam ? "● Dipinjam" : "● Tersedia");
                label.setForeground(dipinjam ? new Color(180, 83, 9) : new Color(4, 120, 87));
                label.setBackground(dipinjam ? new Color(254, 243, 199) : new Color(209, 250, 229));
                return label;
            }
        });
    }

    private void aturLebar(JTable tabel, int[] lebar) {
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
            tabel.getColumnModel().getColumn(i).setMinWidth(lebar[i]);
        }
    }

    private void pasangEvent() {
        cmbJenis.addActionListener(e -> perbaruiFormJenis());
        txtCari.addActionListener(e -> cariKoleksi());
        perbaruiFormJenis();
    }

    private void pasangTableModelListener() {
        modelBuku.addTableModelListener(e -> prosesEdit(e, modelBuku, daftarTampilBuku));
        modelMajalah.addTableModelListener(e -> prosesEdit(e, modelMajalah, daftarTampilMajalah));
    }

    private void muatDataDariDB() {
        try {
            daftarKoleksi.clear();
            daftarKoleksi.addAll(dao.ambilSemua());
            perbaruiTampilan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data dari database:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesEdit(TableModelEvent event, DefaultTableModel model, ArrayList<Koleksi> daftarTampil) {
        if (sedangMemuatTabel || event.getType() != TableModelEvent.UPDATE
                || event.getFirstRow() < 0 || event.getColumn() < 0
                || event.getFirstRow() >= daftarTampil.size()) return;

        int row = event.getFirstRow();
        int column = event.getColumn();
        Koleksi koleksi = daftarTampil.get(row);
        Object value = model.getValueAt(row, column);
        try {
            String text = value == null ? "" : value.toString().trim();
            if (column == 1) {
                koleksi.setJudul(text);
            } else if (koleksi instanceof Buku) {
                Buku buku = (Buku) koleksi;
                if (column == 2) buku.setPenerbit(text);
                else if (column == 3) buku.setPenulis(text);
                else if (column == 4) buku.setJumlahHalaman(Integer.parseInt(text));
                else if (column == 5) buku.setTahunRilis(Integer.parseInt(text));
                else if (column == 8) buku.setStok(Integer.parseInt(text));
            } else if (koleksi instanceof Majalah) {
                Majalah majalah = (Majalah) koleksi;
                if (column == 2) majalah.setEdisi(text);
                else if (column == 3) majalah.setPenulis(text);
                else if (column == 4) majalah.setTahunRilis(Integer.parseInt(text));
                else if (column == 7) majalah.setStok(Integer.parseInt(text));
            }
            dao.ubah(koleksi);
            perbaruiTampilan();
        } catch (NumberFormatException ex) {
            tampilkanPeringatan("Jumlah halaman dan tahun rilis harus berupa bilangan bulat.");
            muatDataDariDB();
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
            muatDataDariDB();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui database:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            muatDataDariDB();
        }
    }

    private void perbaruiFormJenis() {
        boolean jenisBuku = "Buku".equals(cmbJenis.getSelectedItem());
        lblInfo.setText(jenisBuku ? "Penerbit" : "Edisi");
        lblJumlahHalaman.setEnabled(jenisBuku);
        txtJumlahHalaman.setEnabled(jenisBuku);
        if (!jenisBuku) txtJumlahHalaman.setText("");
    }

    private void perbaruiTampilan() {
        sedangMemuatTabel = true;
        daftarTampilBuku.clear();
        daftarTampilMajalah.clear();
        modelBuku.setRowCount(0);
        modelMajalah.setRowCount(0);

        for (Koleksi koleksi : daftarKoleksi) {
            boolean cocokStatus = "Semua".equals(modeFilter)
                    || ("Dipinjam".equals(modeFilter) && koleksi.isDipinjam())
                    || ("Tersedia".equals(modeFilter) && !koleksi.isDipinjam());

            if (!cocokStatus) continue;
            if (koleksi instanceof Buku) {
                Buku buku = (Buku) koleksi;
                daftarTampilBuku.add(buku);
                modelBuku.addRow(new Object[]{buku.getKode(), buku.getJudul(), buku.getPenerbit(),
                        buku.getPenulis(), buku.getJumlahHalaman(), buku.getTahunRilis(), statusKoleksi(buku), tanggalKoleksi(buku), buku.getStok()});
            } else if (koleksi instanceof Majalah) {
                Majalah majalah = (Majalah) koleksi;
                daftarTampilMajalah.add(majalah);
                modelMajalah.addRow(new Object[]{majalah.getKode(), majalah.getJudul(), majalah.getEdisi(),
                        majalah.getPenulis(), majalah.getTahunRilis(), statusKoleksi(majalah), tanggalKoleksi(majalah), majalah.getStok()});
            }
        }

        lblTotal.setText(String.valueOf(daftarKoleksi.size()));
        lblBuku.setText(String.valueOf(daftarTampilBuku.size()));
        lblMajalah.setText(String.valueOf(daftarTampilMajalah.size()));
        int dipinjam = 0;
        for (Koleksi koleksi : daftarKoleksi) if (koleksi.isDipinjam()) dipinjam++;
        lblDipinjam.setText(String.valueOf(dipinjam));
        tabKoleksi.setTitleAt(0, "Buku (" + daftarTampilBuku.size() + ")");
        tabKoleksi.setTitleAt(1, "Majalah (" + daftarTampilMajalah.size() + ")");

        try {
            int totalDB = dao.hitungTotalKoleksi();
            lblSubjudulHalaman.setText("Total koleksi di database: " + totalDB + " item (Klik dua kali sel tabel untuk mengedit)");
        } catch (SQLException ignored) {
        }

        sedangMemuatTabel = false;
    }

    private String statusKoleksi(Koleksi koleksi) {
        return koleksi.isDipinjam() ? "Dipinjam" : "Tersedia";
    }

    private String tanggalKoleksi(Koleksi koleksi) {
        return koleksi.getTanggalDipinjam() == null ? "-"
                : koleksi.getTanggalDipinjam().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }


    private boolean tambahKoleksi() {
        String kode = txtKode.getText().trim();
        String judul = txtJudul.getText().trim();
        String penulis = txtPenulis.getText().trim();
        String info = txtInfo.getText().trim();
        boolean jenisBuku = "Buku".equals(cmbJenis.getSelectedItem());

        if (kode.isEmpty() || judul.isEmpty() || penulis.isEmpty() || info.isEmpty()) {
            tampilkanPeringatan("Kode, judul, penulis, dan informasi tambahan wajib diisi.");
            return false;
        }

        try {
            Koleksi koleksiBaru;
            if (jenisBuku) {
                int jumlahHalaman = Integer.parseInt(txtJumlahHalaman.getText().trim());
                int tahunRilis = Integer.parseInt(txtTahunRilis.getText().trim());
                if (jumlahHalaman <= 0) throw new IllegalArgumentException("Jumlah halaman harus lebih dari 0.");
                koleksiBaru = new Buku(kode, judul, info, penulis, jumlahHalaman, tahunRilis);
            } else {
                int tahunRilis = Integer.parseInt(txtTahunRilis.getText().trim());
                koleksiBaru = new Majalah(kode, judul, info, penulis, tahunRilis);
            }
            int stok = Integer.parseInt(txtStok.getText().trim());
            if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
            koleksiBaru.setStok(stok);
            dao.tambah(koleksiBaru);
        } catch (NumberFormatException e) {
            tampilkanPeringatan("Stok, jumlah halaman, dan tahun rilis harus berupa bilangan bulat.");
            return false;
        } catch (IllegalArgumentException e) {
            tampilkanPeringatan(e.getMessage());
            return false;
        } catch (SQLIntegrityConstraintViolationException e) {
            tampilkanPeringatan("Kode koleksi \"" + kode + "\" sudah terdaftar di database!");
            return false;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan ke database:\n" + e.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        txtKode.setText(""); txtJudul.setText(""); txtPenulis.setText("");
        txtInfo.setText(""); txtJumlahHalaman.setText(""); txtTahunRilis.setText(""); txtCari.setText("");
        txtStok.setText("1");
        muatDataDariDB();
        tabKoleksi.setSelectedIndex(jenisBuku ? 0 : 1);
        return true;
    }

    private Koleksi koleksiTerpilih() {
        JTable tabelAktif = tabKoleksi.getSelectedIndex() == 0 ? tabelBuku : tabelMajalah;
        ArrayList<Koleksi> daftarAktif = tabKoleksi.getSelectedIndex() == 0
                ? daftarTampilBuku : daftarTampilMajalah;
        int row = tabelAktif.getSelectedRow();
        if (row < 0 || row >= daftarAktif.size()) {
            tampilkanPeringatan("Pilih satu koleksi pada tabel terlebih dahulu.");
            return null;
        }
        return daftarAktif.get(row);
    }

    private void pinjamKoleksi() {
        Koleksi koleksi = koleksiTerpilih();
        if (koleksi == null) return;
        if (koleksi.isDipinjam()) { tampilkanPeringatan("Koleksi ini sedang dipinjam."); return; }
        if (koleksi.getStok() <= 0) { tampilkanPeringatan("Stok koleksi habis, tidak dapat dipinjam."); return; }
        try {
            koleksi.pinjam();
            dao.updateStatusPinjam(koleksi);
            muatDataDariDB();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui status pinjam:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            muatDataDariDB();
        }
    }

    private void kembalikanKoleksi() {
        Koleksi koleksi = koleksiTerpilih();
        if (koleksi == null) return;
        if (!koleksi.isDipinjam()) { tampilkanPeringatan("Koleksi ini belum dipinjam."); return; }
        try {
            koleksi.kembalikan();
            dao.updateStatusPinjam(koleksi);
            muatDataDariDB();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui status pengembalian:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            muatDataDariDB();
        }
    }

    private void hapusKoleksi() {
        Koleksi koleksi = koleksiTerpilih();
        if (koleksi == null) return;
        if (koleksi.isDipinjam()) {
            tampilkanPeringatan("Koleksi yang sedang dipinjam tidak dapat dihapus.");
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus koleksi \"" + koleksi.getJudul() + "\"?",
                "Konfirmasi Penghapusan", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) {
            try {
                dao.hapus(koleksi);
                muatDataDariDB();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus dari database:\n" + ex.getMessage(),
                        "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cariKoleksi() {
        String kataKunci = txtCari.getText().trim();
        if (kataKunci.isEmpty()) {
            muatDataDariDB();
            return;
        }
        try {
            daftarKoleksi.clear();
            daftarKoleksi.addAll(dao.cari(kataKunci));
            perbaruiTampilan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mencari data di database:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanPeringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    private static class RoundedPanel extends JPanel {
        private final Color warnaAtas;
        private final Color warnaBawah;

        RoundedPanel(Color warnaAtas, Color warnaBawah) {
            this.warnaAtas = warnaAtas;
            this.warnaBawah = warnaBawah;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (warnaAtas != warnaBawah) {
                g2.setPaint(new GradientPaint(0, 0, warnaAtas, getWidth(), getHeight(), warnaBawah));
            } else {
                g2.setColor(warnaAtas);
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void pilihMode(String mode, String judul, String subjudul) {
        modeFilter = mode;
        txtCari.setText("");
        lblJudulHalaman.setText(judul);
        lblSubjudulHalaman.setText(subjudul);

        for (JButton tombol : tombolMenu) {
            boolean aktif = tombol.getText().trim().equals(judul);
            tombol.setForeground(aktif ? PRIMARY_DARK : Color.WHITE);
            tombol.setBackground(aktif ? Color.WHITE : new Color(37, 99, 235));
        }
        muatDataDariDB();
    }

    private void bukaDialogTambah() {
        JDialog dialog = new JDialog(this, "Tambah Koleksi", true);
        dialog.setContentPane(buatPanelForm());
        dialog.setSize(360, 570);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(18, 18, 12, 18));
        panel.setBackground(SURFACE);

        JLabel lblJudul = new JLabel("Tambah Koleksi");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudul.setForeground(TEXT);
        lblJudul.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblJudul);

        panel.add(Box.createVerticalStrut(12));
        panel.add(labelField("Jenis Koleksi"));
        cmbJenis.setFont(FONT_REGULAR);
        cmbJenis.setForeground(TEXT);
        cmbJenis.setBackground(SURFACE);
        cmbJenis.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(7, 10, 7, 10)));
        cmbJenis.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(cmbJenis);

        panel.add(labelField("Kode"));
        panel.add(txtKode);
        panel.add(labelField("Judul"));
        panel.add(txtJudul);
        panel.add(labelField("Penulis"));
        panel.add(txtPenulis);
        panel.add(lblInfo);
        panel.add(txtInfo);
        panel.add(lblJumlahHalaman);
        panel.add(txtJumlahHalaman);
        panel.add(labelField("Tahun Rilis"));
        panel.add(txtTahunRilis);
        panel.add(labelField("Stok"));
        txtStok.setText("1");
        panel.add(txtStok);

        panel.add(Box.createVerticalStrut(18));
        JButton btnSimpan = buatTombol("Simpan", PRIMARY, true);
        JButton btnBatal = buatTombol("Batal", new Color(219, 234, 254), false);
        btnBatal.setForeground(PRIMARY_DARK);
        btnSimpan.addActionListener(e -> {
            if (tambahKoleksi()) {
                SwingUtilities.getWindowAncestor(panel).dispose();
            }
        });
        btnBatal.addActionListener(e -> SwingUtilities.getWindowAncestor(panel).dispose());
        JPanel panelAksi = new JPanel();
        panelAksi.setOpaque(false);
        panelAksi.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelAksi.add(btnSimpan);
        panelAksi.add(btnBatal);
        panel.add(panelAksi);

        return panel;
    }
}
