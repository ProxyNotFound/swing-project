package Bab9B_JDBC.praktikum3;
import Bab9B_JDBC.praktikum2.Koneksi;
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
}