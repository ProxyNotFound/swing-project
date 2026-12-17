package Bab9B_JDBC.praktikum3;

import javax.swing.SwingUtilities;

public class DemoFormMahasiswa {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormMahasiswa().setVisible(true));
    }
}