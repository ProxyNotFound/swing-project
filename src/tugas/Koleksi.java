package tugas;

import java.time.LocalDate;

public abstract class Koleksi {
    private String kode;
    private String judul;
    private boolean dipinjam;
    private LocalDate tanggalDipinjam;
    private LocalDate tanggalJatuhTempo;
    private int tahunRilis;
    private int stok;

    public Koleksi(String kode, String judul) {
        this(kode, judul, 2026);
    }

    public Koleksi(String kode, String judul, int tahunRilis) {
        setKode(kode);
        setJudul(judul);
        setTahunRilis(tahunRilis);
        this.dipinjam = false;
        this.tanggalDipinjam = null;
        this.tanggalJatuhTempo = null;
        this.stok = 1;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = nilaiWajib(kode, "Kode");
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = nilaiWajib(judul, "Judul");
    }

    public boolean isDipinjam() {
        return dipinjam;
    }

    public LocalDate getTanggalDipinjam() {
        return tanggalDipinjam;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public int getTahunRilis() {
        return tahunRilis;
    }

    public void setTahunRilis(int tahunRilis) {
        if (tahunRilis < 1900 || tahunRilis > 2100) {
            throw new IllegalArgumentException("Tahun rilis harus antara 1900 sampai 2100.");
        }
        this.tahunRilis = tahunRilis;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public void muatStokDariDB(int stok) {
        setStok(stok);
    }

    public void pinjam() {
        if (dipinjam) {
            throw new IllegalStateException("Koleksi sedang dipinjam.");
        }
        if (stok <= 0) {
            throw new IllegalStateException("Stok koleksi habis.");
        }
        dipinjam = true;
        tanggalDipinjam = LocalDate.now();
        tanggalJatuhTempo = tanggalDipinjam.plusDays(7);
        stok--;
    }

    public void kembalikan() {
        if (!dipinjam) {
            throw new IllegalStateException("Koleksi belum dipinjam.");
        }
        dipinjam = false;
        tanggalDipinjam = null;
        tanggalJatuhTempo = null;
        stok++;
    }

    public void muatStatusDariDB(boolean dipinjam, LocalDate tglPinjam, LocalDate tglJatuhTempo) {
        this.dipinjam = dipinjam;
        this.tanggalDipinjam = tglPinjam;
        this.tanggalJatuhTempo = tglJatuhTempo;
    }

    public abstract String getJenis();

    protected String nilaiWajib(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    @Override
    public String toString() {
        return kode + " - " + judul;
    }
}
