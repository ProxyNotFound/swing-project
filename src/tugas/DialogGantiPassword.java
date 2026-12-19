package tugas;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;

public class DialogGantiPassword extends JDialog {
    private PetugasDAO dao;
    private Petugas petugas;
    private JPasswordField txtLama;
    private JPasswordField txtBaru;
    private JPasswordField txtUlang;

    public DialogGantiPassword(Frame induk, PetugasDAO dao, Petugas petugas) {
        super(induk, "Ganti Password", true);
        this.dao = dao;
        this.petugas = petugas;

        setSize(380, 230);
        setResizable(false);
        setLocationRelativeTo(induk);
        setLayout(new BorderLayout(10, 10));

        txtLama = new JPasswordField();
        txtBaru = new JPasswordField();
        txtUlang = new JPasswordField();

        JPanel panelForm = new JPanel(new GridLayout(3, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        panelForm.add(new JLabel("Password lama"));
        panelForm.add(txtLama);
        panelForm.add(new JLabel("Password baru"));
        panelForm.add(txtBaru);
        panelForm.add(new JLabel("Ulangi password baru"));
        panelForm.add(txtUlang);
        add(panelForm, BorderLayout.CENTER);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal = new JButton("Batal");
        JPanel panelTombol = new JPanel(new FlowLayout());
        panelTombol.add(btnSimpan);
        panelTombol.add(btnBatal);
        add(panelTombol, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSimpan);
    }

    private void simpan() {
        char[] cLama = txtLama.getPassword();
        char[] cBaru = txtBaru.getPassword();
        char[] cUlang = txtUlang.getPassword();

        String lama = new String(cLama);
        String baru = new String(cBaru);
        String ulang = new String(cUlang);

        Arrays.fill(cLama, ' ');
        Arrays.fill(cBaru, ' ');
        Arrays.fill(cUlang, ' ');

        if (lama.isEmpty() || baru.isEmpty()) {
            peringatan("Seluruh isian wajib diisi");
            return;
        }
        if (baru.length() < 6) {
            peringatan("Password baru minimal 6 karakter");
            return;
        }
        if (!baru.equals(ulang)) {
            peringatan("Konfirmasi password tidak sama");
            return;
        }
        try {
            int diubah = dao.ubahPassword(petugas.getUsername(), lama, baru);
            if (diubah == 0) {
                peringatan("Password lama salah");
                return;
            }
            JOptionPane.showMessageDialog(this, "Password berhasil diubah");
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Kesalahan database:\n" + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}