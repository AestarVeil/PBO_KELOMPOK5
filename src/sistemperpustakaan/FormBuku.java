package sistemperpustakaan;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class FormBuku extends JFrame {

    Connection conn;
    int selectedId = -1;

    static final Color PRIMARY   = FormMenu.PRIMARY;
    static final Color BG        = FormMenu.BG;
    static final Color WHITE     = FormMenu.WHITE;
    static final Color TEXT_DARK = FormMenu.TEXT_DARK;
    static final Color TEXT_GRAY = FormMenu.TEXT_GRAY;

    JTextField txtJudul, txtPengarang, txtISBN, txtKategori;
    JTable tblBuku;
    JButton btnTambah, btnEdit, btnHapus, btnKembali;

    public FormBuku() {
        initUI();
        conn = Koneksi.getKoneksi();
        tampilkanData();
        setLocationRelativeTo(null);
    }

    void initUI() {
        setTitle("Data Buku");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);

        // ===== HEADER =====
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        JLabel title = new JLabel("Manajemen Data Buku");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(WHITE);
        header.add(title);

        // ===== FORM INPUT =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtJudul    = buatTextField();
        txtPengarang= buatTextField();
        txtISBN     = buatTextField();
        txtKategori = buatTextField();

        String[] labels = {"Judul Buku", "Pengarang", "ISBN", "Kategori"};
        JTextField[] fields = {txtJudul, txtPengarang, txtISBN, txtKategori};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lbl.setForeground(TEXT_DARK);
            lbl.setPreferredSize(new Dimension(100, 30));
            formPanel.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            formPanel.add(fields[i], gbc);
        }

        // Tombol
        btnTambah = buatBtn("Tambah", PRIMARY, WHITE);
        btnEdit   = buatBtn("Edit", new Color(16,185,129), WHITE);
        btnHapus  = buatBtn("Hapus", new Color(239,68,68), WHITE);
        btnKembali= buatBtn("← Kembali", WHITE, PRIMARY);
        btnKembali.setBorder(BorderFactory.createLineBorder(PRIMARY, 1));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(WHITE);
        btnRow.add(btnTambah); btnRow.add(btnEdit);
        btnRow.add(btnHapus); btnRow.add(btnKembali);

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2; gbc.weightx = 1;
        gbc.insets = new Insets(14, 6, 0, 6);
        formPanel.add(btnRow, gbc);

        // ===== TABEL =====
        tblBuku = new JTable();
        tblBuku.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblBuku.setRowHeight(32);
        tblBuku.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblBuku.getTableHeader().setBackground(new Color(240, 244, 255));
        tblBuku.setGridColor(new Color(230, 235, 245));
        tblBuku.setSelectionBackground(new Color(219, 234, 254));
        tblBuku.setSelectionForeground(TEXT_DARK);

        JScrollPane scroll = new JScrollPane(tblBuku);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 0, 0, 0),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        JLabel tblTitle = new JLabel("  Daftar Buku");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblTitle.setForeground(TEXT_DARK);
        tblTitle.setBorder(BorderFactory.createEmptyBorder(12, 20, 8, 0));
        tblTitle.setBackground(new Color(248, 250, 255));
        tblTitle.setOpaque(true);

        tablePanel.add(tblTitle, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);

JPanel contentPanel = new JPanel(new BorderLayout());
contentPanel.add(formPanel, BorderLayout.NORTH);
contentPanel.add(tablePanel, BorderLayout.CENTER);

JScrollPane mainScroll = new JScrollPane(contentPanel);
mainScroll.setBorder(BorderFactory.createEmptyBorder());
mainScroll.getVerticalScrollBar().setUnitIncrement(16);

root.add(mainScroll, BorderLayout.CENTER);

setContentPane(root);
setPreferredSize(new Dimension(720, 600));
pack();

        // Events
        btnTambah.addActionListener(e -> aksiTambah());
        btnEdit.addActionListener(e -> aksiEdit());
        btnHapus.addActionListener(e -> aksiHapus());
        btnKembali.addActionListener(e -> { new FormMenu().setVisible(true); dispose(); });

        tblBuku.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tblBuku.getSelectedRow();
                if (row >= 0) {
                    selectedId = Integer.parseInt(tblBuku.getValueAt(row, 0).toString());
                    txtJudul.setText(tblBuku.getValueAt(row, 1).toString());
                    txtPengarang.setText(tblBuku.getValueAt(row, 2).toString());
                    txtISBN.setText(tblBuku.getValueAt(row, 3).toString());
                    txtKategori.setText(tblBuku.getValueAt(row, 4).toString());
                }
            }
        });
    }

    JTextField buatTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 210, 230), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setPreferredSize(new Dimension(320, 34));
        return tf;
    }

    JButton buatBtn(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 34));
        return btn;
    }

    void tampilkanData() {
        try {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID","Judul","Pengarang","ISBN","Kategori","Status"}, 0
            ) { @Override public boolean isCellEditable(int r, int c) { return false; } };
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM buku");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_buku"), rs.getString("judul"),
                    rs.getString("pengarang"), rs.getString("isbn"),
                    rs.getString("kategori"), rs.getString("status")
                });
            }
            tblBuku.setModel(model);
            tblBuku.getColumnModel().getColumn(0).setPreferredWidth(40);
            tblBuku.getColumnModel().getColumn(5).setPreferredWidth(80);

            // Warna status
            tblBuku.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                    Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                    setHorizontalAlignment(CENTER);
                    if (!sel) {
                        String val = v != null ? v.toString() : "";
                        if (val.equals("Tersedia")) { setBackground(new Color(209,250,229)); setForeground(new Color(6,95,70)); }
                        else { setBackground(new Color(254,226,226)); setForeground(new Color(153,27,27)); }
                    }
                    return comp;
                }
            });
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    void clearForm() { txtJudul.setText(""); txtPengarang.setText(""); txtISBN.setText(""); txtKategori.setText(""); selectedId = -1; }

    void aksiTambah() {
        String j=txtJudul.getText().trim(), p=txtPengarang.getText().trim(), i=txtISBN.getText().trim(), k=txtKategori.getText().trim();
        if (j.isEmpty()||p.isEmpty()||i.isEmpty()||k.isEmpty()) { JOptionPane.showMessageDialog(null,"Semua field harus diisi!"); return; }
        try {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO buku (judul,pengarang,isbn,kategori,status) VALUES (?,?,?,?,'Tersedia')");
            ps.setString(1,j); ps.setString(2,p); ps.setString(3,i); ps.setString(4,k);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null,"Buku berhasil ditambahkan!");
            clearForm(); tampilkanData();
        } catch (Exception e) { JOptionPane.showMessageDialog(null,"Error: "+e.getMessage()); }
    }

    void aksiEdit() {
        if (selectedId==-1) { JOptionPane.showMessageDialog(null,"Pilih buku terlebih dahulu!"); return; }
        String j=txtJudul.getText().trim(), p=txtPengarang.getText().trim(), i=txtISBN.getText().trim(), k=txtKategori.getText().trim();
        if (j.isEmpty()||p.isEmpty()||i.isEmpty()||k.isEmpty()) { JOptionPane.showMessageDialog(null,"Semua field harus diisi!"); return; }
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE buku SET judul=?,pengarang=?,isbn=?,kategori=? WHERE id_buku=?");
            ps.setString(1,j); ps.setString(2,p); ps.setString(3,i); ps.setString(4,k); ps.setInt(5,selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null,"Buku berhasil diupdate!");
            clearForm(); tampilkanData();
        } catch (Exception e) { JOptionPane.showMessageDialog(null,"Error: "+e.getMessage()); }
    }

    void aksiHapus() {
        if (selectedId==-1) { JOptionPane.showMessageDialog(null,"Pilih buku terlebih dahulu!"); return; }
        if (JOptionPane.showConfirmDialog(null,"Yakin hapus buku ini?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM buku WHERE id_buku=?");
                ps.setInt(1,selectedId); ps.executeUpdate();
                JOptionPane.showMessageDialog(null,"Buku berhasil dihapus!");
                clearForm(); tampilkanData();
            } catch (Exception e) { JOptionPane.showMessageDialog(null,"Error: "+e.getMessage()); }
        }
    }
}
