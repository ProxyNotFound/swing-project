package tugas;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PeminjamanDAO {
    public static final BigDecimal DENDA_PER_HARI = new BigDecimal("1000");

    public int jumlahAktif(Koleksi koleksi) throws SQLException {
        DatabaseSetup.initialize();
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE kode_koleksi = ? "
                + "AND jenis = ? AND status = 'Dipinjam'";
        try (Connection connection = Koneksi.getKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, koleksi.getKode());
            statement.setString(2, koleksi.getJenis());
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    public void pinjam(Koleksi koleksi, Petugas peminjam) throws SQLException {
        DatabaseSetup.initialize();
        String table = tableFor(koleksi.getJenis());
        LocalDate hariIni = LocalDate.now();
        try (Connection connection = Koneksi.getKoneksi()) {
            connection.setAutoCommit(false);
            try {
                int stok;
                try (PreparedStatement lock = connection.prepareStatement(
                        "SELECT stok FROM " + table + " WHERE kode = ? FOR UPDATE")) {
                    lock.setString(1, koleksi.getKode());
                    try (ResultSet result = lock.executeQuery()) {
                        if (!result.next()) throw new SQLException("Koleksi tidak ditemukan.");
                        stok = result.getInt("stok");
                    }
                }
                if (stok <= 0) throw new SQLException("Stok koleksi habis.");
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE " + table + " SET stok = stok - 1, status = ? WHERE kode = ?")) {
                    update.setString(1, stok == 1 ? "Dipinjam" : "Tersedia");
                    update.setString(2, koleksi.getKode());
                    update.executeUpdate();
                }
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO peminjaman (kode_koleksi, jenis, username_peminjam, nama_peminjam, "
                                + "tanggal_pinjam, tanggal_jatuh_tempo, status) VALUES (?, ?, ?, ?, ?, ?, 'Dipinjam')")) {
                    insert.setString(1, koleksi.getKode());
                    insert.setString(2, koleksi.getJenis());
                    insert.setString(3, peminjam.getUsername());
                    insert.setString(4, peminjam.getNamaLengkap());
                    insert.setDate(5, Date.valueOf(hariIni));
                    insert.setDate(6, Date.valueOf(hariIni.plusDays(7)));
                    insert.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void kembalikan(long id, Petugas pengguna) throws SQLException {
        DatabaseSetup.initialize();
        try (Connection connection = Koneksi.getKoneksi()) {
            connection.setAutoCommit(false);
            try {
                String jenis;
                String kode;
                String username;
                LocalDate jatuhTempo;
                try (PreparedStatement lock = connection.prepareStatement(
                        "SELECT jenis, kode_koleksi, username_peminjam, tanggal_jatuh_tempo FROM peminjaman "
                                + "WHERE id = ? AND status = 'Dipinjam' FOR UPDATE")) {
                    lock.setLong(1, id);
                    try (ResultSet result = lock.executeQuery()) {
                        if (!result.next()) throw new SQLException("Peminjaman aktif tidak ditemukan.");
                        jenis = result.getString("jenis");
                        kode = result.getString("kode_koleksi");
                        username = result.getString("username_peminjam");
                        jatuhTempo = result.getDate("tanggal_jatuh_tempo").toLocalDate();
                    }
                }
                if (!pengguna.isAdmin() && !"petugas".equalsIgnoreCase(pengguna.getPeran())) {
                    throw new SQLException("Pengembalian dan penetapan denda hanya dapat dilakukan petugas atau admin.");
                }
                String table = tableFor(jenis);
                try (PreparedStatement updateStock = connection.prepareStatement(
                        "UPDATE " + table + " SET stok = stok + 1, status = 'Tersedia' WHERE kode = ?")) {
                    updateStock.setString(1, kode);
                    if (updateStock.executeUpdate() != 1) throw new SQLException("Koleksi tidak ditemukan.");
                }
                BigDecimal denda = hitungDenda(jatuhTempo, LocalDate.now());
                try (PreparedStatement updateLoan = connection.prepareStatement(
                        "UPDATE peminjaman SET status = 'Dikembalikan', tanggal_kembali = ?, denda = ? WHERE id = ?")) {
                    updateLoan.setDate(1, Date.valueOf(LocalDate.now()));
                    updateLoan.setBigDecimal(2, denda);
                    updateLoan.setLong(3, id);
                    updateLoan.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public static BigDecimal hitungDenda(LocalDate jatuhTempo, LocalDate tanggalPengembalian) {
        long hariTerlambat = Math.max(0, ChronoUnit.DAYS.between(jatuhTempo, tanggalPengembalian));
        return DENDA_PER_HARI.multiply(BigDecimal.valueOf(hariTerlambat));
    }

    public List<Peminjaman> ambilSemua(Petugas pengguna) throws SQLException {
        DatabaseSetup.initialize();
        String sql = "SELECT p.id, p.kode_koleksi, p.jenis, "
                + "COALESCE(b.judul, m.judul, '(koleksi dihapus)') AS judul, "
                + "p.username_peminjam, p.nama_peminjam, p.tanggal_pinjam, "
                + "p.tanggal_jatuh_tempo, p.tanggal_kembali, p.status, p.denda "
                + "FROM peminjaman p LEFT JOIN buku b ON p.jenis = 'Buku' AND b.kode = p.kode_koleksi "
                + "LEFT JOIN majalah m ON p.jenis = 'Majalah' AND m.kode = p.kode_koleksi ";
        boolean staf = pengguna.isAdmin() || "petugas".equalsIgnoreCase(pengguna.getPeran());
        sql += staf ? "ORDER BY p.tanggal_pinjam DESC, p.id DESC"
                : "WHERE p.username_peminjam = ? ORDER BY p.tanggal_pinjam DESC, p.id DESC";
        List<Peminjaman> daftar = new ArrayList<>();
        try (Connection connection = Koneksi.getKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (!staf) statement.setString(1, pengguna.getUsername());
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Date kembali = result.getDate("tanggal_kembali");
                    daftar.add(new Peminjaman(result.getLong("id"), result.getString("kode_koleksi"),
                            result.getString("jenis"), result.getString("judul"),
                            result.getString("username_peminjam"), result.getString("nama_peminjam"),
                            result.getDate("tanggal_pinjam").toLocalDate(),
                            result.getDate("tanggal_jatuh_tempo").toLocalDate(),
                            kembali == null ? null : kembali.toLocalDate(), result.getString("status"),
                            result.getBigDecimal("denda")));
                }
            }
        }
        return daftar;
    }

    public List<Transaksi> ambilTransaksi(Petugas pengguna) throws SQLException {
        DatabaseSetup.initialize();
        boolean staf = pengguna.isAdmin() || "petugas".equalsIgnoreCase(pengguna.getPeran());
        String sql = "SELECT p.username_peminjam, p.nama_peminjam, p.tanggal_pinjam, "
                + "SUM(CASE WHEN p.jenis = 'Buku' THEN 1 ELSE 0 END) AS jumlah_buku, "
                + "SUM(CASE WHEN p.jenis = 'Majalah' THEN 1 ELSE 0 END) AS jumlah_majalah, "
                + "SUM(CASE WHEN p.status = 'Dipinjam' THEN 1 ELSE 0 END) AS jumlah_aktif, "
                + "SUM(p.denda + CASE WHEN p.status = 'Dipinjam' "
                + "AND p.tanggal_jatuh_tempo < CURDATE() "
                + "THEN DATEDIFF(CURDATE(), p.tanggal_jatuh_tempo) * 1000 ELSE 0 END) AS total_denda "
                + "FROM peminjaman p ";
        if (!staf) sql += "WHERE p.username_peminjam = ? ";
        sql += "GROUP BY p.username_peminjam, p.nama_peminjam, p.tanggal_pinjam "
                + "ORDER BY p.tanggal_pinjam DESC, p.nama_peminjam ASC";

        List<Transaksi> daftar = new ArrayList<>();
        try (Connection connection = Koneksi.getKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (!staf) statement.setString(1, pengguna.getUsername());
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    daftar.add(new Transaksi(result.getString("username_peminjam"),
                            result.getString("nama_peminjam"),
                            result.getDate("tanggal_pinjam").toLocalDate(),
                            result.getInt("jumlah_buku"), result.getInt("jumlah_majalah"),
                            result.getInt("jumlah_aktif"), result.getBigDecimal("total_denda")));
                }
            }
        }
        return daftar;
    }

    public StatistikTransaksi hitungStatistikSemuaPengunjung(Petugas pengguna) throws SQLException {
        if (!pengguna.isAdmin()) {
            throw new SQLException("Statistik seluruh pengunjung hanya dapat diakses admin.");
        }
        DatabaseSetup.initialize();
        String sql = "SELECT COUNT(*) AS jumlah_transaksi, "
                + "COUNT(DISTINCT username_peminjam) AS jumlah_pengunjung FROM peminjaman";
        try (Connection connection = Koneksi.getKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return new StatistikTransaksi(result.getInt("jumlah_transaksi"),
                    result.getInt("jumlah_pengunjung"));
        }
    }

    public Map<String, Map<String, Integer>> hitungPeminjamanPerKoleksi() throws SQLException {
        DatabaseSetup.initialize();
        Map<String, Map<String, Integer>> jumlah = new HashMap<>();
        String sql = "SELECT jenis, kode_koleksi, COUNT(*) AS total "
                + "FROM peminjaman GROUP BY jenis, kode_koleksi";
        try (Connection connection = Koneksi.getKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                jumlah.computeIfAbsent(result.getString("jenis"), key -> new HashMap<>())
                        .put(result.getString("kode_koleksi"), result.getInt("total"));
            }
        }
        return jumlah;
    }

    public int hitungTotalPeminjaman() throws SQLException {
        DatabaseSetup.initialize();
        try (Connection connection = Koneksi.getKoneksi();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM peminjaman");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private String tableFor(String jenis) throws SQLException {
        if ("Buku".equalsIgnoreCase(jenis)) return "buku";
        if ("Majalah".equalsIgnoreCase(jenis)) return "majalah";
        throw new SQLException("Jenis koleksi tidak dikenal.");
    }
}
