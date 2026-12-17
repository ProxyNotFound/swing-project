package Bab9B_JDBC.praktikum6;

import Bab9B_JDBC.praktikum2.Koneksi;
import Bab9B_JDBC.praktikum3.Mahasiswa;
import java.sql.*;
import java.util.ArrayList;

public class MahasiswaDAO {

    public ArrayList<Mahasiswa> ambilSemua() throws SQLException {
        String sql = "SELECT nim, nama, prodi, ipk FROM mahasiswa ORDER BY nim";
        ArrayList<Mahasiswa> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new Mahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("prodi"),
                        rs.getDouble("ipk")
                ));
            }
        }
        return daftar;
    }

    public void tambah(Mahasiswa m) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, nama, prodi, ipk) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNim());
            ps.setString(2, m.getNama());
            ps.setString(3, m.getProdi());
            ps.setDouble(4, m.getIpk());
            ps.executeUpdate();
        }
    }

    public int ubah(Mahasiswa m) throws SQLException {
        String sql = "UPDATE mahasiswa SET nama = ?, prodi = ?, ipk = ? WHERE nim = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getProdi());
            ps.setDouble(3, m.getIpk());
            ps.setString(4, m.getNim());
            return ps.executeUpdate();
        }
    }

    public int hapus(String nim) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            return ps.executeUpdate();
        }
    }

    // VERSI RENTAN SQL INJECTION (Hanya untuk uji coba Eksperimen 4)
    public ArrayList<Mahasiswa> cari(String kataKunci) throws SQLException {
        String sql = "SELECT nim, nama, prodi, ipk FROM mahasiswa "
                + "WHERE nama LIKE '%" + kataKunci + "%'";
        ArrayList<Mahasiswa> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getKoneksi();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                daftar.add(new Mahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("prodi"),
                        rs.getDouble("ipk")
                ));
            }
        }
        return daftar;
    }
}