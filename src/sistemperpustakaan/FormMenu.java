package sistemperpustakaan;

import java.awt.*;

public class FormMenu extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
        java.util.logging.Logger.getLogger(FormMenu.class.getName());

    // Warna tema
    static final Color PRIMARY   = new Color(37, 99, 235);   // biru
    static final Color BG        = new Color(245, 247, 250); // abu muda
    static final Color WHITE     = Color.WHITE;
    static final Color TEXT_DARK = new Color(30, 30, 60);
    static final Color TEXT_GRAY = new Color(100, 110, 130);

    public FormMenu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    static javax.swing.JButton buatTombol(String teks) {
        javax.swing.JButton btn = new javax.swing.JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(PRIMARY);
        btn.setForeground(WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(260, 44));
        btn.setMaximumSize(new Dimension(260, 44));
        return btn;
    }

    static javax.swing.JButton buatTombolOutline(String teks) {
        javax.swing.JButton btn = new javax.swing.JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(WHITE);
        btn.setForeground(PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(javax.swing.BorderFactory.createLineBorder(PRIMARY, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    static javax.swing.JTextField buatField() {
        javax.swing.JTextField tf = new javax.swing.JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new Color(200, 210, 230), 1),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setPreferredSize(new Dimension(280, 36));
        return tf;
    }

    static javax.swing.JLabel buatLabel(String teks) {
        javax.swing.JLabel lbl = new javax.swing.JLabel(teks);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistem Perpustakaan");
        setResizable(true);

        // Panel utama
        javax.swing.JPanel mainPanel = new javax.swing.JPanel();
        mainPanel.setBackground(BG);
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(40, 50, 40, 50));

        // Header
        javax.swing.JPanel headerPanel = new javax.swing.JPanel(new BorderLayout());
        headerPanel.setBackground(BG);

        javax.swing.JLabel lblTitle = new javax.swing.JLabel("Sistem Perpustakaan");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(TEXT_DARK);

        javax.swing.JLabel lblSub = new javax.swing.JLabel("Kelola buku, anggota, dan peminjaman");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(TEXT_GRAY);

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSub, BorderLayout.CENTER);
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 30, 0));

        // Tombol-tombol
        javax.swing.JPanel btnPanel = new javax.swing.JPanel();
        btnPanel.setBackground(BG);
        btnPanel.setLayout(new javax.swing.BoxLayout(btnPanel, javax.swing.BoxLayout.Y_AXIS));

        String[][] menus = {
            {"Data Buku", "Kelola koleksi buku perpustakaan"},
            {"Data Anggota", "Kelola data anggota terdaftar"},
            {"Peminjaman", "Catat peminjaman & pengembalian"},
            {"Laporan", "Lihat riwayat & statistik"}
        };

        for (int i = 0; i < menus.length; i++) {
            final int idx = i;
            javax.swing.JPanel card = new javax.swing.JPanel(new BorderLayout(10, 0));
            card.setBackground(WHITE);
            card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20)
            ));
            card.setMaximumSize(new Dimension(340, 64));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            javax.swing.JLabel lblMenu = new javax.swing.JLabel(menus[i][0]);
            lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblMenu.setForeground(TEXT_DARK);

            javax.swing.JLabel lblDesc = new javax.swing.JLabel(menus[i][1]);
            lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblDesc.setForeground(TEXT_GRAY);

            javax.swing.JPanel textPanel = new javax.swing.JPanel(new GridLayout(2, 1));
            textPanel.setBackground(WHITE);
            textPanel.add(lblMenu);
            textPanel.add(lblDesc);

            javax.swing.JLabel arrow = new javax.swing.JLabel("›");
            arrow.setFont(new Font("Segoe UI", Font.BOLD, 20));
            arrow.setForeground(PRIMARY);

            card.add(textPanel, BorderLayout.CENTER);
            card.add(arrow, BorderLayout.EAST);

            card.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) { bukaForm(idx); }
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { card.setBackground(new Color(237, 242, 255)); textPanel.setBackground(new Color(237, 242, 255)); }
                @Override public void mouseExited(java.awt.event.MouseEvent e)  { card.setBackground(WHITE); textPanel.setBackground(WHITE); }
            });

            btnPanel.add(card);
            btnPanel.add(javax.swing.Box.createVerticalStrut(10));
        }

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(btnPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        setPreferredSize(new Dimension(420, 480));
        pack();
    }

    void bukaForm(int idx) {
        switch (idx) {
            case 0: new FormBuku().setVisible(true); break;
            case 1: new FormAnggota().setVisible(true); break;
            case 2: new FormPeminjaman().setVisible(true); break;
            case 3: new FormLaporan().setVisible(true); break;
        }
        this.dispose();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FormMenu().setVisible(true));
    }
}
