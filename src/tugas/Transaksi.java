package tugas;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaksi {
    private final String username;
    private final String namaPengunjung;
    private final LocalDate tanggal;
    private final int jumlahBuku;
    private final int jumlahMajalah;
    private final int jumlahAktif;
    private final BigDecimal totalDenda;

    public Transaksi(String username, String namaPengunjung, LocalDate tanggal,
                     int jumlahBuku, int jumlahMajalah, int jumlahAktif,
                     BigDecimal totalDenda) {
        this.username = username;
        this.namaPengunjung = namaPengunjung;
        this.tanggal = tanggal;
        this.jumlahBuku = jumlahBuku;
        this.jumlahMajalah = jumlahMajalah;
        this.jumlahAktif = jumlahAktif;
        this.totalDenda = totalDenda;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaPengunjung() {
        return namaPengunjung;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public int getJumlahBuku() {
        return jumlahBuku;
    }

    public int getJumlahMajalah() {
        return jumlahMajalah;
    }

    public int getJumlahAktif() {
        return jumlahAktif;
    }

    public BigDecimal getTotalDenda() {
        return totalDenda;
    }

    public int getJumlahKoleksi() {
        return jumlahBuku + jumlahMajalah;
    }
}
