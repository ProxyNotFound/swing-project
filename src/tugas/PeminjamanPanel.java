package tugas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PeminjamanPanel extends JPanel {
    private static final Color BLUE = new Color(29, 78, 216);
    private static final Color NAVY = new Color(15, 42, 85);
    private static final Color INK = new Color(30, 41, 59);
    private final Petugas pengguna;
    private final PeminjamanDAO dao = new PeminjamanDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Username", "Tanggal", "Tanggal Transaksi", "Nama Pengunjung",
                    "Buku", "Majalah", "Total Koleksi", "Masih Dipinjam", "Denda"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private final JPanel statistikAdmin = new JPanel(new GridLayout(1, 2, 14, 0));
    private final JLabel totalTransaksi = new JLabel("0");
    private final JLabel totalPengunjung = new JLabel("0");

    public PeminjamanPanel(Petugas pengguna) {
        this.pengguna = pengguna;
        setLayout(new BorderLayout(0, 16));
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(24, 28, 28, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Transaksi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel(pengguna.isAdmin() || "petugas".equalsIgnoreCase(pengguna.getPeran())
                ? "Pantau transaksi pengunjung dan proses pengembalian buku"
                : "Riwayat buku yang Anda pinjam");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));
        judul.add(title);
        judul.add(Box.createVerticalStrut(5));
        judul.add(subtitle);
        header.add(judul, BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        aksi.setOpaque(false);
        JButton refresh = button("Muat Ulang", new Color(219, 234, 254), NAVY);
        refresh.addActionListener(e -> muatData());
        aksi.add(refresh);
        if (staf()) {
            JButton kembali = button("Proses Pengembalian / Denda", BLUE, Color.WHITE);
            kembali.addActionListener(e -> kembalikan());
            aksi.add(kembali);
        }
        header.add(aksi, BorderLayout.EAST);
        JPanel areaAtas = new JPanel(new BorderLayout(0, 14));
        areaAtas.setOpaque(false);
        areaAtas.add(header, BorderLayout.NORTH);
        if (pengguna.isAdmin()) {
            statistikAdmin.setOpaque(false);
            statistikAdmin.add(kartuStatistik("TOTAL TRANSAKSI SEMUA PENGUNJUNG", totalTransaksi));
            statistikAdmin.add(kartuStatistik("PENGUNJUNG YANG PERNAH MEMINJAM", totalPengunjung));
            areaAtas.add(statistikAdmin, BorderLayout.CENTER);
        }
        add(areaAtas, BorderLayout.NORTH);

        tabel.setRowHeight(42);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.setForeground(INK);
        tabel.setSelectionBackground(new Color(219, 234, 254));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabel.getTableHeader().setBackground(new Color(224, 242, 254));
        tabel.getTableHeader().setReorderingAllowed(false);
        sembunyikanKolom(0);
        sembunyikanKolom(1);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(4, 4, 4, 4)));
        add(scroll, BorderLayout.CENTER);
        muatData();
    }

    public void refresh() {
        muatData();
    }

    private void muatData() {
        try {
            List<Transaksi> daftar = dao.ambilTransaksi(pengguna);
            model.setRowCount(0);
            DateTimeFormatter formatTanggal = DateTimeFormatter.ofPattern("dd MMM yyyy");
            NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            for (Transaksi item : daftar) {
                model.addRow(new Object[]{item.getUsername(), item.getTanggal(),
                        item.getTanggal().format(formatTanggal), item.getNamaPengunjung(),
                        item.getJumlahBuku(), item.getJumlahMajalah(), item.getJumlahKoleksi(),
                        item.getJumlahAktif(), formatRupiah.format(item.getTotalDenda())});
            }
            if (pengguna.isAdmin()) muatStatistikAdmin();
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat transaksi", ex);
        }
    }

    private JPanel kartuStatistik(String judul, JLabel nilai) {
        JPanel kartu = new JPanel();
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(new EmptyBorder(12, 16, 12, 16));
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(judul);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(new Color(100, 116, 139));
        nilai.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nilai.setForeground(BLUE);
        kartu.add(label);
        kartu.add(Box.createVerticalStrut(5));
        kartu.add(nilai);
        return kartu;
    }

    private void muatStatistikAdmin() throws SQLException {
        StatistikTransaksi statistik = dao.hitungStatistikSemuaPengunjung(pengguna);
        totalTransaksi.setText(String.valueOf(statistik.getJumlahTransaksi()));
        totalPengunjung.setText(String.valueOf(statistik.getJumlahPengunjung()));
    }

    private boolean staf() {
        return pengguna.isAdmin() || "petugas".equalsIgnoreCase(pengguna.getPeran());
    }

    private void sembunyikanKolom(int index) {
        tabel.getColumnModel().getColumn(index).setMinWidth(0);
        tabel.getColumnModel().getColumn(index).setMaxWidth(0);
        tabel.getColumnModel().getColumn(index).setWidth(0);
    }

    private void kembalikan() {
        if (!staf()) {
            JOptionPane.showMessageDialog(this, "Hanya petugas atau admin yang dapat memproses pengembalian dan denda.",
                    "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selected = tabel.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang berisi buku atau majalah aktif.",
                    "Pilih Transaksi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int row = tabel.convertRowIndexToModel(selected);
        try {
            String username = String.valueOf(model.getValueAt(row, 0));
            LocalDate tanggal = (LocalDate) model.getValueAt(row, 1);
            List<Peminjaman> daftar = dao.ambilSemua(pengguna);
            List<Peminjaman> aktif = new ArrayList<>();
            for (Peminjaman item : daftar) {
                if (username.equals(item.getUsernamePeminjam())
                        && tanggal.equals(item.getTanggalPinjam())
                        && "Dipinjam".equalsIgnoreCase(item.getStatus())) {
                    aktif.add(item);
                }
            }
            if (aktif.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tidak ada buku atau majalah aktif dalam transaksi ini.",
                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
                muatData();
                return;
            }

            String[] pilihan = new String[aktif.size()];
            for (int i = 0; i < aktif.size(); i++) {
                Peminjaman item = aktif.get(i);
                java.math.BigDecimal denda = PeminjamanDAO.hitungDenda(
                        item.getTanggalJatuhTempo(), LocalDate.now());
                pilihan[i] = item.getJudul() + " (" + item.getJenis() + ", " + item.getKode()
                        + ") - denda " + NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(denda);
            }
            Object dipilih = JOptionPane.showInputDialog(this,
                    "Pilih buku atau koleksi yang akan dikembalikan:",
                    "Proses Pengembalian", JOptionPane.QUESTION_MESSAGE,
                    null, pilihan, pilihan[0]);
            if (dipilih == null) return;
            int index = java.util.Arrays.asList(pilihan).indexOf(dipilih);
            Peminjaman item = aktif.get(index);
            java.math.BigDecimal denda = PeminjamanDAO.hitungDenda(
                    item.getTanggalJatuhTempo(), LocalDate.now());
            int konfirmasi = JOptionPane.showConfirmDialog(this,
                    "Proses pengembalian \"" + item.getJudul() + "\"?\n"
                            + "Denda keterlambatan: "
                            + NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(denda),
                    "Konfirmasi Pengembalian dan Denda", JOptionPane.YES_NO_OPTION);
            if (konfirmasi != JOptionPane.YES_OPTION) return;
            dao.kembalikan(item.getId(), pengguna);
            muatData();
            JOptionPane.showMessageDialog(this, "Pengembalian berhasil dicatat, denda disimpan, dan stok diperbarui.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal memproses pengembalian", ex);
        }
    }

    private JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void tampilkanError(String pesan, SQLException ex) {
        JOptionPane.showMessageDialog(this, pesan + ":\n" + ex.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }
}
