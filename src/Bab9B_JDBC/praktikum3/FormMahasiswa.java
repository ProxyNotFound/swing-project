package Bab9B_JDBC.praktikum3;

import Bab9B_JDBC.praktikum6.MahasiswaDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;

public class FormMahasiswa extends JFrame {
    private MahasiswaDAO dao = new MahasiswaDAO();
    private JTextField txtNim;
    private JTextField txtNama;
    private JComboBox<String> cmbProdi;
    private JTextField txtIpk;
    private JTextField txtCari;
    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnBersihkan;
    private JButton btnCari;
    private JButton btnSemua;
    private JTable tabel;
    private DefaultTableModel model;

    public FormMahasiswa() {
        setTitle("Data Mahasiswa (JDBC)");
        setSize(640, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // NORTH: form isian
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));

        txtNim = new JTextField();
        txtNama = new JTextField();
        String[] prodi = {"Informatika", "Sistem Informasi", "Teknik Elektro"};
        cmbProdi = new JComboBox<>(prodi);
        txtIpk = new JTextField();

        panelForm.add(new JLabel("NIM"));
        panelForm.add(txtNim);
        panelForm.add(new JLabel("Nama"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("Program Studi"));
        panelForm.add(cmbProdi);
        panelForm.add(new JLabel("IPK (0.0 - 4.0)"));
        panelForm.add(txtIpk);
        add(panelForm, BorderLayout.NORTH);

        // CENTER: tabel (sel tidak dapat diedit)
        String[] kolom = {"NIM", "Nama", "Program Studi", "IPK"};
        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(model);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // SOUTH: tombol aksi dan pencarian
        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnBersihkan = new JButton("Bersihkan");

        JPanel panelAksi = new JPanel(new FlowLayout());
        panelAksi.add(btnTambah);
        panelAksi.add(btnUbah);
        panelAksi.add(btnHapus);
        panelAksi.add(btnBersihkan);

        txtCari = new JTextField(15);
        btnCari = new JButton("Cari");
        btnSemua = new JButton("Tampilkan Semua");

        JPanel panelCari = new JPanel(new FlowLayout());
        panelCari.add(new JLabel("Cari NIM/Nama:"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        JPanel panelBawah = new JPanel(new GridLayout(2, 1));
        panelBawah.add(panelAksi);
        panelBawah.add(panelCari);
        add(panelBawah, BorderLayout.SOUTH);

        // Event Listeners
        btnSemua.addActionListener(e -> muatData());
        btnTambah.addActionListener(e -> tambah());
        btnBersihkan.addActionListener(e -> bersihkan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnCari.addActionListener(e -> cari());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });

        muatData();
    }

    private void muatData() {
        try {
            isiTabel(dao.ambilSemua());
        } catch (SQLException ex) {
            tampilkanKesalahan(ex);
        }
    }

    private void isiTabel(ArrayList<Mahasiswa> daftar) {
        model.setRowCount(0);
        for (Mahasiswa m : daftar) {
            model.addRow(new Object[]{
                    m.getNim(), m.getNama(), m.getProdi(), m.getIpk()
            });
        }
    }

    private Mahasiswa bacaForm() {
        String nim = txtNim.getText().trim();
        String nama = txtNama.getText().trim();

        if (nim.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "NIM dan nama wajib diisi",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (nim.length() > 10) {
            JOptionPane.showMessageDialog(this,
                    "NIM maksimal 10 karakter",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        double ipk;
        try {
            ipk = Double.parseDouble(txtIpk.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "IPK harus berupa angka",
                    "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (ipk < 0 || ipk > 4) {
            JOptionPane.showMessageDialog(this,
                    "IPK harus antara 0.0 dan 4.0",
                    "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        String prodi = (String) cmbProdi.getSelectedItem();
        return new Mahasiswa(nim, nama, prodi, ipk);
    }

    private void tambah() {
        Mahasiswa m = bacaForm();
        if (m == null) return;

        try {
            dao.tambah(m);
            muatData();
            bersihkan();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "NIM sudah terdaftar",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanKesalahan(ex);
        }
    }

    private void isiFormDariBaris() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) return;

        txtNim.setText(model.getValueAt(baris, 0).toString());
        txtNama.setText(model.getValueAt(baris, 1).toString());
        cmbProdi.setSelectedItem(model.getValueAt(baris, 2));
        txtIpk.setText(model.getValueAt(baris, 3).toString());
        txtNim.setEditable(false);
    }

    private void ubah() {
        if (tabel.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih baris yang akan diubah dahulu");
            return;
        }
        Mahasiswa m = bacaForm();
        if (m == null) return;

        try {
            int jumlah = dao.ubah(m);
            if (jumlah == 0) {
                JOptionPane.showMessageDialog(this,
                        "Data tidak ditemukan di database",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
            muatData();
            bersihkan();
        } catch (SQLException ex) {
            tampilkanKesalahan(ex);
        }
    }

    private void hapus() {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih baris yang akan dihapus dahulu");
            return;
        }
        String nim = model.getValueAt(baris, 0).toString();
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus data mahasiswa " + nim + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (pilihan != JOptionPane.YES_OPTION) return;

        try {
            int jumlah = dao.hapus(nim);
            if (jumlah == 0) {
                JOptionPane.showMessageDialog(this,
                        "Data tidak ditemukan di database",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
            muatData();
            bersihkan();
        } catch (SQLException ex) {
            tampilkanKesalahan(ex);
        }
    }

    private void cari() {
        String kataKunci = txtCari.getText().trim();
        if (kataKunci.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Kata kunci tidak boleh kosong");
            return;
        }
        try {
            ArrayList<Mahasiswa> hasil = dao.cari(kataKunci);
            isiTabel(hasil);
            if (hasil.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Data tidak ditemukan");
            }
        } catch (SQLException ex) {
            tampilkanKesalahan(ex);
        }
    }

    private void bersihkan() {
        txtNim.setText("");
        txtNama.setText("");
        cmbProdi.setSelectedIndex(0);
        txtIpk.setText("");
        txtNim.setEditable(true);
        tabel.clearSelection();
        txtNim.requestFocus();
    }

    private void tampilkanKesalahan(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Kesalahan database: " + ex.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}