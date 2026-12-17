package Bab9B_JDBC.praktikum4;
import Bab9B_JDBC.praktikum3.Mahasiswa;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
public class DemoTambahMahasiswa {
    public static void main(String[] args) {
        MahasiswaDAO dao = new MahasiswaDAO();
        Mahasiswa mBaru = new Mahasiswa("A006", "D'angelo", "Teknik Elektro", 3.50);

        try {
            dao.tambah(mBaru);
            System.out.println("Berhasil menambah data: " + mBaru.getNim() + " - " + mBaru.getNama());

            // Tampilkan semua data setelah ditambah
            for (Mahasiswa m : dao.ambilSemua()) {
                System.out.printf("%s | %s | %s | %.2f%n",
                        m.getNim(), m.getNama(), m.getProdi(), m.getIpk());
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            System.err.println("Gagal: NIM " + mBaru.getNim() + " sudah terdaftar!");
        } catch (SQLException ex) {
            System.err.println("Kesalahan database: " + ex.getMessage());
        }
    }
}
