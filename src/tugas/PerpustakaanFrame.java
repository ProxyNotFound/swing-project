package tugas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PerpustakaanFrame extends JPanel {
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color NAVY = new Color(15, 42, 85);
    private static final Color CANVAS = new Color(241, 245, 249);
    private final Petugas pengguna;
    private final KoleksiDAO koleksiDao = new KoleksiDAO();
    private final PeminjamanDAO peminjamanDao = new PeminjamanDAO();
    private final ArrayList<Koleksi> buku = new ArrayList<>();
    private final ArrayList<Koleksi> majalah = new ArrayList<>();
    private final JTextField cari = new JTextField();
    private final DefaultTableModel bukuModel = new DefaultTableModel(
            new Object[]{"Kode", "Judul", "Penerbit", "Penulis", "Halaman", "Tahun", "Status", "Stok", "Kali Dipinjam"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel majalahModel = new DefaultTableModel(
            new Object[]{"Kode", "Judul", "Edisi", "Penulis", "Tahun", "Status", "Stok", "Kali Dipinjam"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable bukuTabel = new JTable(bukuModel);
    private final JTable majalahTabel = new JTable(majalahModel);
    private final JTabbedPane tab = new JTabbedPane();
    private final JLabel jumlah = new JLabel("Memuat koleksi...");

    public PerpustakaanFrame(Petugas pengguna) {
        this.pengguna = pengguna;
        setLayout(new BorderLayout(0, 16));
        setBackground(CANVAS);
        setBorder(new EmptyBorder(24, 28, 28, 28));
        add(buatHeader(), BorderLayout.NORTH);
        add(buatKatalog(), BorderLayout.CENTER);
        aturTabel(bukuTabel);
        aturTabel(majalahTabel);
        muatData();
    }

    public void refresh() {
        muatData();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 12));
        header.setOpaque(false);
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Katalog Koleksi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Jelajahi buku dan majalah yang tersedia di SmartPerpustakaan");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));
        judul.add(title);
        judul.add(Box.createVerticalStrut(5));
        judul.add(subtitle);
        header.add(judul, BorderLayout.NORTH);

        JPanel actions = new JPanel(new BorderLayout(12, 0));
        actions.setOpaque(false);
        JPanel search = new JPanel(new BorderLayout(8, 0));
        search.setOpaque(false);
        cari.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cari.setPreferredSize(new Dimension(240, 40));
        cari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(8, 10, 8, 10)));
        JButton btnCari = tombol("Cari", new Color(219, 234, 254), NAVY);
        JButton btnReset = tombol("Reset", Color.WHITE, NAVY);
        btnCari.addActionListener(e -> muatData());
        btnReset.addActionListener(e -> { cari.setText(""); muatData(); });
        cari.addActionListener(e -> muatData());
        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(btnCari);
        searchButtons.add(btnReset);
        search.add(cari, BorderLayout.CENTER);
        search.add(searchButtons, BorderLayout.EAST);
        actions.add(search, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        if (staf()) {
            JButton tambah = tombol("+ Tambah Koleksi", BLUE, Color.WHITE);
            JButton edit = tombol("Edit", new Color(219, 234, 254), NAVY);
            JButton hapus = tombol("Hapus", new Color(254, 226, 226), new Color(185, 28, 28));
            tambah.addActionListener(e -> dialogKoleksi(null));
            edit.addActionListener(e -> editKoleksi());
            hapus.addActionListener(e -> hapusKoleksi());
            buttons.add(tambah);
            buttons.add(edit);
            buttons.add(hapus);
        } else {
            JButton pinjam = tombol("Pinjam Koleksi", BLUE, Color.WHITE);
            pinjam.addActionListener(e -> pinjamKoleksi());
            buttons.add(pinjam);
        }
        jumlah.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jumlah.setForeground(new Color(71, 85, 105));
        buttons.add(jumlah);
        actions.add(buttons, BorderLayout.EAST);
        header.add(actions, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buatKatalog() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(10, 10, 10, 10)));
        tab.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tab.addTab("Buku", new JScrollPane(bukuTabel));
        tab.addTab("Majalah", new JScrollPane(majalahTabel));
        panel.add(tab, BorderLayout.CENTER);
        return panel;
    }

    private void aturTabel(JTable tabel) {
        tabel.setRowHeight(44);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setSelectionBackground(new Color(219, 234, 254));
        tabel.setAutoCreateRowSorter(true);
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabel.getTableHeader().setBackground(new Color(224, 242, 254));
        tabel.getTableHeader().setReorderingAllowed(false);
    }

    private void muatData() {
        try {
            List<Koleksi> semua = koleksiDao.ambilSemua();
            Map<String, Map<String, Integer>> jumlahPeminjaman =
                    peminjamanDao.hitungPeminjamanPerKoleksi();
            String kata = cari.getText().trim().toLowerCase();
            buku.clear();
            majalah.clear();
            bukuModel.setRowCount(0);
            majalahModel.setRowCount(0);
            for (Koleksi koleksi : semua) {
                if (!kata.isEmpty() && !informasi(koleksi).contains(kata)) continue;
                if (koleksi instanceof Buku) {
                    Buku item = (Buku) koleksi;
                    buku.add(item);
                    bukuModel.addRow(new Object[]{item.getKode(), item.getJudul(), item.getPenerbit(),
                            item.getPenulis(), item.getJumlahHalaman(), item.getTahunRilis(),
                            status(item), item.getStok(), jumlahPeminjaman(jumlahPeminjaman, item)});
                } else if (koleksi instanceof Majalah) {
                    Majalah item = (Majalah) koleksi;
                    majalah.add(item);
                    majalahModel.addRow(new Object[]{item.getKode(), item.getJudul(), item.getEdisi(),
                            item.getPenulis(), item.getTahunRilis(), status(item), item.getStok(),
                            jumlahPeminjaman(jumlahPeminjaman, item)});
                }
            }
            jumlah.setText((buku.size() + majalah.size()) + " koleksi");
            tab.setTitleAt(0, "Buku (" + buku.size() + ")");
            tab.setTitleAt(1, "Majalah (" + majalah.size() + ")");
        } catch (SQLException ex) {
            error("Gagal memuat katalog", ex);
        }
    }

    private int jumlahPeminjaman(Map<String, Map<String, Integer>> jumlah, Koleksi koleksi) {
        Map<String, Integer> perJenis = jumlah.get(koleksi.getJenis());
        return perJenis == null ? 0 : perJenis.getOrDefault(koleksi.getKode(), 0);
    }

    private String informasi(Koleksi koleksi) {
        String detail = koleksi.getKode() + " " + koleksi.getJudul() + " " + koleksi.getJenis();
        if (koleksi instanceof Buku) {
            Buku item = (Buku) koleksi;
            detail += " " + item.getPenerbit() + " " + item.getPenulis();
        } else {
            Majalah item = (Majalah) koleksi;
            detail += " " + item.getEdisi() + " " + item.getPenulis();
        }
        return detail.toLowerCase();
    }

    private String status(Koleksi koleksi) {
        return koleksi.getStok() > 0 ? "Tersedia" : "Stok habis";
    }

    private boolean staf() {
        return pengguna.isAdmin() || "petugas".equalsIgnoreCase(pengguna.getPeran());
    }

    private Koleksi koleksiTerpilih() {
        JTable tabel = tab.getSelectedIndex() == 0 ? bukuTabel : majalahTabel;
        ArrayList<Koleksi> daftar = tab.getSelectedIndex() == 0 ? buku : majalah;
        int selected = tabel.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih koleksi pada tabel terlebih dahulu.",
                    "Pilih Koleksi", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int row = tabel.convertRowIndexToModel(selected);
        return row < daftar.size() ? daftar.get(row) : null;
    }

    private void pinjamKoleksi() {
        Koleksi item = koleksiTerpilih();
        if (item == null) return;
        if (item.getStok() <= 0) {
            JOptionPane.showMessageDialog(this, "Stok koleksi sedang habis.",
                    "Tidak Tersedia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int jawaban = JOptionPane.showConfirmDialog(this,
                "Pinjam \"" + item.getJudul() + "\" selama 7 hari?",
                "Konfirmasi Peminjaman", JOptionPane.YES_NO_OPTION);
        if (jawaban != JOptionPane.YES_OPTION) return;
        try {
            peminjamanDao.pinjam(item, pengguna);
            muatData();
            JOptionPane.showMessageDialog(this,
                    "Peminjaman berhasil dicatat. Batas pengembalian 7 hari dari hari ini.",
                    "Peminjaman Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            error("Peminjaman tidak berhasil", ex);
            muatData();
        }
    }

    private void dialogKoleksi(Koleksi existing) {
        JComboBox<String> jenis = new JComboBox<>(new String[]{"Buku", "Majalah"});
        if (existing != null) jenis.setSelectedItem(existing.getJenis());
        jenis.setEnabled(existing == null);
        JTextField kode = new JTextField(existing == null ? "" : existing.getKode());
        kode.setEnabled(existing == null);
        JTextField judul = new JTextField(existing == null ? "" : existing.getJudul());
        JTextField penulis = new JTextField(existing instanceof Buku ? ((Buku) existing).getPenulis()
                : existing instanceof Majalah ? ((Majalah) existing).getPenulis() : "");
        JTextField info = new JTextField(existing instanceof Buku ? ((Buku) existing).getPenerbit()
                : existing instanceof Majalah ? ((Majalah) existing).getEdisi() : "");
        JTextField angka = new JTextField(existing instanceof Buku
                ? String.valueOf(((Buku) existing).getJumlahHalaman()) : "");
        JTextField tahun = new JTextField(existing == null ? String.valueOf(java.time.Year.now().getValue())
                : String.valueOf(existing.getTahunRilis()));
        JTextField stok = new JTextField(existing == null ? "1" : String.valueOf(existing.getStok()));
        JLabel labelInfo = new JLabel();
        JLabel labelAngka = new JLabel("Jumlah halaman");
        Runnable syncLabels = () -> {
            boolean isBuku = "Buku".equals(jenis.getSelectedItem());
            labelInfo.setText(isBuku ? "Penerbit" : "Edisi");
            labelAngka.setVisible(isBuku);
            angka.setVisible(isBuku);
        };
        jenis.addActionListener(e -> syncLabels.run());
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Jenis")); form.add(jenis);
        form.add(new JLabel("Kode")); form.add(kode);
        form.add(new JLabel("Judul")); form.add(judul);
        form.add(new JLabel("Penulis")); form.add(penulis);
        form.add(labelInfo); form.add(info);
        form.add(labelAngka); form.add(angka);
        form.add(new JLabel("Tahun rilis")); form.add(tahun);
        form.add(new JLabel("Stok")); form.add(stok);
        syncLabels.run();
        int hasil = JOptionPane.showConfirmDialog(this, form,
                existing == null ? "Tambah Koleksi" : "Edit Koleksi",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (hasil != JOptionPane.OK_OPTION) return;
        try {
            String id = kode.getText().trim();
            String nama = judul.getText().trim();
            String author = penulis.getText().trim();
            String detail = info.getText().trim();
            int year = Integer.parseInt(tahun.getText().trim());
            int stock = Integer.parseInt(stok.getText().trim());
            if (id.isEmpty() || nama.isEmpty() || author.isEmpty() || detail.isEmpty()) {
                throw new IllegalArgumentException("Semua informasi wajib diisi.");
            }
            Koleksi item;
            if ("Buku".equals(jenis.getSelectedItem())) {
                int pages = Integer.parseInt(angka.getText().trim());
                Buku result = new Buku(id, nama, detail, author, pages, year);
                result.setStok(stock);
                item = result;
            } else {
                Majalah result = new Majalah(id, nama, detail, author, year);
                result.setStok(stock);
                item = result;
            }
            if (existing == null) koleksiDao.tambah(item);
            else koleksiDao.ubah(item);
            muatData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah halaman, tahun, dan stok harus berupa angka.",
                    "Data Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Kode koleksi sudah digunakan.",
                    "Kode Duplikat", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            error("Gagal menyimpan koleksi", ex);
        }
    }

    private void editKoleksi() {
        Koleksi item = koleksiTerpilih();
        if (item != null) dialogKoleksi(item);
    }

    private void hapusKoleksi() {
        Koleksi item = koleksiTerpilih();
        if (item == null) return;
        try {
            if (peminjamanDao.jumlahAktif(item) > 0) {
                JOptionPane.showMessageDialog(this, "Koleksi masih memiliki peminjaman aktif.",
                        "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int pilihan = JOptionPane.showConfirmDialog(this,
                    "Hapus \"" + item.getJudul() + "\" dari katalog?",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (pilihan == JOptionPane.YES_OPTION) {
                koleksiDao.hapus(item);
                muatData();
            }
        } catch (SQLException ex) {
            error("Gagal menghapus koleksi", ex);
        }
    }

    private JButton tombol(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 13, 10, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void error(String pesan, SQLException ex) {
        JOptionPane.showMessageDialog(this, pesan + ":\n" + ex.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }
}
