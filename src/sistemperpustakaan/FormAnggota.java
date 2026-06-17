package sistemperpustakaan;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormAnggota extends JFrame {

    Connection conn;
    int selectedId = -1;

    JTextField txtNama, txtNoAnggota, txtKontak;
    JTable tblAnggota;

    public FormAnggota() {
        initUI();
        conn = Koneksi.getKoneksi();
        tampilkanData();
        setLocationRelativeTo(null);
    }

    void initUI() {
        setTitle("Data Anggota");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(FormMenu.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(FormMenu.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        JLabel title = new JLabel("Manajemen Data Anggota");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(FormMenu.WHITE);
        header.add(title);

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(FormMenu.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNama      = buatTextField();
        txtNoAnggota = buatTextField();
        txtKontak    = buatTextField();

        String[] labels = {"Nama Lengkap", "No. Anggota", "Kontak / HP"};
        JTextField[] fields = {txtNama, txtNoAnggota, txtKontak};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx=0; gbc.gridy=i; gbc.weightx=0;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lbl.setForeground(FormMenu.TEXT_DARK);
            lbl.setPreferredSize(new Dimension(110, 30));
            formPanel.add(lbl, gbc);
            gbc.gridx=1; gbc.weightx=1;
            formPanel.add(fields[i], gbc);
        }

        JButton btnTambah = buatBtn("Tambah", FormMenu.PRIMARY, FormMenu.WHITE);
        JButton btnEdit   = buatBtn("Edit", new Color(16,185,129), FormMenu.WHITE);
        JButton btnHapus  = buatBtn("Hapus", new Color(239,68,68), FormMenu.WHITE);
        JButton btnKembali= buatBtn("← Kembali", FormMenu.WHITE, FormMenu.PRIMARY);
        btnKembali.setBorder(BorderFactory.createLineBorder(FormMenu.PRIMARY, 1));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(FormMenu.WHITE);
        btnRow.add(btnTambah); btnRow.add(btnEdit); btnRow.add(btnHapus); btnRow.add(btnKembali);

        gbc.gridx=0; gbc.gridy=labels.length; gbc.gridwidth=2; gbc.insets=new Insets(14,6,0,6);
        formPanel.add(btnRow, gbc);

        // Tabel
        tblAnggota = new JTable();
        tblAnggota.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblAnggota.setRowHeight(32);
        tblAnggota.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblAnggota.getTableHeader().setBackground(new Color(240,244,255));
        tblAnggota.setGridColor(new Color(230,235,245));
        tblAnggota.setSelectionBackground(new Color(219,234,254));

        JScrollPane scroll = new JScrollPane(tblAnggota);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JLabel tblTitle = new JLabel("  Daftar Anggota");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblTitle.setForeground(FormMenu.TEXT_DARK);
        tblTitle.setBorder(BorderFactory.createEmptyBorder(12, 20, 8, 0));
        tblTitle.setBackground(new Color(248,250,255));
        tblTitle.setOpaque(true);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(FormMenu.WHITE);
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
setPreferredSize(new Dimension(660, 560));
pack();

        btnTambah.addActionListener(e -> aksiTambah());
        btnEdit.addActionListener(e -> aksiEdit());
        btnHapus.addActionListener(e -> aksiHapus());
        btnKembali.addActionListener(e -> { new FormMenu().setVisible(true); dispose(); });

        tblAnggota.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tblAnggota.getSelectedRow();
                if (row >= 0) {
                    selectedId = Integer.parseInt(tblAnggota.getValueAt(row,0).toString());
                    txtNama.setText(tblAnggota.getValueAt(row,1).toString());
                    txtNoAnggota.setText(tblAnggota.getValueAt(row,2).toString());
                    txtKontak.setText(tblAnggota.getValueAt(row,3).toString());
                }
            }
        });
    }

    JTextField buatTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,210,230),1),
            BorderFactory.createEmptyBorder(6,10,6,10)));
        tf.setPreferredSize(new Dimension(300, 34));
        return tf;
    }

    JButton buatBtn(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg); btn.setForeground(fg);
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 34));
        return btn;
    }

    void tampilkanData() {
        try {
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID","Nama","No. Anggota","Kontak"},0
            ) { @Override public boolean isCellEditable(int r,int c){return false;} };
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM anggota");
            while (rs.next())
                model.addRow(new Object[]{rs.getString("id_anggota"),rs.getString("nama"),rs.getString("no_anggota"),rs.getString("kontak")});
            tblAnggota.setModel(model);
        } catch (Exception e) { JOptionPane.showMessageDialog(null,"Error: "+e.getMessage()); }
    }

    void clearForm() { txtNama.setText(""); txtNoAnggota.setText(""); txtKontak.setText(""); selectedId=-1; }

    void aksiTambah() {
        String n=txtNama.getText().trim(), no=txtNoAnggota.getText().trim(), k=txtKontak.getText().trim();
        if(n.isEmpty()||no.isEmpty()||k.isEmpty()){JOptionPane.showMessageDialog(null,"Semua field harus diisi!");return;}
        try {
            PreparedStatement ps=conn.prepareStatement("INSERT INTO anggota(nama,no_anggota,kontak) VALUES(?,?,?)");
            ps.setString(1,n);ps.setString(2,no);ps.setString(3,k);ps.executeUpdate();
            JOptionPane.showMessageDialog(null,"Anggota berhasil ditambahkan!");clearForm();tampilkanData();
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }

    void aksiEdit() {
        if(selectedId==-1){JOptionPane.showMessageDialog(null,"Pilih anggota terlebih dahulu!");return;}
        String n=txtNama.getText().trim(), no=txtNoAnggota.getText().trim(), k=txtKontak.getText().trim();
        if(n.isEmpty()||no.isEmpty()||k.isEmpty()){JOptionPane.showMessageDialog(null,"Semua field harus diisi!");return;}
        try {
            PreparedStatement ps=conn.prepareStatement("UPDATE anggota SET nama=?,no_anggota=?,kontak=? WHERE id_anggota=?");
            ps.setString(1,n);ps.setString(2,no);ps.setString(3,k);ps.setInt(4,selectedId);ps.executeUpdate();
            JOptionPane.showMessageDialog(null,"Data berhasil diupdate!");clearForm();tampilkanData();
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }

    void aksiHapus() {
        if(selectedId==-1){JOptionPane.showMessageDialog(null,"Pilih anggota terlebih dahulu!");return;}
        if(JOptionPane.showConfirmDialog(null,"Yakin hapus anggota ini?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try {
                PreparedStatement ps=conn.prepareStatement("DELETE FROM anggota WHERE id_anggota=?");
                ps.setInt(1,selectedId);ps.executeUpdate();
                JOptionPane.showMessageDialog(null,"Anggota berhasil dihapus!");clearForm();tampilkanData();
            } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
        }
    }
}
