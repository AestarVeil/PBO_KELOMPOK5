package sistemperpustakaan;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class FormLaporan extends JFrame {

    Connection conn;
    JTable tblLaporan;
    JLabel lblInfo;

    public FormLaporan() {
        initUI();
        conn = Koneksi.getKoneksi();
        tampilSedangDipinjam();
        setLocationRelativeTo(null);
    }

    void initUI() {
        setTitle("Laporan Perpustakaan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(FormMenu.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(FormMenu.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20,25,20,25));
        JLabel title = new JLabel("Laporan & Riwayat Perpustakaan");
        title.setFont(new Font("Segoe UI",Font.BOLD,18));
        title.setForeground(FormMenu.WHITE);
        header.add(title);

        // Tombol filter
        JPanel filterPanel = new JPanel(new BorderLayout());
        filterPanel.setBackground(FormMenu.WHITE);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(14,20,10,20));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        btnRow.setBackground(FormMenu.WHITE);

        JButton btnDipinjam  = buatBtnFilter("Sedang Dipinjam", new Color(239,68,68));
        JButton btnRiwayat   = buatBtnFilter("Riwayat Lengkap", new Color(37,99,235));
        JButton btnPopuler   = buatBtnFilter("Buku Terpopuler", new Color(245,158,11));
        JButton btnKembali   = buatBtnFilter("Menu Utama", new Color(100,116,139));

        btnRow.add(btnDipinjam); btnRow.add(btnRiwayat);
        btnRow.add(btnPopuler); btnRow.add(btnKembali);

        lblInfo = new JLabel("Pilih jenis laporan di atas");
        lblInfo.setFont(new Font("Segoe UI",Font.ITALIC,12));
        lblInfo.setForeground(FormMenu.PRIMARY);
        lblInfo.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));

        filterPanel.add(btnRow, BorderLayout.NORTH);
        filterPanel.add(lblInfo, BorderLayout.SOUTH);

        // Tabel
        tblLaporan = new JTable();
        tblLaporan.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tblLaporan.setRowHeight(30);
        tblLaporan.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        tblLaporan.getTableHeader().setBackground(new Color(240,244,255));
        tblLaporan.setGridColor(new Color(230,235,245));
        tblLaporan.setSelectionBackground(new Color(219,234,254));

        JScrollPane scroll = new JScrollPane(tblLaporan);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(FormMenu.WHITE);
        tablePanel.add(scroll);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);

        setContentPane(root);
        setPreferredSize(new Dimension(820, 560));
        pack();

        btnDipinjam.addActionListener(e -> tampilSedangDipinjam());
        btnRiwayat.addActionListener(e -> tampilRiwayatLengkap());
        btnPopuler.addActionListener(e -> tampilBukuTerpopuler());
        btnKembali.addActionListener(e -> { new FormMenu().setVisible(true); dispose(); });
    }

    JButton buatBtnFilter(String teks, Color bg) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI",Font.BOLD,13));
        btn.setBackground(bg); btn.setForeground(FormMenu.WHITE);
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(170,36));
        return btn;
    }

    void tampilSedangDipinjam() {
        try {
            DefaultTableModel model=new DefaultTableModel(new String[]{"ID Pinjam","Nama Anggota","No. Anggota","Judul Buku","Kategori","Tgl Pinjam","Jatuh Tempo"},0){
                @Override public boolean isCellEditable(int r,int c){return false;}};
            ResultSet rs=conn.createStatement().executeQuery(
                "SELECT p.id_pinjam,a.nama,a.no_anggota,b.judul,b.kategori,p.tgl_pinjam,p.tgl_kembali "+
                "FROM peminjaman p JOIN anggota a ON p.id_anggota=a.id_anggota JOIN buku b ON p.id_buku=b.id_buku "+
                "WHERE p.status='Dipinjam' ORDER BY p.tgl_kembali ASC");
            int count=0;
            while(rs.next()){model.addRow(new Object[]{rs.getString("id_pinjam"),rs.getString("nama"),rs.getString("no_anggota"),rs.getString("judul"),rs.getString("kategori"),rs.getString("tgl_pinjam"),rs.getString("tgl_kembali")});count++;}
            tblLaporan.setModel(model);
            lblInfo.setText("📖  Total buku sedang dipinjam: "+count+" buku");
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }

    void tampilRiwayatLengkap() {
        try {
            DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Nama Anggota","Judul Buku","Tgl Pinjam","Tgl Kembali","Tgl Aktual","Denda","Status"},0){
                @Override public boolean isCellEditable(int r,int c){return false;}};
            ResultSet rs=conn.createStatement().executeQuery(
                "SELECT p.id_pinjam,a.nama,b.judul,p.tgl_pinjam,p.tgl_kembali,p.tgl_kembali_aktual,p.denda,p.status "+
                "FROM peminjaman p JOIN anggota a ON p.id_anggota=a.id_anggota JOIN buku b ON p.id_buku=b.id_buku ORDER BY p.id_pinjam DESC");
            int count=0;
            while(rs.next()){
                String d=rs.getInt("denda")>0?"Rp "+String.format("%,d",rs.getInt("denda")):"-";
                String akt=rs.getString("tgl_kembali_aktual");
                model.addRow(new Object[]{rs.getString("id_pinjam"),rs.getString("nama"),rs.getString("judul"),rs.getString("tgl_pinjam"),rs.getString("tgl_kembali"),(akt==null?"-":akt),d,rs.getString("status")});count++;}
            tblLaporan.setModel(model);
            // Warna status
            tblLaporan.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer(){
                @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                    super.getTableCellRendererComponent(t,v,sel,foc,r,c);setHorizontalAlignment(CENTER);
                    if(!sel){String val=v!=null?v.toString():"";
                        if(val.equals("Dipinjam")){setBackground(new Color(254,226,226));setForeground(new Color(153,27,27));}
                        else{setBackground(new Color(209,250,229));setForeground(new Color(6,95,70));}}
                    return this;}});
            lblInfo.setText("📋  Total transaksi: "+count+" peminjaman");
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }

    void tampilBukuTerpopuler() {
        try {
            DefaultTableModel model=new DefaultTableModel(new String[]{"Judul Buku","Pengarang","Kategori","Jumlah Dipinjam"},0){
                @Override public boolean isCellEditable(int r,int c){return false;}};
            ResultSet rs=conn.createStatement().executeQuery(
                "SELECT b.judul,b.pengarang,b.kategori,COUNT(p.id_pinjam) AS jml "+
                "FROM buku b LEFT JOIN peminjaman p ON b.id_buku=p.id_buku GROUP BY b.id_buku ORDER BY jml DESC");
            while(rs.next()) model.addRow(new Object[]{rs.getString("judul"),rs.getString("pengarang"),rs.getString("kategori"),rs.getInt("jml")});
            tblLaporan.setModel(model);
            // Warna jumlah
            tblLaporan.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer(){
                @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                    super.getTableCellRendererComponent(t,v,sel,foc,r,c);setHorizontalAlignment(CENTER);
                    if(!sel&&r==0){setBackground(new Color(255,243,196));setForeground(new Color(120,53,15));}
                    return this;}});
            lblInfo.setText("⭐  Peringkat buku berdasarkan frekuensi peminjaman");
        } catch(Exception e){JOptionPane.showMessageDialog(null,"Error: "+e.getMessage());}
    }
}
