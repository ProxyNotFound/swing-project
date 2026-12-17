package tugas;

import java.util.Locale;

public class Majalah extends Koleksi implements DapatDicari {
    private String edisi;
    private String penulis;

    public Majalah(String kode, String judul, String edisi) {
        this(kode, judul, edisi, "Daffa", 2026);
    }

    public Majalah(String kode, String judul, String edisi, String penulis) {
        this(kode, judul, edisi, penulis, 2026);
    }

    public Majalah(String kode, String judul, String edisi, String penulis,
                   int tahunRilis) {
        super(kode, judul, tahunRilis);
        setEdisi(edisi);
        setPenulis(penulis);
    }

    public String getEdisi() {
        return edisi;
    }

    public void setEdisi(String edisi) {
        this.edisi = nilaiWajib(edisi, "Edisi");
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = nilaiWajib(penulis, "Penulis");
    }

    @Override
    public String getJenis() {
        return "Majalah";
    }

    @Override
    public boolean cocok(String kataKunci) {
        if (kataKunci == null) {
            return false;
        }
        String kata = kataKunci.trim().toLowerCase(Locale.ROOT);
        return getJudul().toLowerCase(Locale.ROOT).contains(kata)
                || edisi.toLowerCase(Locale.ROOT).contains(kata)
                || penulis.toLowerCase(Locale.ROOT).contains(kata);
    }
}
