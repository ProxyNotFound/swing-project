package Bab9A_Swing.praktikum6;

public class DiskonMahasiswa implements Diskon {
    @Override
    public String getNama() {
        return "Diskon Mahasiswa";
    }

    @Override
    public double hitungDiskon(double total) {
        return total * 15 / 100;
    }
}
