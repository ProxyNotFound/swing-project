package tugas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class DialogKelolaPetugas extends JDialog {
    private PetugasDAO dao;
    private Petugas petugasAktif;
    private DefaultTableModel model;
    private JTable tabel;

    public DialogKelolaPetugas(Frame induk, PetugasDAO dao, Petugas petugasAktif) {
        super(induk, "Kelola Petugas", true);
        this.dao = dao;
        this.petugasAktif = petugasAktif;

        setSize(560, 380);
        setLocationRelativeTo(induk);
        setLayout(new BorderLayout(10, 10));

        String[] kolom = {"ID", "Username", "Nama Lengkap", "Peran"};
        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(model);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JButton btnTambah = new JButton("Tambah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnTutup = new JButton("Tutup");

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.add(btnTambah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnTutup);
        add(panelTombol, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahPetugas());
        btnHapus.addActionListener(e -> hapusPetugas());
        btnTutup.addActionListener(e -> dispose());

        muatData();
    }

    private void muatData() {
        model.setRowCount(0);
        try {
            ArrayList<Petugas> daftar = dao.ambilSemua();
            for (Petugas p : daftar) {
                model.addRow(new Object[]{p.getId(), p.getUsername(), p.getNamaLengkap(), p.getPeran()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Kesalahan database:\n" + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahPetugas() {
        JTextField txtUsername = new JTextField();
        JPasswordField txtPassword = new JPasswordField();
        JTextField txtNama = new JTextField();
        JComboBox<String> cmbPeran = new JComboBox<>(new String[]{"petugas", "admin"});

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Username"));
        form.add(txtUsername);
        form.add(new JLabel("Password"));
        form.add(txtPassword);
        form.add(new JLabel("Nama Lengkap"));
        form.add(txtNama);
        form.add(new JLabel("Peran"));
        form.add(cmbPeran);

        int hasil = JOptionPane.showConfirmDialog(this, form, "Tambah Petugas",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (hasil == JOptionPane.OK_OPTION) {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            String nama = txtNama.getText().trim();
            String peran = (String) cmbPeran.getSelectedItem();

            if (username.isEmpty() || password.length() < 6 || nama.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Semua field wajib diisi dan password minimal 6 karakter!",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                dao.tambah(username, password, nama, peran);
                muatData();
                JOptionPane.showMessageDialog(this, "Petugas berhasil ditambahkan.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menambah petugas:\n" + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hapusPetugas() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih petugas yang akan dihapus terlebih dahulu.");
            return;
        }
        int id = (int) model.getValueAt(baris, 0);
        String username = (String) model.getValueAt(baris, 1);

        if (id == petugasAktif.getId()) {
            JOptionPane.showMessageDialog(this,
                    "Anda tidak boleh menghapus akun Anda sendiri!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus petugas \"" + username + "\"?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                dao.hapus(id);
                muatData();
                JOptionPane.showMessageDialog(this, "Petugas berhasil dihapus.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus petugas:\n" + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}