package tugas;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseSetup {
    private static boolean initialized;

    private DatabaseSetup() {
    }

    public static synchronized void initialize() throws SQLException {
        if (initialized) return;
        try (Connection connection = Koneksi.getKoneksi();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS buku ("
                    + "kode VARCHAR(50) PRIMARY KEY, judul VARCHAR(255) NOT NULL, "
                    + "penerbit VARCHAR(255) NOT NULL, penulis VARCHAR(255) NOT NULL, "
                    + "halaman INT NOT NULL, tahun_rilis INT NOT NULL, "
                    + "status VARCHAR(20) NOT NULL DEFAULT 'Tersedia', "
                    + "tanggal_dipinjam DATE NULL, tanggal_jatuh_tempo DATE NULL, "
                    + "stok INT NOT NULL DEFAULT 1) ENGINE=InnoDB");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS majalah ("
                    + "kode VARCHAR(50) PRIMARY KEY, judul VARCHAR(255) NOT NULL, "
                    + "edisi VARCHAR(255) NOT NULL, penulis VARCHAR(255) NOT NULL, "
                    + "tahun_rilis INT NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'Tersedia', "
                    + "tanggal_dipinjam DATE NULL, tanggal_jatuh_tempo DATE NULL, "
                    + "stok INT NOT NULL DEFAULT 1) ENGINE=InnoDB");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS petugas ("
                    + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, username VARCHAR(80) NOT NULL UNIQUE, "
                    + "password VARCHAR(255) NOT NULL, nama_lengkap VARCHAR(150) NOT NULL, "
                    + "peran VARCHAR(20) NOT NULL DEFAULT 'petugas') ENGINE=InnoDB");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS pengunjung ("
                    + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, username VARCHAR(80) NOT NULL UNIQUE, "
                    + "password VARCHAR(255) NOT NULL, nama_lengkap VARCHAR(150) NOT NULL) ENGINE=InnoDB");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS peminjaman ("
                    + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, kode_koleksi VARCHAR(50) NOT NULL, "
                    + "jenis VARCHAR(20) NOT NULL, username_peminjam VARCHAR(80) NOT NULL, "
                    + "nama_peminjam VARCHAR(150) NOT NULL, tanggal_pinjam DATE NOT NULL, "
                    + "tanggal_jatuh_tempo DATE NOT NULL, tanggal_kembali DATE NULL, "
                    + "status VARCHAR(20) NOT NULL DEFAULT 'Dipinjam', "
                    + "denda DECIMAL(12,2) NOT NULL DEFAULT 0, "
                    + "INDEX idx_peminjaman_peminjam (username_peminjam, status), "
                    + "INDEX idx_peminjaman_koleksi (jenis, kode_koleksi, status)) ENGINE=InnoDB");
            pastikanKolomTahunRilis(connection, statement, "buku");
            pastikanKolomTahunRilis(connection, statement, "majalah");
            statement.executeUpdate("ALTER TABLE buku ADD COLUMN IF NOT EXISTS stok INT NOT NULL DEFAULT 1");
            statement.executeUpdate("ALTER TABLE majalah ADD COLUMN IF NOT EXISTS stok INT NOT NULL DEFAULT 1");
            statement.executeUpdate("ALTER TABLE buku ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'Tersedia'");
            statement.executeUpdate("ALTER TABLE majalah ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'Tersedia'");
            statement.executeUpdate("ALTER TABLE buku ADD COLUMN IF NOT EXISTS tanggal_dipinjam DATE NULL");
            statement.executeUpdate("ALTER TABLE majalah ADD COLUMN IF NOT EXISTS tanggal_dipinjam DATE NULL");
            statement.executeUpdate("ALTER TABLE buku ADD COLUMN IF NOT EXISTS tanggal_jatuh_tempo DATE NULL");
            statement.executeUpdate("ALTER TABLE majalah ADD COLUMN IF NOT EXISTS tanggal_jatuh_tempo DATE NULL");
            statement.executeUpdate("ALTER TABLE peminjaman ADD COLUMN IF NOT EXISTS "
                    + "denda DECIMAL(12,2) NOT NULL DEFAULT 0");
            statement.executeUpdate("UPDATE buku b SET b.stok = GREATEST(b.stok, 1), "
                    + "b.status = 'Tersedia' WHERE EXISTS (SELECT 1 FROM peminjaman p "
                    + "WHERE p.username_peminjam = '__legacy__' AND p.jenis = 'Buku' "
                    + "AND p.kode_koleksi = b.kode)");
            statement.executeUpdate("UPDATE majalah m SET m.stok = GREATEST(m.stok, 1), "
                    + "m.status = 'Tersedia' WHERE EXISTS (SELECT 1 FROM peminjaman p "
                    + "WHERE p.username_peminjam = '__legacy__' AND p.jenis = 'Majalah' "
                    + "AND p.kode_koleksi = m.kode)");
            statement.executeUpdate("DELETE FROM peminjaman WHERE username_peminjam = '__legacy__'");
        }
        initialized = true;
    }

    private static void pastikanKolomTahunRilis(Connection connection, Statement statement,
                                                 String tabel) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        boolean adaTahunRilis = adaKolom(metadata, connection.getCatalog(), tabel, "tahun_rilis");
        boolean adaTahunLama = adaKolom(metadata, connection.getCatalog(), tabel, "tahun");
        if (!adaTahunRilis) {
            statement.executeUpdate("ALTER TABLE " + tabel
                    + " ADD COLUMN tahun_rilis INT NOT NULL DEFAULT 2026");
        }
        if (adaTahunLama) {
            statement.executeUpdate("UPDATE " + tabel + " SET tahun_rilis = tahun");
        }
    }

    private static boolean adaKolom(DatabaseMetaData metadata, String database, String tabel,
                                    String kolom) throws SQLException {
        try (ResultSet columns = metadata.getColumns(database, null, tabel, null)) {
            while (columns.next()) {
                if (kolom.equalsIgnoreCase(columns.getString("COLUMN_NAME"))) return true;
            }
        }
        return false;
    }
}
