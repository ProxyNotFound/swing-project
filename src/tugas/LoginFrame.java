package tugas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;

public class LoginFrame extends JFrame {
    private static final Color NAVY = new Color(15, 42, 85);
    private static final Color BLUE = new Color(37, 99, 235);
    private final PetugasDAO petugasDao = new PetugasDAO();
    private final PengunjungDAO pengunjungDao = new PengunjungDAO();
    private final JComboBox<String> cmbPeran = new JComboBox<>(
            new String[]{"Pengunjung", "Petugas", "Admin"});
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblStatus = new JLabel(" ");
    private int percobaan;

    public LoginFrame() {
        setTitle("SmartPerpustakaan | Masuk");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 540));
        setSize(940, 600);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        add(buatPanelBrand());
        add(buatPanelLogin());
    }

    private JPanel buatPanelBrand() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, NAVY, getWidth(), getHeight(),
                        new Color(37, 99, 235)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panel.setBorder(new EmptyBorder(35, 38, 35, 38));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel(new BookIcon());
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(Box.createVerticalGlue());
        panel.add(logo);
        panel.add(Box.createVerticalStrut(24));
        JLabel brand = new JLabel("SmartPerpustakaan");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 29));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(brand);
        panel.add(Box.createVerticalStrut(12));
        JLabel tagline = new JLabel("<html>Temukan bacaan favoritmu.<br>Pinjam lebih mudah, baca lebih jauh.</html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tagline.setForeground(new Color(219, 234, 254));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(tagline);
        panel.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("BUKU  •  MAJALAH  •  PENGETAHUAN");
        footer.setFont(new Font("Segoe UI", Font.BOLD, 10));
        footer.setForeground(new Color(191, 219, 254));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(footer);
        return panel;
    }

    private JPanel buatPanelLogin() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(34, 38, 34, 38));

        JLabel title = new JLabel("Selamat datang");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(new Color(15, 23, 42));
        JLabel subtitle = new JLabel("Masuk untuk melanjutkan ke perpustakaan");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(100, 116, 139));
        form.add(title);
        form.add(Box.createVerticalStrut(7));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(26));
        form.add(label("Masuk sebagai"));
        cmbPeran.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbPeran.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        form.add(cmbPeran);
        form.add(Box.createVerticalStrut(15));
        form.add(label("Username"));
        styleField(txtUsername);
        form.add(txtUsername);
        form.add(Box.createVerticalStrut(15));
        form.add(label("Password"));
        styleField(txtPassword);
        form.add(txtPassword);
        form.add(Box.createVerticalStrut(6));
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(new Color(185, 28, 28));
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblStatus);
        form.add(Box.createVerticalStrut(8));

        JButton masuk = new JButton("Masuk ke perpustakaan");
        masuk.setFont(new Font("Segoe UI", Font.BOLD, 14));
        masuk.setBackground(BLUE);
        masuk.setForeground(Color.WHITE);
        masuk.setFocusPainted(false);
        masuk.setBorder(new EmptyBorder(12, 14, 12, 14));
        masuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        masuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        masuk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        masuk.addActionListener(e -> login());
        form.add(masuk);
        form.add(Box.createVerticalStrut(17));
        JPanel daftarPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        daftarPanel.setOpaque(false);
        JLabel belum = new JLabel("Belum punya akun pengunjung?");
        belum.setForeground(new Color(100, 116, 139));
        JButton daftar = new JButton("Daftar");
        daftar.setForeground(BLUE);
        daftar.setBorderPainted(false);
        daftar.setContentAreaFilled(false);
        daftar.setFocusPainted(false);
        daftar.addActionListener(e -> daftarPengunjung());
        daftarPanel.add(belum);
        daftarPanel.add(daftar);
        daftarPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(daftarPanel);
        JButton setupAdmin = new JButton("Setup Admin Pertama");
        setupAdmin.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        setupAdmin.setForeground(new Color(100, 116, 139));
        setupAdmin.setBorderPainted(false);
        setupAdmin.setContentAreaFilled(false);
        setupAdmin.setFocusPainted(false);
        setupAdmin.setAlignmentX(Component.CENTER_ALIGNMENT);
        setupAdmin.addActionListener(e -> daftarAdminPertama());
        form.add(Box.createVerticalStrut(8));
        form.add(setupAdmin);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 20, 0, 20);
        panel.add(form, gbc);
        getRootPane().setDefaultButton(masuk);
        return panel;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(51, 65, 85));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(0, 0, 7, 0));
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(9, 11, 9, 11)));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void login() {
        String username = txtUsername.getText().trim();
        char[] password = txtPassword.getPassword();
        try {
            if (username.isEmpty() || password.length == 0) {
                lblStatus.setText("Username dan password wajib diisi.");
                return;
            }
            DatabaseSetup.initialize();
            String role = String.valueOf(cmbPeran.getSelectedItem()).toLowerCase();
            Petugas pengguna = "pengunjung".equals(role)
                    ? pengunjungDao.login(username, new String(password))
                    : petugasDao.login(username, new String(password), role);
            if (pengguna == null) {
                percobaan++;
                lblStatus.setText("Akun tidak cocok (" + percobaan + "/3). Periksa kembali data masuk.");
                txtPassword.setText("");
                if (percobaan >= 3) {
                    JOptionPane.showMessageDialog(this, "Terlalu banyak percobaan masuk.",
                            "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
                    dispose();
                    return;
                }
                return;
            }
            new UtamaFrame(pengguna).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat menghubungkan ke database.\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, ' ');
        }
    }

    private void daftarPengunjung() {
        JTextField nama = new JTextField();
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Nama lengkap"));
        form.add(nama);
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(new JLabel("Password (minimal 6 karakter)"));
        form.add(password);
        int hasil = JOptionPane.showConfirmDialog(this, form, "Daftar Akun Pengunjung",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        char[] sandi = password.getPassword();
        try {
            if (hasil != JOptionPane.OK_OPTION) return;
            String namaValue = nama.getText().trim();
            String usernameValue = username.getText().trim();
            if (namaValue.isEmpty() || usernameValue.isEmpty() || sandi.length < 6) {
                JOptionPane.showMessageDialog(this, "Nama dan username wajib diisi; password minimal 6 karakter.",
                        "Data Belum Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            DatabaseSetup.initialize();
            pengunjungDao.daftar(usernameValue, new String(sandi), namaValue);
            cmbPeran.setSelectedItem("Pengunjung");
            txtUsername.setText(usernameValue);
            txtPassword.requestFocusInWindow();
            JOptionPane.showMessageDialog(this, "Akun berhasil dibuat. Silakan masuk.",
                    "Pendaftaran Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Pendaftaran gagal. Username mungkin sudah digunakan.\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(sandi, ' ');
        }
    }

    private void daftarAdminPertama() {
        JTextField nama = new JTextField();
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Nama administrator"));
        form.add(nama);
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(new JLabel("Password (minimal 6 karakter)"));
        form.add(password);
        int hasil = JOptionPane.showConfirmDialog(this, form, "Setup Admin Pertama",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        char[] sandi = password.getPassword();
        try {
            if (hasil != JOptionPane.OK_OPTION) return;
            String namaValue = nama.getText().trim();
            String usernameValue = username.getText().trim();
            if (namaValue.isEmpty() || usernameValue.isEmpty() || sandi.length < 6) {
                JOptionPane.showMessageDialog(this, "Nama dan username wajib diisi; password minimal 6 karakter.",
                        "Data Belum Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            DatabaseSetup.initialize();
            if (petugasDao.jumlahAkun() != 0) {
                JOptionPane.showMessageDialog(this, "Admin pertama sudah dibuat. Hubungi admin yang ada untuk akses.",
                        "Setup Tidak Tersedia", JOptionPane.WARNING_MESSAGE);
                return;
            }
            petugasDao.tambah(usernameValue, new String(sandi), namaValue, "admin");
            cmbPeran.setSelectedItem("Admin");
            txtUsername.setText(usernameValue);
            txtPassword.requestFocusInWindow();
            JOptionPane.showMessageDialog(this, "Akun admin pertama berhasil dibuat. Silakan masuk.",
                    "Setup Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Setup admin gagal:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(sandi, ' ');
        }
    }

    private static class BookIcon implements Icon {
        @Override public int getIconWidth() { return 64; }
        @Override public int getIconHeight() { return 64; }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(191, 219, 254));
            g.fillRoundRect(x, y, 64, 64, 18, 18);
            g.setColor(Color.WHITE);
            g.fillRoundRect(x + 13, y + 15, 17, 34, 4, 4);
            g.fillRoundRect(x + 33, y + 15, 18, 34, 4, 4);
            g.setColor(BLUE);
            g.setStroke(new BasicStroke(2));
            g.drawLine(x + 32, y + 17, x + 32, y + 47);
            g.drawLine(x + 17, y + 23, x + 26, y + 23);
            g.drawLine(x + 38, y + 23, x + 47, y + 23);
            g.dispose();
        }
    }
}
