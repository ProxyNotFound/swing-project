package tugas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.sql.SQLException;

public class UtamaFrame extends JFrame {
    private static final Color NAVY = new Color(15, 42, 85);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color CYAN = new Color(103, 232, 249);
    private static final Color CANVAS = new Color(241, 245, 249);
    private final Petugas pengguna;
    private final JPanel konten = new JPanel(new CardLayout());
    private final JPanel beranda = new JPanel(new BorderLayout(0, 20));
    private PerpustakaanFrame katalog;
    private PeminjamanPanel peminjaman;
    private final JButton menuBeranda = new JButton("  Beranda");
    private final JButton menuKatalog = new JButton("  Katalog");
    private final JButton menuPeminjaman = new JButton("  Transaksi");
    private final JButton menuAdmin = new JButton("  Kelola Petugas");

    public UtamaFrame(Petugas pengguna) {
        this.pengguna = pengguna;
        setTitle("SmartPerpustakaan");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CANVAS);
        add(buatSidebar(), BorderLayout.WEST);
        add(buatAreaKonten(), BorderLayout.CENTER);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { logout(); }
        });
        tampilkan("beranda", menuBeranda);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(NAVY);
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("▰  SmartPerpustakaan");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("PUSAT LITERASI DIGITAL");
        sub.setFont(new Font("Segoe UI", Font.BOLD, 9));
        sub.setForeground(new Color(147, 197, 253));
        sub.setBorder(new EmptyBorder(7, 2, 0, 0));
        brand.add(logo);
        brand.add(sub);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(38, 0, 0, 0));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        aturMenu(menuBeranda);
        aturMenu(menuKatalog);
        aturMenu(menuPeminjaman);
        menuBeranda.addActionListener(e -> tampilkan("beranda", menuBeranda));
        menuKatalog.addActionListener(e -> tampilkan("katalog", menuKatalog));
        menuPeminjaman.addActionListener(e -> tampilkan("transaksi", menuPeminjaman));
        menu.add(menuBeranda);
        menu.add(Box.createVerticalStrut(8));
        menu.add(menuKatalog);
        menu.add(Box.createVerticalStrut(8));
        menu.add(menuPeminjaman);
        if (pengguna.isAdmin()) {
            aturMenu(menuAdmin);
            menuAdmin.addActionListener(e ->
                    new DialogKelolaPetugas(this, new PetugasDAO(), pengguna).setVisible(true));
            menu.add(Box.createVerticalStrut(8));
            menu.add(menuAdmin);
        }
        sidebar.add(menu, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        JLabel identitas = new JLabel("<html><b>" + html(pengguna.getNamaLengkap())
                + "</b><br><span style='color:#bfdbfe'>" + html(pengguna.getPeran()) + "</span></html>");
        identitas.setForeground(Color.WHITE);
        identitas.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton keluar = new JButton("Keluar Akun");
        keluar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        keluar.setForeground(Color.WHITE);
        keluar.setBackground(new Color(30, 64, 120));
        keluar.setBorder(new EmptyBorder(10, 12, 10, 12));
        keluar.setFocusPainted(false);
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.addActionListener(e -> logout());
        footer.add(identitas);
        footer.add(Box.createVerticalStrut(14));
        if (!"pengunjung".equalsIgnoreCase(pengguna.getPeran())) {
            JButton sandi = new JButton("Ganti Password");
            sandi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            sandi.setForeground(new Color(219, 234, 254));
            sandi.setBorderPainted(false);
            sandi.setContentAreaFilled(false);
            sandi.setAlignmentX(Component.LEFT_ALIGNMENT);
            sandi.addActionListener(e ->
                    new DialogGantiPassword(this, new PetugasDAO(), pengguna).setVisible(true));
            footer.add(sandi);
            footer.add(Box.createVerticalStrut(7));
        }
        footer.add(keluar);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buatAreaKonten() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(CANVAS);
        area.add(buatTopbar(), BorderLayout.NORTH);
        konten.setBackground(CANVAS);
        konten.add(beranda, "beranda");
        katalog = new PerpustakaanFrame(pengguna);
        peminjaman = new PeminjamanPanel(pengguna);
        konten.add(katalog, "katalog");
        konten.add(peminjaman, "transaksi");
        area.add(konten, BorderLayout.CENTER);
        return area;
    }

    private JPanel buatTopbar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(17, 26, 17, 26));
        JLabel title = new JLabel("Ruang baca yang lebih cerdas");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(NAVY);
        JLabel role = new JLabel("AKUN " + pengguna.getPeran().toUpperCase());
        role.setFont(new Font("Segoe UI", Font.BOLD, 11));
        role.setForeground(BLUE);
        top.add(title, BorderLayout.WEST);
        top.add(role, BorderLayout.EAST);
        return top;
    }

    private void buatBeranda() {
        beranda.setBackground(CANVAS);
        beranda.setBorder(new EmptyBorder(28, 30, 30, 30));
        JPanel isi = new JPanel(new BorderLayout(0, 24));
        isi.setOpaque(false);
        JPanel salam = new JPanel();
        salam.setOpaque(false);
        salam.setLayout(new BoxLayout(salam, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Halo, " + html(pengguna.getNamaLengkap()) + "!");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 27));
        judul.setForeground(NAVY);
        JLabel pengantar = new JLabel("Temukan wawasan baru di perpustakaan digital Anda.");
        pengantar.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        pengantar.setForeground(new Color(100, 116, 139));
        salam.add(judul);
        salam.add(Box.createVerticalStrut(7));
        salam.add(pengantar);
        isi.add(salam, BorderLayout.NORTH);

        JPanel highlight = buatHero();
        isi.add(highlight, BorderLayout.CENTER);

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 14));
        cards.setOpaque(false);
        String totalKoleksi = "-";
        String totalBuku = "-";
        String aktif = "-";
        String totalPinjaman = "-";
        try {
            ListStats stats = hitungStatistik();
            totalKoleksi = String.valueOf(stats.total);
            totalBuku = String.valueOf(stats.buku);
            aktif = String.valueOf(stats.aktif);
            totalPinjaman = String.valueOf(stats.totalPinjaman);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Statistik tidak dapat dimuat:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
        cards.add(kartu("SELURUH KOLEKSI", totalKoleksi, "Buku dan majalah"));
        cards.add(kartu("BUKU", totalBuku, "Koleksi buku tersedia"));
        cards.add(kartu("PINJAMAN AKTIF", aktif, "Peminjaman berjalan"));
        cards.add(kartu("TOTAL PEMINJAMAN", totalPinjaman, "Sepanjang waktu"));
        isi.add(cards, BorderLayout.SOUTH);
        beranda.add(isi, BorderLayout.CENTER);
    }

    private JPanel buatHero() {
        JPanel hero = new JPanel(new BorderLayout(24, 0)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(15, 42, 85),
                        getWidth(), getHeight(), new Color(37, 99, 235)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g.setColor(new Color(255, 255, 255, 18));
                g.fillOval(getWidth() - 230, -115, 310, 310);
                g.fillOval(getWidth() - 165, getHeight() - 105, 220, 220);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        hero.setOpaque(false);
        hero.setBorder(new EmptyBorder(28, 32, 28, 28));

        JPanel copyArea = new JPanel();
        copyArea.setOpaque(false);
        copyArea.setLayout(new BoxLayout(copyArea, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("SMART IT LIBRARY  /  DIGITAL KNOWLEDGE HUB");
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 10));
        eyebrow.setForeground(CYAN);
        JLabel headline = new JLabel("<html>Pengetahuan ada<br>di ujung jari Anda.</html>");
        headline.setFont(new Font("Segoe UI", Font.BOLD, 25));
        headline.setForeground(Color.WHITE);
        JLabel description = new JLabel("<html>Jelajahi koleksi pilihan, temukan inspirasi baru,<br>"
                + "dan pinjam dengan mudah.</html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(new Color(219, 234, 254));
        JButton bukaKatalog = new JButton("Jelajahi Katalog  →");
        bukaKatalog.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bukaKatalog.setBackground(Color.WHITE);
        bukaKatalog.setForeground(NAVY);
        bukaKatalog.setFocusPainted(false);
        bukaKatalog.setBorder(new EmptyBorder(11, 16, 11, 16));
        bukaKatalog.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bukaKatalog.setAlignmentX(Component.LEFT_ALIGNMENT);
        bukaKatalog.addActionListener(e -> tampilkan("katalog", menuKatalog));
        copyArea.add(eyebrow);
        copyArea.add(Box.createVerticalStrut(16));
        copyArea.add(headline);
        copyArea.add(Box.createVerticalStrut(10));
        copyArea.add(description);
        copyArea.add(Box.createVerticalStrut(18));
        copyArea.add(bukaKatalog);
        hero.add(copyArea, BorderLayout.CENTER);
        hero.add(new IlustrasiBukuTeknologi(), BorderLayout.EAST);
        return hero;
    }

    private static class IlustrasiBukuTeknologi extends JPanel {
        IlustrasiBukuTeknologi() {
            setOpaque(false);
            setPreferredSize(new Dimension(190, 170));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            g.setColor(new Color(255, 255, 255, 30));
            g.fillRoundRect(18, 12, 154, 142, 24, 24);
            g.setColor(CYAN);
            g.drawOval(119, 26, 18, 18);
            g.fillOval(37, 36, 7, 7);
            g.fillOval(145, 116, 7, 7);
            g.drawLine(130, 45, 130, 60);
            g.drawLine(48, 39, 62, 39);

            Path2D.Float leftPage = new Path2D.Float();
            leftPage.moveTo(45, 69);
            leftPage.curveTo(64, 62, 81, 67, 94, 78);
            leftPage.lineTo(94, 127);
            leftPage.curveTo(78, 115, 61, 113, 45, 119);
            leftPage.closePath();
            Path2D.Float rightPage = new Path2D.Float();
            rightPage.moveTo(94, 78);
            rightPage.curveTo(108, 67, 124, 62, 143, 69);
            rightPage.lineTo(143, 119);
            rightPage.curveTo(127, 113, 110, 115, 94, 127);
            rightPage.closePath();
            g.setColor(new Color(219, 234, 254));
            g.fill(leftPage);
            g.setColor(Color.WHITE);
            g.fill(rightPage);
            g.setColor(new Color(59, 130, 246));
            g.draw(leftPage);
            g.draw(rightPage);
            g.drawLine(94, 78, 94, 127);
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(56, 83, 80, 79);
            g.drawLine(56, 94, 80, 91);
            g.drawLine(108, 79, 132, 83);
            g.drawLine(108, 91, 132, 94);
            g.dispose();
        }
    }

    private JPanel kartu(String label, String value, String caption) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(label);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 11));
        heading.setForeground(new Color(100, 116, 139));
        JLabel number = new JLabel(value);
        number.setFont(new Font("Segoe UI", Font.BOLD, 30));
        number.setForeground(BLUE);
        JLabel desc = new JLabel(caption);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(new Color(100, 116, 139));
        card.add(heading);
        card.add(Box.createVerticalStrut(10));
        card.add(number);
        card.add(Box.createVerticalStrut(5));
        card.add(desc);
        return card;
    }

    private ListStats hitungStatistik() throws SQLException {
        KoleksiDAO dao = new KoleksiDAO();
        int total = dao.hitungTotalKoleksi();
        int books = 0;
        for (Koleksi item : dao.ambilSemua()) if (item instanceof Buku) books++;
        int active = 0;
        for (Peminjaman pinjaman : new PeminjamanDAO().ambilSemua(pengguna)) {
            if ("Dipinjam".equalsIgnoreCase(pinjaman.getStatus())) active++;
        }
        int totalPinjaman = new PeminjamanDAO().hitungTotalPeminjaman();
        return new ListStats(total, books, active, totalPinjaman);
    }

    private void aturMenu(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(new Color(219, 234, 254));
        button.setBackground(NAVY);
        button.setBorder(new EmptyBorder(13, 12, 13, 12));
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void tampilkan(String kartu, JButton aktif) {
        if ("beranda".equals(kartu)) {
            beranda.removeAll();
            buatBeranda();
            beranda.revalidate();
            beranda.repaint();
        }
        if ("katalog".equals(kartu)) katalog.refresh();
        if ("transaksi".equals(kartu)) peminjaman.refresh();
        ((CardLayout) konten.getLayout()).show(konten, kartu);
        JButton[] semua = {menuBeranda, menuKatalog, menuPeminjaman, menuAdmin};
        for (JButton item : semua) {
            item.setForeground(item == aktif ? Color.WHITE : new Color(219, 234, 254));
            item.setBackground(item == aktif ? new Color(37, 78, 145) : NAVY);
        }
    }

    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Keluar dari akun " + pengguna.getUsername() + "?",
                "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private String html(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static class ListStats {
        final int total;
        final int buku;
        final int aktif;
        final int totalPinjaman;
        ListStats(int total, int buku, int aktif, int totalPinjaman) {
            this.total = total;
            this.buku = buku;
            this.aktif = aktif;
            this.totalPinjaman = totalPinjaman;
        }
    }
}
