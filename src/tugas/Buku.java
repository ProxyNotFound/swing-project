package tugas;

import java.util.Locale;

public class Buku extends Koleksi implements DapatDicari {
    private String penerbit;
    private String penulis;
    private int jumlahHalaman;

    public Buku(String kode, String judul, String penerbit, int jumlahHalaman) {
        this(kode, judul, penerbit, "Daffa", jumlahHalaman, 2026);
    }

    public Buku(String kode, String judul, String penerbit, String penulis, int jumlahHalaman) {
        this(kode, judul, penerbit, penulis, jumlahHalaman, 2026);
    }

    public Buku(String kode, String judul, String penerbit, String penulis,
                int jumlahHalaman, int tahunRilis) {
        super(kode, judul, tahunRilis);
        setPenerbit(penerbit);
        setPenulis(penulis);
        setJumlahHalaman(jumlahHalaman);
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = nilaiWajib(penerbit, "Penerbit");
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = nilaiWajib(penulis, "Penulis");
    }

    public int getJumlahHalaman() {
        return jumlahHalaman;
    }

    public void setJumlahHalaman(int jumlahHalaman) {
        if (jumlahHalaman <= 0) {
            throw new IllegalArgumentException("Jumlah halaman harus lebih dari 0.");
        }
        this.jumlahHalaman = jumlahHalaman;
    }

    @Override
    public String getJenis() {
        return "Buku";
    }

    @Override
    public boolean cocok(String kataKunci) {
        if (kataKunci == null) {
            return false;
        }
        String kata = kataKunci.trim().toLowerCase(Locale.ROOT);
        return getJudul().toLowerCase(Locale.ROOT).contains(kata)
                || penerbit.toLowerCase(Locale.ROOT).contains(kata)
                || penulis.toLowerCase(Locale.ROOT).contains(kata);
    }
}
