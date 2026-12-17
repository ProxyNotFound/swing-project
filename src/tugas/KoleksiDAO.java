package tugas;

import java.sql.*;
import java.util.ArrayList;

public class KoleksiDAO {

    private void pastikanKolomStok() throws SQLException {
        try (Connection conn = Koneksi.getKoneksi(); Statement st = conn.createStatement()) {
            st.executeUpdate("ALTER TABLE buku ADD COLUMN IF NOT EXISTS stok INT NOT NULL DEFAULT 1");
            st.executeUpdate("ALTER TABLE majalah ADD COLUMN IF NOT EXISTS stok INT NOT NULL DEFAULT 1");
        }
    }

    public ArrayList<Koleksi> ambilSemua() throws SQLException {
        pastikanKolomStok();
        ArrayList<Koleksi> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getKoneksi()) {
            String sqlBuku = "SELECT * FROM buku ORDER BY kode";
            try (PreparedStatement ps = conn.prepareStatement(sqlBuku);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Buku b = new Buku(rs.getString("kode"), rs.getString("judul"),
                            rs.getString("penerbit"), rs.getString("penulis"),
                            rs.getInt("halaman"), rs.getInt("tahun_rilis"));
                    b.muatStokDariDB(rs.getInt("stok"));
                    boolean isDipinjam = "Dipinjam".equalsIgnoreCase(rs.getString("status"));
                    Date tglP = rs.getDate("tanggal_dipinjam");
                    Date tglT = rs.getDate("tanggal_jatuh_tempo");
                    b.muatStatusDariDB(isDipinjam,
                            tglP != null ? tglP.toLocalDate() : null,
                            tglT != null ? tglT.toLocalDate() : null);
                    daftar.add(b);
                }
            }

            String sqlMajalah = "SELECT * FROM majalah ORDER BY kode";
            try (PreparedStatement ps = conn.prepareStatement(sqlMajalah);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Majalah m = new Majalah(rs.getString("kode"), rs.getString("judul"),
                            rs.getString("edisi"), rs.getString("penulis"),
                            rs.getInt("tahun_rilis"));
                    m.muatStokDariDB(rs.getInt("stok"));
                    boolean isDipinjam = "Dipinjam".equalsIgnoreCase(rs.getString("status"));
                    Date tglP = rs.getDate("tanggal_dipinjam");
                    Date tglT = rs.getDate("tanggal_jatuh_tempo");
                    m.muatStatusDariDB(isDipinjam,
                            tglP != null ? tglP.toLocalDate() : null,
                            tglT != null ? tglT.toLocalDate() : null);
                    daftar.add(m);
                }
            }
        }
        return daftar;
    }

    public void tambah(Koleksi k) throws SQLException {
        pastikanKolomStok();
        try (Connection conn = Koneksi.getKoneksi()) {
            if (k instanceof Buku) {
                Buku b = (Buku) k;
                String sql = "INSERT INTO buku (kode, judul, penerbit, penulis, halaman, tahun_rilis, status, stok) VALUES (?, ?, ?, ?, ?, ?, 'Tersedia', ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, b.getKode()); ps.setString(2, b.getJudul());
                    ps.setString(3, b.getPenerbit()); ps.setString(4, b.getPenulis());
                    ps.setInt(5, b.getJumlahHalaman()); ps.setInt(6, b.getTahunRilis());
                    ps.setInt(7, b.getStok()); ps.executeUpdate();
                }
            } else if (k instanceof Majalah) {
                Majalah m = (Majalah) k;
                String sql = "INSERT INTO majalah (kode, judul, edisi, penulis, tahun_rilis, status, stok) VALUES (?, ?, ?, ?, ?, 'Tersedia', ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, m.getKode()); ps.setString(2, m.getJudul());
                    ps.setString(3, m.getEdisi()); ps.setString(4, m.getPenulis());
                    ps.setInt(5, m.getTahunRilis()); ps.setInt(6, m.getStok()); ps.executeUpdate();
                }
            }
        }
    }

    public void ubah(Koleksi k) throws SQLException {
        pastikanKolomStok();
        try (Connection conn = Koneksi.getKoneksi()) {
            if (k instanceof Buku) {
                Buku b = (Buku) k;
                String sql = "UPDATE buku SET judul=?, penerbit=?, penulis=?, halaman=?, tahun_rilis=?, stok=? WHERE kode=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, b.getJudul()); ps.setString(2, b.getPenerbit());
                    ps.setString(3, b.getPenulis()); ps.setInt(4, b.getJumlahHalaman());
                    ps.setInt(5, b.getTahunRilis()); ps.setInt(6, b.getStok()); ps.setString(7, b.getKode());
                    ps.executeUpdate();
                }
            } else if (k instanceof Majalah) {
                Majalah m = (Majalah) k;
                String sql = "UPDATE majalah SET judul=?, edisi=?, penulis=?, tahun_rilis=?, stok=? WHERE kode=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, m.getJudul()); ps.setString(2, m.getEdisi());
                    ps.setString(3, m.getPenulis()); ps.setInt(4, m.getTahunRilis());
                    ps.setInt(5, m.getStok()); ps.setString(6, m.getKode()); ps.executeUpdate();
                }
            }
        }
    }

    public void updateStatusPinjam(Koleksi k) throws SQLException {
        pastikanKolomStok();
        String tabel = (k instanceof Buku) ? "buku" : "majalah";
        String sql = "UPDATE " + tabel + " SET status=?, tanggal_dipinjam=?, tanggal_jatuh_tempo=?, stok=? WHERE kode=?";
        try (Connection conn = Koneksi.getKoneksi(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.isDipinjam() ? "Dipinjam" : "Tersedia");
            ps.setDate(2, k.getTanggalDipinjam() != null ? Date.valueOf(k.getTanggalDipinjam()) : null);
            ps.setDate(3, k.getTanggalJatuhTempo() != null ? Date.valueOf(k.getTanggalJatuhTempo()) : null);
            ps.setInt(4, k.getStok()); ps.setString(5, k.getKode()); ps.executeUpdate();
        }
    }

    public void hapus(Koleksi k) throws SQLException {
        String tabel = (k instanceof Buku) ? "buku" : "majalah";
        try (Connection conn = Koneksi.getKoneksi(); PreparedStatement ps = conn.prepareStatement("DELETE FROM " + tabel + " WHERE kode=?")) {
            ps.setString(1, k.getKode()); ps.executeUpdate();
        }
    }

    public ArrayList<Koleksi> cari(String kataKunci) throws SQLException {
        pastikanKolomStok();
        ArrayList<Koleksi> hasil = new ArrayList<>();
        String param = "%" + kataKunci + "%";
        try (Connection conn = Koneksi.getKoneksi()) {
            String sqlBuku = "SELECT * FROM buku WHERE kode LIKE ? OR judul LIKE ? OR penerbit LIKE ? OR penulis LIKE ? ORDER BY kode";
            try (PreparedStatement ps = conn.prepareStatement(sqlBuku)) {
                ps.setString(1, param); ps.setString(2, param); ps.setString(3, param); ps.setString(4, param);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Buku b = new Buku(rs.getString("kode"), rs.getString("judul"), rs.getString("penerbit"),
                                rs.getString("penulis"), rs.getInt("halaman"), rs.getInt("tahun_rilis"));
                        b.muatStokDariDB(rs.getInt("stok"));
                        boolean dipinjam = "Dipinjam".equalsIgnoreCase(rs.getString("status"));
                        Date tglP = rs.getDate("tanggal_dipinjam"); Date tglT = rs.getDate("tanggal_jatuh_tempo");
                        b.muatStatusDariDB(dipinjam, tglP != null ? tglP.toLocalDate() : null, tglT != null ? tglT.toLocalDate() : null);
                        hasil.add(b);
                    }
                }
            }

            String sqlMajalah = "SELECT * FROM majalah WHERE kode LIKE ? OR judul LIKE ? OR edisi LIKE ? OR penulis LIKE ? ORDER BY kode";
            try (PreparedStatement ps = conn.prepareStatement(sqlMajalah)) {
                ps.setString(1, param); ps.setString(2, param); ps.setString(3, param); ps.setString(4, param);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Majalah m = new Majalah(rs.getString("kode"), rs.getString("judul"), rs.getString("edisi"),
                                rs.getString("penulis"), rs.getInt("tahun_rilis"));
                        m.muatStokDariDB(rs.getInt("stok"));
                        boolean dipinjam = "Dipinjam".equalsIgnoreCase(rs.getString("status"));
                        Date tglP = rs.getDate("tanggal_dipinjam"); Date tglT = rs.getDate("tanggal_jatuh_tempo");
                        m.muatStatusDariDB(dipinjam, tglP != null ? tglP.toLocalDate() : null, tglT != null ? tglT.toLocalDate() : null);
                        hasil.add(m);
                    }
                }
            }
        }
        return hasil;
    }

    public int hitungTotalKoleksi() throws SQLException {
        int total = 0;
        try (Connection conn = Koneksi.getKoneksi()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM buku"); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total += rs.getInt(1);
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM majalah"); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total += rs.getInt(1);
            }
        }
        return total;
    }
}
