package tugas;

public class StatistikTransaksi {
    private final int jumlahTransaksi;
    private final int jumlahPengunjung;

    public StatistikTransaksi(int jumlahTransaksi, int jumlahPengunjung) {
        this.jumlahTransaksi = jumlahTransaksi;
        this.jumlahPengunjung = jumlahPengunjung;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public int getJumlahPengunjung() {
        return jumlahPengunjung;
    }
}
