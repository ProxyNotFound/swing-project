package Bab9B_JDBC.praktikum2;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
public class DemoKoneksi {
    public static void main(String[] args) {
        String sql = "SELECT nim, nama, prodi, ipk "
                + "FROM mahasiswa ORDER BY nim";
        try (Connection conn = Koneksi.getKoneksi();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("Koneksi ke db_akademik berhasil");
            System.out.println("-------------------------------");
            while (rs.next()) {
                String nim = rs.getString("nim");
                String nama = rs.getString("nama");
                String prodi = rs.getString("prodi");
                double ipk = rs.getDouble("ipk");
                System.out.println(nim + " | " + nama + " | "
                        + prodi + " | " + ipk);
            }
        } catch (SQLException ex) {
            System.out.println("Koneksi gagal: " + ex.getMessage());
        }
    }
}
