package tugas;

import javax.swing.*;

public class DemoPerpustakaan {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PerpustakaanFrame().setVisible(true));
    }
}
