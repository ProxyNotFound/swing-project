package tugas;

public class Petugas {
    private int id;
    private String username;
    private String namaLengkap;
    private String peran;

    public Petugas(int id, String username, String namaLengkap, String peran) {
        this.id = id;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.peran = peran;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getPeran() {
        return peran;
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(peran);
    }
}