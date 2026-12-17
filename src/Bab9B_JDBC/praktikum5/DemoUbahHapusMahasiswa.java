package Bab9B_JDBC.praktikum5;
import Bab9B_JDBC.praktikum3.Mahasiswa;
import java.sql.SQLException;
public class DemoUbahHapusMahasiswa {
    public static void main(String[] args) {
        MahasiswaDAO dao = new MahasiswaDAO();
        try {
            // Uji Ubah data A002
            int barisDiubah = dao.ubah(new Mahasiswa("A002", "Siti", "Sistem Informasi", 3.90));
            System.out.println("Jumlah baris diubah: " + barisDiubah);

            // Uji Hapus data A004 (jika ada dari eksperimen sebelumnya)
            int barisDihapus = dao.hapus("A004");
            System.out.println("Jumlah baris dihapus: " + barisDihapus);

            // Tampilkan data terkini
            for (Mahasiswa m : dao.ambilSemua()) {
                System.out.printf("%s | %s | %s | %.2f%n",
                        m.getNim(), m.getNama(), m.getProdi(), m.getIpk());
            }
        } catch (SQLException ex) {
            System.err.println("Operasi gagal: " + ex.getMessage());
        }
    }
}
