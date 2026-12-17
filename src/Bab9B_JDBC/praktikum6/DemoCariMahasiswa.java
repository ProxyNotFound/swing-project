package Bab9B_JDBC.praktikum6;

import Bab9B_JDBC.praktikum3.Mahasiswa;
import java.sql.SQLException;

public class DemoCariMahasiswa {
    public static void main(String[] args) {
        String kataKunci = args.length == 0 ? "si" : String.join(" ", args);
        try {
            for (Mahasiswa m : new MahasiswaDAO().cari(kataKunci)) {
                System.out.printf("%s | %s | %s | %.2f%n",
                        m.getNim(), m.getNama(), m.getProdi(), m.getIpk());
            }
        } catch (SQLException ex) {
            System.err.println("Pencarian gagal: " + ex.getMessage());
        }
    }
}