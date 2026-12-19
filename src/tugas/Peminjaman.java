package tugas;

import java.time.LocalDate;
import java.math.BigDecimal;

public class Peminjaman {
    private final long id;
    private final String kode;
    private final String jenis;
    private final String judul;
    private final String usernamePeminjam;
    private final String namaPeminjam;
    private final LocalDate tanggalPinjam;
    private final LocalDate tanggalJatuhTempo;
    private final LocalDate tanggalKembali;
    private final String status;
    private final BigDecimal denda;

    public Peminjaman(long id, String kode, String jenis, String judul,
                      String usernamePeminjam, String namaPeminjam,
                      LocalDate tanggalPinjam, LocalDate tanggalJatuhTempo,
                      LocalDate tanggalKembali, String status, BigDecimal denda) {
        this.id = id;
        this.kode = kode;
        this.jenis = jenis;
        this.judul = judul;
        this.usernamePeminjam = usernamePeminjam;
        this.namaPeminjam = namaPeminjam;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalJatuhTempo = tanggalJatuhTempo;
        this.tanggalKembali = tanggalKembali;
        this.status = status;
        this.denda = denda;
    }

    public long getId() { return id; }
    public String getKode() { return kode; }
    public String getJenis() { return jenis; }
    public String getJudul() { return judul; }
    public String getUsernamePeminjam() { return usernamePeminjam; }
    public String getNamaPeminjam() { return namaPeminjam; }
    public LocalDate getTanggalPinjam() { return tanggalPinjam; }
    public LocalDate getTanggalJatuhTempo() { return tanggalJatuhTempo; }
    public LocalDate getTanggalKembali() { return tanggalKembali; }
    public String getStatus() { return status; }
    public BigDecimal getDenda() { return denda; }
}
