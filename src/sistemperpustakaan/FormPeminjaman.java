package sistemperpustakaan;

import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class FormPeminjaman extends JFrame {

    Connection conn;
    int selectedPinjamId = -1;
    static final int DENDA_PER_HARI = 1000;

    JComboBox<String> cmbAnggota, cmbBuku;
    JTextField txtTglPinjam, txtTglKembali, txtTglAktual;
    JButton btnPinjam, btnKembalikanBuku, btnKembaliMenu;
    JTable tblPeminjaman;
    JLabel lblStatusPilih;

    public FormPeminjaman() {
        initUI();
        conn = Koneksi.getKoneksi();
        loadComboAnggota();
        loadComboBuku();
        txtTglPinjam.setText(LocalDate.now().toString());
        txtTglKembali.setText(LocalDate.now().plusDays(7).toString());
        txtTglAktual.setText(LocalDate.now().toString());
        txtTglAktual.setEnabled(false);
        btnKembalikanBuku.setEnabled(false);
        tampilkanData();
        setLocationRelativeTo(null);
    }

    void initUI() {
        setTitle("Peminjaman Buku");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(FormMenu.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(FormMenu.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20,25,20,25));
        JLabel title = new JLabel("Sirkulasi Peminjaman Buku");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(FormMenu.WHITE);
        header.add(title);

        // Form atas: 2 kolom
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(FormMenu.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(18,25,14,25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbAnggota    = buatCombo();
        cmbBuku       = buatCombo();
        txtTglPinjam  = buatTextField("Format: YYYY-MM-DD");
        txtTglKembali = buatTextField("Format: YYYY-MM-DD");
        txtTglAktual  = buatTextField("Aktif saat pilih baris Dipinjam");
        txtTglAktual.setBackground(new Color(255,252,220));

        // Kolom kiri: input pinjam
        JPanel leftForm = new JPanel(new GridBagLayout());
        leftForm.setBackground(FormMenu.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets=new Insets(5,0,5,10); g.fill=GridBagConstraints.HORIZONTAL;

        String[] lbls = {"Anggota","Buku Tersedia","Tgl Pinjam","Tgl Kembali"};
        Component[] comps = {cmbAnggota, cmbBuku, txtTglPinjam, txtTglKembali};
        for (int i=0; i<lbls.length; i++) {
            g.gridx=0; g.gridy=i; g.weightx=0;
            JLabel l=new JLabel(lbls[i]);l.setFont(new Font("Segoe UI",Font.PLAIN,13));l.setForeground(FormMenu.TEXT_DARK);l.setPreferredSize(new Dimension(100,28));
            leftForm.add(l,g);
            g.gridx=1; g.weightx=1;
            leftForm.add(comps[i],g);
        }

        btnPinjam = buatBtn("✚  Catat Pinjam", FormMenu.PRIMARY, FormMenu.WHITE);
        btnPinjam.setPreferredSize(new Dimension(160, 36));
        g.gridx=0; g.gridy=lbls.length; g.gridwidth=2; g.insets=new Insets(12,0,0,10);
        leftForm.add(btnPinjam, g);

        // Kolom kanan: pengembalian
        JPanel rightForm = new JPanel(new GridBagLayout());
        rightForm.setBackground(new Color(248,250,255));
        rightForm.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,215,240),1),
            BorderFactory.createEmptyBorder(14,16,14,16)
        ));
        GridBagConstraints gr = new GridBagConstraints();
        gr.insets=new Insets(5,0,5,0); gr.fill=GridBagConstraints.HORIZONTAL;

        JLabel lblReturnTitle = new JLabel("Pengembalian Buku");
        lblReturnTitle.setFont(new Font("Segoe UI",Font.BOLD,13));
        lblReturnTitle.setForeground(FormMenu.PRIMARY);
        gr.gridx=0; gr.gridy=0; gr.gridwidth=2;
        rightForm.add(lblReturnTitle, gr);

        lblStatusPilih = new JLabel("← Klik baris di tabel untuk memilih");
        lblStatusPilih.setFont(new Font("Segoe UI",Font.ITALIC,11));
        lblStatusPilih.setForeground(FormMenu.TEXT_GRAY);
        gr.gridy=1;
        rightForm.add(lblStatusPilih, gr);

        gr.gridwidth=1; gr.gridy=2; gr.gridx=0; gr.weightx=0;
        JLabel lAktual = new JLabel("Tgl Kembali Aktual");
        lAktual.setFont(new Font("Segoe UI",Font.BOLD,13));
        lAktual.setForeground(new Color(180,0,0));
        rightForm.add(lAktual, gr);
        gr.gridx=1; gr.weightx=1;
        rightForm.add(txtTglAktual, gr);

        JLabel infoLabel = new JLabel("Denda: Rp 1.000/hari keterlambatan");
        infoLabel.setFont(new Font("Segoe UI",Font.ITALIC,11));
        infoLabel.setForeground(FormMenu.TEXT_GRAY);
        gr.gridx=0; gr.gridy=3; gr.gridwidth=2;
        rightForm.add(infoLabel, gr);

        btnKembalikanBuku = buatBtn("↩  Kembalikan Buku", new Color(16,185,129), FormMenu.WHITE);
        btnKembalikanBuku.setPreferredSize(new Dimension(180, 36));
        gr.gridy=4; gr.insets=new Insets(12,0,0,0);
        rightForm.add(btnKembalikanBuku, gr);

        // Susun 2 kolom
        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0.55;
        formPanel.add(leftForm, gbc);
        gbc.gridx=1; gbc.weightx=0.45;
        formPanel.add(rightForm, gbc);

        // Tabel
        tblPeminjaman = new JTable();
        tblPeminjaman.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tblPeminjaman.setRowHeight(30);
        tblPeminjaman.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        tblPeminjaman.getTableHeader().setBackground(new Color(240,244,255));
        tblPeminjaman.setGridColor(new Color(230,235,245));
        tblPeminjaman.setSelectionBackground(new Color(219,234,254));

        JScrollPane scroll = new JScrollPane(tblPeminjaman);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JLabel tblTitle = new JLabel("  Riwayat Peminjaman");
        tblTitle.setFont(new Font("Segoe UI",Font.BOLD,13));
        tblTitle.setForeground(FormMenu.TEXT_DARK);
        tblTitle.setBorder(BorderFactory.createEmptyBorder(10,20,8,0));
        tblTitle.setBackground(new Color(248,250,255));
        tblTitle.setOpaque(true);

        btnKembaliMenu = buatBtn("← Menu Utama", FormMenu.WHITE, FormMenu.PRIMARY);
        btnKembaliMenu.setBorder(BorderFactory.createLineBorder(FormMenu.PRIMARY,1));
        btnKembaliMenu.setPreferredSize(new Dimension(140, 30));

        JPanel tableHeaderPanel = new JPanel(new BorderLayout());
        tableHeaderPanel.setBackground(new Color(248,250,255));
        tableHeaderPanel.add(tblTitle, BorderLayout.WEST);
        JPanel btnKembaliWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT,15,8));
        btnKembaliWrap.setBackground(new Color(248,250,255));
        btnKembaliWrap.add(btnKembaliMenu);
        tableHeaderPanel.add(btnKembaliWrap, BorderLayout.EAST);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(FormMenu.WHITE);
        tablePanel.add(tableHeaderPanel, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(formPanel, BorderLayout.CENTER);
        root.add(tablePanel, BorderLayout.SOUTH);

        setContentPane(root);
        setPreferredSize(new Dimension(860, 720));
        setMinimumSize(new Dimension(860, 720));
        pack();

        // Events
        btnPinjam.addActionListener(e -> aksiPinjam());
        btnKembalikanBuku.addActionListener(e -> aksiKembalikan());
        btnKembaliMenu.addActionListener(e -> { new FormMenu().setVisible(true); dispose(); });

        tblPeminjaman.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tblPeminjaman.getSelectedRow();
                if (row >= 0) {
                    selectedPinjamId = Integer.parseInt(tblPeminjaman.getValueAt(row,0).toString());
                    String status = tblPeminjaman.getValueAt(row,7).toString();
                    boolean dipinjam = status.equals("Dipinjam");
                    btnKembalikanBuku.setEnabled(dipinjam);
                    txtTglAktual.setEnabled(dipinjam);
                    if (dipinjam) { txtTglAktual.setText(LocalDate.now().toString()); lblStatusPilih.setText("✓ Baris dipilih — ID "+selectedPinjamId); }
                    else { lblStatusPilih.setText("Buku sudah dikembalikan"); }
                }
            }
        });
    }

    JTextField buatTextField(String tooltip) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tf.setToolTipText(tooltip);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,210,230),1),
            BorderFactory.createEmptyBorder(6,10,6,10)));
        tf.setPreferredSize(new Dimension(200,34));
        return tf;
    }

    JComboBox<String> buatCombo() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(new Font("Segoe UI",Font.PLAIN,13));
        cb.setPreferredSize(new Dimension(200,34));
        return cb;
    }

    JButton buatBtn(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI",Font.BOLD,13));
        btn.setBackground(bg); btn.setForeground(fg);
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    void loadComboAnggota() {
        try { cmbAnggota.removeAllItems();
            ResultSet rs=conn.createStatement().executeQuery("SELECT id_anggota,nama,no_anggota FROM anggota");
            while(rs.next()) cmbAnggota.addItem(rs.getInt("id_anggota")+" - "+rs.getString("nama")+" ("+rs.getString("no_anggota")+")");
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }

    void loadComboBuku() {
        try { cmbBuku.removeAllItems();
            ResultSet rs=conn.createStatement().executeQuery("SELECT id_buku,judul FROM buku WHERE status='Tersedia'");
            while(rs.next()) cmbBuku.addItem(rs.getInt("id_buku")+" - "+rs.getString("judul"));
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }

    void tampilkanData() {
        try {
            DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Nama Anggota","Judul Buku","Tgl Pinjam","Tgl Kembali","Tgl Aktual","Denda","Status"},0){
                @Override public boolean isCellEditable(int r,int c){return false;}};
            ResultSet rs=conn.createStatement().executeQuery(
                "SELECT p.id_pinjam,a.nama,b.judul,p.tgl_pinjam,p.tgl_kembali,p.tgl_kembali_aktual,p.denda,p.status "+
                "FROM peminjaman p JOIN anggota a ON p.id_anggota=a.id_anggota JOIN buku b ON p.id_buku=b.id_buku ORDER BY p.id_pinjam DESC");
            while(rs.next()){
                String dStr=rs.getInt("denda")>0?"Rp "+String.format("%,d",rs.getInt("denda")):"-";
                String aktual=rs.getString("tgl_kembali_aktual");
                model.addRow(new Object[]{rs.getString("id_pinjam"),rs.getString("nama"),rs.getString("judul"),
                    rs.getString("tgl_pinjam"),rs.getString("tgl_kembali"),(aktual==null?"-":aktual),dStr,rs.getString("status")});
            }
            tblPeminjaman.setModel(model);
            // Warna kolom status
            tblPeminjaman.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer(){
                @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                    super.getTableCellRendererComponent(t,v,sel,foc,r,c); setHorizontalAlignment(CENTER);
                    if(!sel){String val=v!=null?v.toString():"";
                        if(val.equals("Dipinjam")){setBackground(new Color(254,226,226));setForeground(new Color(153,27,27));}
                        else{setBackground(new Color(209,250,229));setForeground(new Color(6,95,70));}}
                    return this;}});
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }

    void aksiPinjam() {
        if(cmbAnggota.getSelectedItem()==null||cmbBuku.getSelectedItem()==null){JOptionPane.showMessageDialog(null,"Pilih anggota dan buku!");return;}
        String tp=txtTglPinjam.getText().trim(), tk=txtTglKembali.getText().trim();
        if(tp.isEmpty()||tk.isEmpty()){JOptionPane.showMessageDialog(null,"Tanggal harus diisi! Format: YYYY-MM-DD");return;}
        int idA=Integer.parseInt(cmbAnggota.getSelectedItem().toString().split(" - ")[0]);
        int idB=Integer.parseInt(cmbBuku.getSelectedItem().toString().split(" - ")[0]);
        try {
            PreparedStatement ps=conn.prepareStatement("INSERT INTO peminjaman(id_anggota,id_buku,tgl_pinjam,tgl_kembali,tgl_kembali_aktual,denda,status) VALUES(?,?,?,?,NULL,0,'Dipinjam')");
            ps.setInt(1,idA);ps.setInt(2,idB);ps.setString(3,tp);ps.setString(4,tk);ps.executeUpdate();
            PreparedStatement pu=conn.prepareStatement("UPDATE buku SET status='Dipinjam' WHERE id_buku=?");
            pu.setInt(1,idB);pu.executeUpdate();
            JOptionPane.showMessageDialog(null,"Peminjaman berhasil dicatat!");
            loadComboBuku(); tampilkanData();
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }

    void aksiKembalikan() {
        if(selectedPinjamId==-1){JOptionPane.showMessageDialog(null,"Pilih data peminjaman terlebih dahulu!");return;}
        String tglAktualInput=txtTglAktual.getText().trim();
        if(tglAktualInput.isEmpty()){JOptionPane.showMessageDialog(null,"Isi Tgl Kembali Aktual terlebih dahulu!");return;}
        try {
            PreparedStatement pg=conn.prepareStatement("SELECT id_buku,tgl_kembali FROM peminjaman WHERE id_pinjam=?");
            pg.setInt(1,selectedPinjamId); ResultSet rs=pg.executeQuery(); if(!rs.next())return;
            int idB=rs.getInt("id_buku");
            LocalDate rencana=LocalDate.parse(rs.getString("tgl_kembali"));
            LocalDate aktual=LocalDate.parse(tglAktualInput);
            long terlambat=ChronoUnit.DAYS.between(rencana,aktual);
            int denda=(terlambat>0)?(int)(terlambat*DENDA_PER_HARI):0;
            String pesanDenda=denda>0?"\nTerlambat "+terlambat+" hari.\nDenda: Rp "+String.format("%,d",denda):"\nTepat waktu. Tidak ada denda.";
            if(JOptionPane.showConfirmDialog(null,"Konfirmasi pengembalian buku?"+pesanDenda,"Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                PreparedStatement pu=conn.prepareStatement("UPDATE peminjaman SET tgl_kembali_aktual=?,denda=?,status='Dikembalikan' WHERE id_pinjam=?");
                pu.setString(1,tglAktualInput);pu.setInt(2,denda);pu.setInt(3,selectedPinjamId);pu.executeUpdate();
                PreparedStatement pb=conn.prepareStatement("UPDATE buku SET status='Tersedia' WHERE id_buku=?");
                pb.setInt(1,idB);pb.executeUpdate();
                JOptionPane.showMessageDialog(null,"Buku berhasil dikembalikan!"+pesanDenda);
                selectedPinjamId=-1; btnKembalikanBuku.setEnabled(false); txtTglAktual.setEnabled(false);
                lblStatusPilih.setText("← Klik baris di tabel untuk memilih");
                loadComboBuku(); tampilkanData();
            }
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }
}
