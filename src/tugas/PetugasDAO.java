package tugas;

import java.sql.*;
import java.util.ArrayList;

public class PetugasDAO {

    public int jumlahAkun() throws SQLException {
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM petugas");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public Petugas login(String username, String password) throws SQLException {
        return login(username, password, null);
    }

    public Petugas login(String username, String password, String peran) throws SQLException {
        String sql = "SELECT id, username, nama_lengkap, peran FROM petugas "
                + "WHERE username = ? AND password = ? AND (? IS NULL OR peran = ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            ps.setString(3, peran);
            ps.setString(4, peran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("nama_lengkap"),
                            rs.getString("peran")
                    );
                }
            }
        }
        return null;
    }

    public ArrayList<Petugas> ambilSemua() throws SQLException {
        String sql = "SELECT id, username, nama_lengkap, peran FROM petugas ORDER BY id";
        ArrayList<Petugas> daftar = new ArrayList<>();
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Petugas(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("nama_lengkap"),
                        rs.getString("peran")
                ));
            }
        }
        return daftar;
    }

    public int tambah(String username, String password, String namaLengkap, String peran) throws SQLException {
        String sql = "INSERT INTO petugas (username, password, nama_lengkap, peran) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            ps.setString(3, namaLengkap);
            ps.setString(4, peran);
            return ps.executeUpdate();
        }
    }

    public int hapus(int id) throws SQLException {
        String sql = "DELETE FROM petugas WHERE id = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public int ubahPassword(String username, String lama, String baru) throws SQLException {
        String sql = "UPDATE petugas SET password = ? WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(baru));
            ps.setString(2, username);
            ps.setString(3, PasswordUtil.hash(lama));
            return ps.executeUpdate();
        }
    }
}