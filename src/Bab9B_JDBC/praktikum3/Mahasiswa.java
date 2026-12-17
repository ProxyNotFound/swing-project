package Bab9B_JDBC.praktikum3;
public class Mahasiswa {
    private String nim;
    private String nama;
    private String prodi;
    private double ipk;

    public Mahasiswa(String nim, String nama, String prodi, double ipk) {
        this.nim = nim;
        this.nama = nama;
        this.prodi = prodi;
        this.ipk = ipk;
    }

    public String getNim() { return nim; }
    public String getNama() { return nama; }
    public String getProdi() { return prodi; }
    public double getIpk() { return ipk; }
}
