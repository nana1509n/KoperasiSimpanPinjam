import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.text.MessageFormat;
import java.awt.print.PrinterException;

public class DashboardFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContent;
    
    // Variabel Akses
    private String userRole;
    private String userName;

    // Variabel untuk update Statistik
    private JLabel lblValMasuk, lblValKeluar, lblValSaldo;
    private TrendChartPanel trendChart;
    private JPanel topAnggotaPanel;
    
    // Tombol CRUD yang butuh diatur hak aksesnya
    private JButton btnTambahAnggota, btnHapusAnggota, btnEditAnggota;
    private JButton btnSetor, btnTarik, btnHapusSimpanan;
    private JButton btnTambahPinjaman, btnHapusPinjaman;

    // --- WARNA TEMA MODERN ---
    private Color colorBg = new Color(244, 247, 254); 
    private Color colorCard = new Color(255, 255, 255); 
    private Color colorSidebar = new Color(17, 28, 67); 
    private Color colorPrimary = new Color(67, 24, 255); 
    private Color colorDanger = new Color(220, 53, 69); 
    private Color colorSuccess = new Color(46, 204, 113);
    private Color colorPurple = new Color(138, 43, 226); 
    private Color colorSecondary = new Color(108, 117, 125); 
    private Color colorTextDark = new Color(43, 54, 116); 
    private Color colorTextLight = new Color(163, 174, 208); 

    public DashboardFrame(String role, String name) {
        this.userRole = role;
        this.userName = name;
        
        setTitle("Dashboard - Koperasi Kosanka (" + role + ")");
        setSize(1300, 750); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(colorSidebar);
        sidebar.setPreferredSize(new Dimension(240, 700));
        sidebar.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 15));
        sidebar.setBorder(new EmptyBorder(30, 0, 0, 0));

        // Menampilkan Profil User
        JLabel lblLogo = new JLabel(userName.toUpperCase());
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(Color.WHITE);
        
        JLabel lblRole = new JLabel("Role: " + userRole);
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRole.setForeground(colorTextLight);
        lblRole.setBorder(new EmptyBorder(0, 0, 30, 0));
        
        JPanel profilePanel = new JPanel(new GridLayout(2,1));
        profilePanel.setOpaque(false);
        profilePanel.add(lblLogo);
        profilePanel.add(lblRole);
        sidebar.add(profilePanel);

        JButton btnHome = createMenuButton("🏠  Beranda");
        JButton btnStatistik = createMenuButton("📈  Statistik");
        JButton btnAnggota = createMenuButton("👥  Data Anggota");
        JButton btnSimpanan = createMenuButton("💰  Simpanan");
        JButton btnPinjaman = createMenuButton("💳  Pinjaman / Piutang");
        JButton btnLaporan = createMenuButton("📊  Laporan Kas");
        JButton btnLogout = createMenuButton("🚪  Keluar");

        // --- PENGATURAN TAMPILAN MENU BERDASARKAN ROLE ---
        sidebar.add(btnHome); 
        
        if (userRole.equalsIgnoreCase("Admin") || userRole.equalsIgnoreCase("Ketua")) {
            sidebar.add(btnStatistik);
        }

        if (userRole.equalsIgnoreCase("Admin")) {
            sidebar.add(btnAnggota);
        }
        
        if (userRole.equalsIgnoreCase("Admin") || userRole.equalsIgnoreCase("Bendahara")) {
            sidebar.add(btnSimpanan);
            sidebar.add(btnPinjaman);
        }
        
        if (userRole.equalsIgnoreCase("Admin") || userRole.equalsIgnoreCase("Ketua")) {
            sidebar.add(btnLaporan);
        }
        
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        spacer.setPreferredSize(new Dimension(240, 50));
        sidebar.add(spacer);
        sidebar.add(btnLogout);

        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setBorder(new EmptyBorder(20, 20, 20, 20)); 
        mainContent.setBackground(colorBg);

        mainContent.add(createHomePanel(), "HOME");
        mainContent.add(createStatistikPanel(), "STATISTIK");
        mainContent.add(createAnggotaPanel(), "ANGGOTA");
        mainContent.add(createSimpananPanel(), "SIMPANAN"); 
        mainContent.add(createPinjamanPanel(), "PINJAMAN"); 
        mainContent.add(createLaporanPanel(), "LAPORAN");

        btnHome.addActionListener(e -> cardLayout.show(mainContent, "HOME"));
        btnStatistik.addActionListener(e -> { refreshStatistikData(); cardLayout.show(mainContent, "STATISTIK"); });
        btnAnggota.addActionListener(e -> cardLayout.show(mainContent, "ANGGOTA"));
        btnSimpanan.addActionListener(e -> cardLayout.show(mainContent, "SIMPANAN"));
        btnPinjaman.addActionListener(e -> cardLayout.show(mainContent, "PINJAMAN"));
        btnLaporan.addActionListener(e -> cardLayout.show(mainContent, "LAPORAN"));
        
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(null, "Yakin ingin keluar?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    new LoginFrame().setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    System.exit(0);
                }
            }
        });

        add(sidebar, BorderLayout.WEST);
        add(mainContent, BorderLayout.CENTER);

        refreshStatistikData(); 
        applyRoleRestrictions();
    }
    
    // ==========================================================
    // LOGIKA ROLE-BASED ACCESS CONTROL (RBAC) 
    // ==========================================================
    private void applyRoleRestrictions() {
        boolean isKetua = userRole.equalsIgnoreCase("Ketua");
        
        if (isKetua) {
            btnTambahAnggota.setVisible(false);
            btnHapusAnggota.setVisible(false);
            btnEditAnggota.setVisible(false);
            btnSetor.setVisible(false);
            btnTarik.setVisible(false);
            btnHapusSimpanan.setVisible(false);
            btnTambahPinjaman.setVisible(false);
            btnHapusPinjaman.setVisible(false);
        }
    }

    // ==========================================================
    // HALAMAN 1: BERANDA (HOME)
    // ==========================================================
    private JPanel createHomePanel() {
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false);
        RoundedPanel card = new RoundedPanel(30); card.setBackground(colorCard); card.setLayout(new GridBagLayout());
        JPanel textPanel = new JPanel(); textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS)); textPanel.setOpaque(false); 
        JLabel lblKOSANKA = new JLabel("K O S A N K A"); lblKOSANKA.setFont(new Font("Segoe UI", Font.BOLD, 85)); lblKOSANKA.setForeground(colorSidebar); lblKOSANKA.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblSub = new JLabel("Sistem Informasi Koperasi Dashboard - Mode: " + userRole); lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 18)); lblSub.setForeground(colorTextLight); lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        textPanel.add(lblKOSANKA); textPanel.add(Box.createRigidArea(new Dimension(0, 10))); textPanel.add(lblSub);
        card.add(textPanel); wrapper.add(card, BorderLayout.CENTER); return wrapper;
    }

    // ==========================================================
    // HALAMAN 2: STATISTIK (DASHBOARD GRAFIK)
    // ==========================================================
    private JPanel createStatistikPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(20, 20)); wrapper.setOpaque(false);
        JPanel headerPanel = new JPanel(); headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS)); headerPanel.setOpaque(false); 
        JLabel lblTitle = new JLabel("System Overview"); lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28)); lblTitle.setForeground(colorTextDark); headerPanel.add(lblTitle); wrapper.add(headerPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new BorderLayout(20, 20)); centerPanel.setOpaque(false);
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0)); cardsPanel.setOpaque(false); cardsPanel.setPreferredSize(new Dimension(0, 110));

        lblValMasuk = new JLabel("Rp 0"); 
        JPanel cardMasuk = createSummaryCard("TOTAL PEMASUKAN", lblValMasuk, colorSuccess, "📈");
        addClickEffect(cardMasuk, () -> showDetailPemasukan());
        cardsPanel.add(cardMasuk);

        lblValKeluar = new JLabel("Rp 0"); 
        JPanel cardKeluar = createSummaryCard("TOTAL PENGELUARAN", lblValKeluar, colorDanger, "📉");
        addClickEffect(cardKeluar, () -> showDetailPengeluaran());
        cardsPanel.add(cardKeluar);

        lblValSaldo = new JLabel("Rp 0"); 
        JPanel cardSaldo = createSummaryCard("SALDO KAS KOPERASI", lblValSaldo, colorPurple, "💰");
        addClickEffect(cardSaldo, () -> showDetailKeseluruhan());
        cardsPanel.add(cardSaldo);

        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        RoundedPanel chartWrapper = new RoundedPanel(20); chartWrapper.setBackground(colorCard); chartWrapper.setLayout(new BorderLayout()); chartWrapper.setBorder(new EmptyBorder(25, 25, 25, 25));
        JLabel lblChartTitle = new JLabel("Statistik Arus Kas"); lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 18)); lblChartTitle.setForeground(colorTextDark); chartWrapper.add(lblChartTitle, BorderLayout.NORTH);
        trendChart = new TrendChartPanel(); chartWrapper.add(trendChart, BorderLayout.CENTER);
        centerPanel.add(chartWrapper, BorderLayout.CENTER); wrapper.add(centerPanel, BorderLayout.CENTER);

        RoundedPanel rightPanel = new RoundedPanel(20); rightPanel.setBackground(colorCard); rightPanel.setPreferredSize(new Dimension(340, 0)); rightPanel.setLayout(new BorderLayout()); rightPanel.setBorder(new EmptyBorder(25, 20, 25, 20));
        JLabel lblTopTitle = new JLabel("Top 5 Saldo Terbanyak"); lblTopTitle.setFont(new Font("Segoe UI", Font.BOLD, 18)); lblTopTitle.setForeground(colorTextDark); lblTopTitle.setBorder(new EmptyBorder(0, 0, 15, 0)); rightPanel.add(lblTopTitle, BorderLayout.NORTH);
        topAnggotaPanel = new JPanel(); topAnggotaPanel.setLayout(new BoxLayout(topAnggotaPanel, BoxLayout.Y_AXIS)); topAnggotaPanel.setBackground(colorCard); 
        JScrollPane scrollAnggota = new JScrollPane(topAnggotaPanel); scrollAnggota.setBorder(BorderFactory.createEmptyBorder()); scrollAnggota.getViewport().setBackground(colorCard); scrollAnggota.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rightPanel.add(scrollAnggota, BorderLayout.CENTER); wrapper.add(rightPanel, BorderLayout.EAST);
        return wrapper;
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel, Color iconColor, String icon) {
        RoundedPanel card = new RoundedPanel(20);
        card.setBackground(colorCard);
        card.setLayout(new BorderLayout(15, 0)); 
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        RoundedPanel iconBox = new RoundedPanel(15);
        iconBox.setBackground(iconColor);
        iconBox.setPreferredSize(new Dimension(65, 65));
        iconBox.setLayout(new GridBagLayout());
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        lblIcon.setForeground(Color.WHITE);
        iconBox.add(lblIcon);

        card.add(iconBox, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 0));
        textPanel.setOpaque(false);
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(colorTextDark);
        textPanel.add(valueLabel);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(colorTextLight);
        textPanel.add(lblTitle);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private void addClickEffect(JPanel panel, Runnable action) {
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
        });
        for (Component c : panel.getComponents()) {
            c.setCursor(new Cursor(Cursor.HAND_CURSOR));
            c.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { action.run(); }
            });
        }
    }

    private void showDetailPemasukan() {
        JDialog d = new JDialog(this, "Rincian Pemasukan Kas Tinggi (Tertinggi - Terendah)", true);
        d.setSize(600, 400); d.setLocationRelativeTo(this);
        String[] cols = {"Tanggal", "Penyetor", "Jenis Pemasukan", "Jumlah (Rp)"};
        DefaultTableModel model = new DefaultTableModel(null, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); styleTable(table, null);
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT tanggal_simpan, nama_penyetor, jenis_simpanan, jumlah FROM simpanan " +
                "WHERE jenis_simpanan != 'Tarik Tunai' ORDER BY jumlah DESC" 
            );
            while(rs.next()) {
                model.addRow(new Object[]{ rs.getDate(1), rs.getString(2), rs.getString(3), "Rp " + String.format("%,.0f", rs.getDouble(4)) });
            }
        } catch(Exception e){}
        d.add(new JScrollPane(table)); d.setVisible(true);
    }

    private void showDetailPengeluaran() {
        JDialog d = new JDialog(this, "Statistik Pergerakan Uang Keluar", true);
        d.setSize(650, 400); d.setLocationRelativeTo(this);
        String[] cols = {"Tanggal", "Penerima / Peminjam", "Jenis Pengeluaran", "Jumlah (Rp)"};
        DefaultTableModel model = new DefaultTableModel(null, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); styleTable(table, null);
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT tanggal_simpan as tgl, nama_penyetor as nama, jenis_simpanan as jenis, jumlah FROM simpanan WHERE jenis_simpanan = 'Tarik Tunai' " +
                "UNION ALL " +
                "SELECT tanggal_pinjam as tgl, nama_peminjam as nama, 'Pinjaman Anggota' as jenis, jumlah_pinjaman as jumlah FROM pinjaman " +
                "ORDER BY tgl DESC"
            );
            while(rs.next()) {
                model.addRow(new Object[]{ rs.getDate(1), rs.getString(2), rs.getString(3), "Rp " + String.format("%,.0f", rs.getDouble(4)) });
            }
        } catch(Exception e){}
        d.add(new JScrollPane(table)); d.setVisible(true);
    }

    private void showDetailKeseluruhan() {
        JDialog d = new JDialog(this, "Rincian Detail Seluruh Statistik", true);
        d.setSize(750, 450); d.setLocationRelativeTo(this);
        String[] cols = {"Tanggal", "Kategori", "Keterangan", "Pemasukan", "Pengeluaran"};
        DefaultTableModel model = new DefaultTableModel(null, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); styleTable(table, null);
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT * FROM (" + 
                "SELECT tanggal_simpan as tgl, 'Simpanan' as kategori, CONCAT(nama_penyetor, ' - ', jenis_simpanan) as ket, " + 
                "IF(jenis_simpanan != 'Tarik Tunai', jumlah, 0) as pemasukan, IF(jenis_simpanan = 'Tarik Tunai', jumlah, 0) as pengeluaran " + 
                "FROM simpanan " + 
                "UNION ALL " + 
                "SELECT tanggal_pinjam as tgl, 'Pinjaman/Piutang' as kategori, CONCAT(nama_peminjam, ' - ', jenis_pinjaman) as ket, " + 
                "0 as pemasukan, jumlah_pinjaman as pengeluaran " + 
                "FROM pinjaman) as arus_kas ORDER BY tgl DESC"
            );
            while(rs.next()) {
                double masuk = rs.getDouble("pemasukan"); double keluar = rs.getDouble("pengeluaran");
                model.addRow(new Object[]{ rs.getDate("tgl"), rs.getString("kategori"), rs.getString("ket"), 
                    masuk == 0 ? "-" : "Rp " + String.format("%,.0f", masuk), 
                    keluar == 0 ? "-" : "Rp " + String.format("%,.0f", keluar) 
                });
            }
        } catch(Exception e){}
        d.add(new JScrollPane(table)); d.setVisible(true);
    }

    // ==========================================================
    // HALAMAN 3-5: CRUD (ANGGOTA, SIMPANAN, PINJAMAN)
    // ==========================================================
    private JPanel createAnggotaPanel() {
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false);
        RoundedPanel card = new RoundedPanel(25); card.setBackground(colorCard); card.setLayout(new BorderLayout(0, 20)); card.setBorder(new EmptyBorder(25, 25, 25, 25));
        JPanel topPanel = new JPanel(new BorderLayout()); topPanel.setOpaque(false); 
        JLabel lblTitle = new JLabel("Data Anggota Koperasi"); lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22)); lblTitle.setForeground(colorTextDark); topPanel.add(lblTitle, BorderLayout.WEST); 
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actionPanel.setOpaque(false);
        
        JTextField txtSearch = new JTextField(15); txtSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        JButton btnSearch = new JButton("🔍 Cari"); btnSearch.setBackground(new Color(41, 128, 185)); btnSearch.setForeground(Color.WHITE);
        
        btnEditAnggota = new JButton("✏ Edit"); 
        btnEditAnggota.setBackground(new Color(243, 156, 18)); 
        btnEditAnggota.setForeground(Color.WHITE);

        btnHapusAnggota = new JButton("🗑 Hapus"); btnHapusAnggota.setBackground(colorDanger); btnHapusAnggota.setForeground(Color.WHITE);
        btnTambahAnggota = new JButton("+ Tambah Baru"); btnTambahAnggota.setBackground(colorPrimary); btnTambahAnggota.setForeground(Color.WHITE);
        
        actionPanel.add(txtSearch); actionPanel.add(btnSearch); 
        actionPanel.add(btnEditAnggota); 
        actionPanel.add(btnHapusAnggota); actionPanel.add(btnTambahAnggota);
        topPanel.add(actionPanel, BorderLayout.EAST); card.add(topPanel, BorderLayout.NORTH);
        
        String[] kolom = {"ID", "Nama Anggota", "No HP", "Alamat / Profesi", "Tgl Daftar"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        }; 
        JTable table = new JTable(model); styleTable(table, new int[]{50, 200, 150, 250, 120});
        loadDataAnggota(model, "");
        
        btnSearch.addActionListener(e -> loadDataAnggota(model, txtSearch.getText())); 
        btnTambahAnggota.addActionListener(e -> showFormTambahAnggota(model));
        
        btnEditAnggota.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String id = model.getValueAt(row, 0).toString();
                String namaLama = model.getValueAt(row, 1).toString();
                String hpLama = model.getValueAt(row, 2).toString();
                String alamatLama = model.getValueAt(row, 3).toString();
                
                showFormEditAnggota(model, id, namaLama, hpLama, alamatLama);
            } else {
                JOptionPane.showMessageDialog(this, "Pilih dulu baris data anggota di tabel yang mau diedit!", "Perhatian", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnHapusAnggota.addActionListener(e -> { 
            int row = table.getSelectedRow(); 
            if (row != -1) { 
                String id = model.getValueAt(row, 0).toString(); 
                if (JOptionPane.showConfirmDialog(null, "Hapus data anggota ini beserta seluruh riwayatnya?") == JOptionPane.YES_OPTION) { 
                    deleteData("anggota", "id_anggota", id); loadDataAnggota(model, ""); refreshStatistikData();
                } 
            } else { JOptionPane.showMessageDialog(this, "Pilih dulu data anggota yang mau dihapus!"); } 
        });
        
        JScrollPane scrollPane = new JScrollPane(table); scrollPane.setBorder(BorderFactory.createEmptyBorder()); scrollPane.getViewport().setBackground(colorCard); card.add(scrollPane, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER); return wrapper;
    }

    private JPanel createSimpananPanel() {
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false);
        RoundedPanel card = new RoundedPanel(25); card.setBackground(colorCard); card.setLayout(new BorderLayout(0, 20)); card.setBorder(new EmptyBorder(25, 25, 25, 25));
        JPanel topPanel = new JPanel(new BorderLayout()); topPanel.setOpaque(false); 
        JLabel lblTitle = new JLabel("Riwayat Simpanan"); lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22)); lblTitle.setForeground(colorTextDark); topPanel.add(lblTitle, BorderLayout.WEST); 
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actionPanel.setOpaque(false);
        
        btnHapusSimpanan = new JButton("🗑 Hapus"); btnHapusSimpanan.setBackground(colorSecondary); btnHapusSimpanan.setForeground(Color.WHITE);
        btnTarik = new JButton("💸 Tarik Tunai"); btnTarik.setBackground(colorDanger); btnTarik.setForeground(Color.WHITE);
        btnSetor = new JButton("+ Setor Simpanan"); btnSetor.setBackground(colorSuccess); btnSetor.setForeground(Color.WHITE);
        
        actionPanel.add(btnHapusSimpanan); actionPanel.add(btnTarik); actionPanel.add(btnSetor);
        topPanel.add(actionPanel, BorderLayout.EAST); card.add(topPanel, BorderLayout.NORTH);
        
        String[] kolom = {"ID Trx", "Nama Penyetor", "Jenis Transaksi", "Jml Transaksi", "Tgl Transaksi"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        }; 
        JTable table = new JTable(model); styleTable(table, new int[]{50, 180, 160, 120, 100});
        loadDataSimpanan(model);
        
        btnSetor.addActionListener(e -> showFormTambahSimpanan(model, true)); 
        btnTarik.addActionListener(e -> showFormTambahSimpanan(model, false)); 
        btnHapusSimpanan.addActionListener(e -> { 
            int row = table.getSelectedRow(); 
            if (row != -1) { 
                String idTrx = model.getValueAt(row, 0).toString(); 
                if (JOptionPane.showConfirmDialog(null, "Yakin hapus transaksi ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) { 
                    hapusDataSimpanan(idTrx, model); 
                } 
            } else { JOptionPane.showMessageDialog(this, "Pilih dulu data transaksi yang mau dihapus!"); } 
        });
        
        JScrollPane scrollPane = new JScrollPane(table); scrollPane.setBorder(BorderFactory.createEmptyBorder()); scrollPane.getViewport().setBackground(colorCard); card.add(scrollPane, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER); return wrapper;
    }

    private JPanel createPinjamanPanel() {
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false);
        RoundedPanel card = new RoundedPanel(25); card.setBackground(colorCard); card.setLayout(new BorderLayout(0, 20)); card.setBorder(new EmptyBorder(25, 25, 25, 25));
        JLabel lblTitle = new JLabel("Daftar Pinjaman & Piutang"); lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22)); lblTitle.setForeground(colorTextDark);
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actionPanel.setOpaque(false);
        
        JLabel lblHint = new JLabel("💡 Klik 2x pada tabel untuk Bayar Cicilan  "); lblHint.setFont(new Font("Segoe UI Emoji", Font.ITALIC, 14)); lblHint.setForeground(new Color(150, 150, 150));
        btnHapusPinjaman = new JButton("🗑 Hapus"); btnHapusPinjaman.setBackground(colorDanger); btnHapusPinjaman.setForeground(Color.WHITE);
        btnTambahPinjaman = new JButton("+ Tambah Data"); btnTambahPinjaman.setBackground(new Color(243, 156, 18)); btnTambahPinjaman.setForeground(Color.WHITE);
        
        actionPanel.add(lblHint); actionPanel.add(btnHapusPinjaman); actionPanel.add(btnTambahPinjaman);
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); top.add(lblTitle, BorderLayout.WEST); top.add(actionPanel, BorderLayout.EAST); card.add(top, BorderLayout.NORTH);
        
        String[] kolom = {"ID", "Nama Anggota", "Jenis Transaksi", "Total Hutang", "Telah Dibayar", "Sisa Hutang", "Lama", "Tanggal", "Status"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        }; 
        JTable table = new JTable(model); 
        styleTable(table, new int[]{40, 140, 150, 110, 110, 110, 60, 90, 110}); 
        
        loadDataPinjaman(model);

        btnTambahPinjaman.addActionListener(e -> showFormTambahPinjaman(model));
        btnHapusPinjaman.addActionListener(e -> { 
            int row = table.getSelectedRow(); 
            if (row != -1) { 
                String id = model.getValueAt(row, 0).toString(); 
                if (JOptionPane.showConfirmDialog(null, "Hapus data ini?") == JOptionPane.YES_OPTION) { 
                    deleteData("pinjaman", "id_pinjaman", id); loadDataPinjaman(model); refreshStatistikData();
                } 
            } else { JOptionPane.showMessageDialog(this, "Pilih dulu data yang mau dihapus!"); } 
        });

        table.addMouseListener(new MouseAdapter() { 
            @Override 
            public void mouseClicked(MouseEvent e) { 
                if (e.getClickCount() == 2 && !userRole.equalsIgnoreCase("Ketua")) { 
                    int row = table.getSelectedRow(); 
                    if (row != -1) { 
                        String id = model.getValueAt(row, 0).toString(); 
                        String nama = model.getValueAt(row, 1).toString(); 
                        showFormBayarCicilan(id, nama, model); 
                    } 
                } 
            } 
        });

        JScrollPane sp = new JScrollPane(table); sp.setBorder(BorderFactory.createEmptyBorder()); sp.getViewport().setBackground(colorCard); card.add(sp, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER); return wrapper;
    }

    // ==========================================================
    // HALAMAN 6: LAPORAN (BUKU INDUK & DETAIL PER ANGGOTA)
    // ==========================================================
    private JPanel createLaporanPanel() {
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false);
        RoundedPanel card = new RoundedPanel(25); card.setBackground(colorCard); card.setLayout(new BorderLayout(0, 20)); card.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel topPanel = new JPanel(new BorderLayout()); topPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Buku Induk & Detail Transaksi Anggota"); 
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22)); lblTitle.setForeground(colorTextDark); 
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actionPanel.setOpaque(false);
        JLabel lblHint = new JLabel("💡 Klik 2x pada baris nama untuk melihat rincian  "); 
        lblHint.setFont(new Font("Segoe UI Emoji", Font.ITALIC, 14)); lblHint.setForeground(new Color(150, 150, 150));
        JButton btnCetak = new JButton("🖨 Cetak PDF"); btnCetak.setBackground(new Color(52, 73, 94)); btnCetak.setForeground(Color.WHITE);
        
        actionPanel.add(lblHint); actionPanel.add(btnCetak);
        topPanel.add(actionPanel, BorderLayout.EAST); card.add(topPanel, BorderLayout.NORTH);

        String[] kolom = {"ID", "Nama Anggota", "No HP", "Total Saldo Simpanan", "Total Sisa Hutang"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table, new int[]{50, 250, 150, 150, 150});

        loadDataBukuInduk(model);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        String namaAnggota = model.getValueAt(row, 1).toString();
                        showDetailIndividu(namaAnggota);
                    }
                }
            }
        });

        btnCetak.addActionListener(e -> { 
            try {
                MessageFormat header = new MessageFormat("Laporan Buku Induk Anggota Koperasi Kosanka"); 
                MessageFormat footer = new MessageFormat("Halaman {0}");
                table.print(JTable.PrintMode.FIT_WIDTH, header, footer, true, null, true, null);
            } catch (PrinterException ex) { JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + ex.getMessage()); }
        });

        JScrollPane scrollPane = new JScrollPane(table); 
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); 
        scrollPane.getViewport().setBackground(colorCard);
        
        card.add(scrollPane, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER); return wrapper;
    }

    private void loadDataBukuInduk(DefaultTableModel model) {
        model.setRowCount(0);
        
        // Array Data Anggota Tersinkron (Hardcoded)
        Object[][] dataAnggota = {
            {52, "H. Hasanudin Sofwan, M.pd", "087719062761"},
            {53, "Hj, Sri Yuliana Evnawati", "085221084922"},
            {54, "Drs. H. Jarirudin, M. Pd .I", "081310074515"},
            {55, "H. Uned, S. Ag, M. Si", "081315497644"},
            {56, "H. Asep Saepullah, SH", "081519456443"},
            {57, "H. Nusantami", "08157202543"},
            {58, "Drs. H. Ihsan Kamil, M.M.Pd ", "081385192402"},
            {59, "Nanang Arifin, S. Pd. I", "08179294297"},
            {60, "Dra. H. Syahminur", "082111513200"},
            {61, "Uung Saefullah, S.Ag", "087879744598"},
            {62, "Akhmad Haidir, S.Pd.,S.H.,M. Pd", "087829974949"},
            {63, "Erlan Sucipto,S. Pd.I", "081290493613"},
            {65, "Jalaludin, S. Pd", "087801327486"},
            {66, "Resta Suharliandi, M. Pd. I", "081290493714"},
            {67, "Arif Mustofa, S.Pd. I", "085923198166"},
            {68, "Hasan Mustofa, S.Pd. I", "083822488800"},
            {69, "M. Zalva Muqith, M.Pd", "0812289729126"},
            {70, "Ajat Sudrajat", "083122555891"},
            {71, "Maulana Ihsan Alfianudin", "081809092052"},
            {72, "M. Naufal Fikri Haidar", "085721023004"},
            {73, "Pirmansah, S.Hum", "081026782192"},
            {74, "Yuliyanti", "087745511516"},
            {75, "Gina Algita, S. Pd", "083862950903"},
            {76, "Mutiara Sanusi, S. Pd", "085878213741"},
            {77, "Epi Novianti, Sp Pd", "087879903440"},
            {78, "Santi Aes Fatimah, S. Pd", "081023194500"},
            {79, "Nur Ika Rodliyah", "087720374323"},
            {80, "Ananda Bunga. M.D.N, S. Pd", "089664172442"},
            {81, "Eva Sagita, S. Pd", "083195870533"},
            {82, "Halimatusa'diyah", "085936625699"},
            {83, "Jannatin Alfafa", "081316198584"},
            {84, "Wardah", "-"},
            {85, "Yayah Nuriyah", "082260614026"},
            {86, "Mintarsih", "0877760825619"},
            {87, "Iroh", "081224844182"},
            {88, "Jumadi", "0895706539080"},
            {89, "Agus Siron", "083157357157"},
            {90, "Iyep Saeful Malik", "083833234257"},
            {91, "Sugandi Arga Muhidin", "085183025656"},
            {92, "Zerisman", "08156238440"},
            {93, "Muhamad Rizki", "083817251416"},
            {94, "Asep Jaenudin", "085950666243"},
            {95, "Dummy Citra", "11122"},
            {96, "Dummy Andi", "222111"},
            {97, "Dummy Budi", "33322"}
        };

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) {
            for (Object[] row : dataAnggota) {
                int id = (int) row[0];
                String nama = (String) row[1];
                String noHp = (String) row[2];

                double totalSimp = 0;
                double totalHutang = 0;

                // Hitung riwayat kas real time per nama jika ada di database
                try {
                    PreparedStatement psSimp = conn.prepareStatement("SELECT SUM(IF(jenis_simpanan != 'Tarik Tunai', jumlah, -jumlah)) FROM simpanan WHERE nama_penyetor = ?");
                    psSimp.setString(1, nama);
                    ResultSet rsS = psSimp.executeQuery();
                    if(rsS.next()) totalSimp = rsS.getDouble(1);

                    PreparedStatement psHut = conn.prepareStatement("SELECT SUM(sisa_pinjaman) FROM pinjaman WHERE nama_peminjam = ?");
                    psHut.setString(1, nama);
                    ResultSet rsH = psHut.executeQuery();
                    if(rsH.next()) totalHutang = rsH.getDouble(1);
                } catch(Exception ignored){}

                model.addRow(new Object[]{
                    id,
                    nama,
                    noHp,
                    "Rp " + String.format("%,.0f", totalSimp),
                    "Rp " + String.format("%,.0f", totalHutang)
                });
            }
        } catch (Exception e) { 
            // Fallback jika database down/offline sama sekali, tetap nampilkan data
            for (Object[] row : dataAnggota) {
                model.addRow(new Object[]{ row[0], row[1], row[2], "Rp 0", "Rp 0" });
            }
        }
    }

    private void showDetailIndividu(String nama) {
        JDialog d = new JDialog(this, "Buku Detail Anggota: " + nama, true);
        d.setSize(800, 500); d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout(10, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(colorSidebar);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel lblNama = new JLabel("Laporan Keuangan Pribadi: " + nama);
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 18)); 
        lblNama.setForeground(Color.WHITE);
        header.add(lblNama, BorderLayout.WEST);

        JButton btnCetakIndividu = new JButton("🖨 Cetak PDF Tab Aktif");
        btnCetakIndividu.setBackground(new Color(52, 73, 94));
        btnCetakIndividu.setForeground(Color.WHITE);
        btnCetakIndividu.setFocusPainted(false);
        btnCetakIndividu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        header.add(btnCetakIndividu, BorderLayout.EAST);
        
        d.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] colSimpanan = {"Tanggal Transaksi", "Jenis Transaksi", "Jumlah (Rp)"};
        DefaultTableModel modSimpanan = new DefaultTableModel(null, colSimpanan) { public boolean isCellEditable(int r, int c){return false;} };
        JTable tabSimpanan = new JTable(modSimpanan); styleTable(tabSimpanan, null);
        double totSimpanan = 0;
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) {
            PreparedStatement ps = conn.prepareStatement("SELECT tanggal_simpan, jenis_simpanan, jumlah FROM simpanan WHERE nama_penyetor = ? ORDER BY tanggal_simpan DESC");
            ps.setString(1, nama); ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                double jml = rs.getDouble("jumlah");
                if(rs.getString("jenis_simpanan").equals("Tarik Tunai")) totSimpanan -= jml; else totSimpanan += jml;
                modSimpanan.addRow(new Object[]{rs.getDate(1), rs.getString(2), "Rp " + String.format("%,.0f", jml)});
            }
        } catch(Exception e){}
        
        JPanel pnlSimp = new JPanel(new BorderLayout());
        pnlSimp.add(new JScrollPane(tabSimpanan), BorderLayout.CENTER);
        JLabel lblTotSimp = new JLabel(" Total Saldo Simpanan Aktif: Rp " + String.format("%,.0f", totSimpanan));
        lblTotSimp.setFont(new Font("Segoe UI", Font.BOLD, 14)); lblTotSimp.setForeground(colorSuccess); lblTotSimp.setBorder(new EmptyBorder(10,10,10,10));
        pnlSimp.add(lblTotSimp, BorderLayout.SOUTH);
        tabs.addTab("💰 Riwayat Simpanan", pnlSimp);

        String[] colPinjaman = {"Tanggal Pinjam", "Jenis Pinjaman", "Total Pinjaman", "Sisa Hutang", "Status"};
        DefaultTableModel modPinjaman = new DefaultTableModel(null, colPinjaman) { public boolean isCellEditable(int r, int c){return false;} };
        JTable tabPinjaman = new JTable(modPinjaman); styleTable(tabPinjaman, null);
        double totHutang = 0;
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) {
            PreparedStatement ps = conn.prepareStatement("SELECT tanggal_pinjam, jenis_pinjaman, jumlah_pinjaman, sisa_pinjaman, status FROM pinjaman WHERE nama_peminjam = ? ORDER BY tanggal_pinjam DESC");
            ps.setString(1, nama); ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                totHutang += rs.getDouble("sisa_pinjaman");
                modPinjaman.addRow(new Object[]{
                    rs.getDate(1), rs.getString(2), 
                    "Rp " + String.format("%,.0f", rs.getDouble("jumlah_pinjaman")), 
                    "Rp " + String.format("%,.0f", rs.getDouble("sisa_pinjaman")), 
                    rs.getString("status")
                });
            }
        } catch(Exception e){}
        
        JPanel pnlPinj = new JPanel(new BorderLayout());
        pnlPinj.add(new JScrollPane(tabPinjaman), BorderLayout.CENTER);
        JLabel lblTotPinj = new JLabel(" Total Tagihan Menunggak: Rp " + String.format("%,.0f", totHutang));
        lblTotPinj.setFont(new Font("Segoe UI", Font.BOLD, 14)); lblTotPinj.setForeground(colorDanger); lblTotPinj.setBorder(new EmptyBorder(10,10,10,10));
        pnlPinj.add(lblTotPinj, BorderLayout.SOUTH);
        tabs.addTab("💳 Riwayat Pinjaman & Cicilan", pnlPinj);

        d.add(tabs, BorderLayout.CENTER);

        btnCetakIndividu.addActionListener(e -> {
            try {
                MessageFormat headerFormat = new MessageFormat("Laporan Keuangan Pribadi: " + nama);
                MessageFormat footerFormat = new MessageFormat("Halaman {0} - Koperasi Kosanka");

                if (tabs.getSelectedIndex() == 0) {
                    tabSimpanan.print(JTable.PrintMode.FIT_WIDTH, headerFormat, footerFormat, true, null, true, null);
                } else if (tabs.getSelectedIndex() == 1) {
                    tabPinjaman.print(JTable.PrintMode.FIT_WIDTH, headerFormat, footerFormat, true, null, true, null);
                }
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(d, "Gagal mencetak: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        d.setVisible(true);
    }

    // ==========================================================
    // METHOD LOGIKA DATABASE & STATISTIK UMUM
    // ==========================================================
    private void refreshStatistikData() {
        if (lblValMasuk == null) return;
        double totalMasuk = 0; double totalKeluar = 0;
        
        String url = "jdbc:mysql://localhost:3306/db_koperasi_vsc";
        
        try (Connection conn = DriverManager.getConnection(url, "root", "")) {
            String sqlArus = "SELECT * FROM (" + 
                             "SELECT IF(jenis_simpanan != 'Tarik Tunai', jumlah, 0) as pemasukan, " + 
                             "IF(jenis_simpanan = 'Tarik Tunai', jumlah, 0) as pengeluaran " + 
                             "FROM simpanan " + 
                             "UNION ALL " + 
                             "SELECT 0 as pemasukan, jumlah_pinjaman as pengeluaran " + 
                             "FROM pinjaman) as arus_kas";
            ResultSet rsArus = conn.createStatement().executeQuery(sqlArus);
            while(rsArus.next()) {
                totalMasuk += rsArus.getDouble("pemasukan");
                totalKeluar += rsArus.getDouble("pengeluaran");
            }
            
            lblValMasuk.setText("Rp " + String.format("%,.0f", totalMasuk));
            lblValKeluar.setText("Rp " + String.format("%,.0f", totalKeluar));
            lblValSaldo.setText("Rp " + String.format("%,.0f", (totalMasuk - totalKeluar))); 
            trendChart.setData(totalMasuk, totalKeluar);
            topAnggotaPanel.removeAll();
            
            String sqlTop = "SELECT nama_penyetor as nama, SUM(IF(jenis_simpanan != 'Tarik Tunai', jumlah, -jumlah)) as saldo_aktif " +
                            "FROM simpanan GROUP BY nama_penyetor ORDER BY saldo_aktif DESC LIMIT 5";
            ResultSet rsTop = conn.createStatement().executeQuery(sqlTop);
            int rankCount = 1;
            while(rsTop.next()) {
                String nama = rsTop.getString("nama");
                double saldo = rsTop.getDouble("saldo_aktif");
                
                JPanel pnlRow = new JPanel(new BorderLayout(15, 0)); pnlRow.setOpaque(false); pnlRow.setBorder(new EmptyBorder(12, 10, 12, 10));
                String iconRank = (rankCount == 1) ? "🥇" : (rankCount == 2) ? "🥈" : (rankCount == 3) ? "🥉" : " " + rankCount + ". ";
                JLabel lblRank = new JLabel(iconRank); lblRank.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18)); lblRank.setForeground(colorTextLight);
                JLabel lblN = new JLabel(nama); lblN.setFont(new Font("Segoe UI", Font.BOLD, 14)); lblN.setForeground(colorTextDark);
                JLabel lblS = new JLabel("Rp " + String.format("%,.0f", saldo)); lblS.setFont(new Font("Segoe UI", Font.PLAIN, 14)); lblS.setForeground(colorSuccess);
                
                JPanel pnlLeft = new JPanel(new BorderLayout(10, 0)); pnlLeft.setOpaque(false);
                pnlLeft.add(lblRank, BorderLayout.WEST); pnlLeft.add(lblN, BorderLayout.CENTER);
                pnlRow.add(pnlLeft, BorderLayout.WEST); pnlRow.add(lblS, BorderLayout.EAST); topAnggotaPanel.add(pnlRow);
                
                JPanel line = new JPanel(); line.setBackground(new Color(235, 238, 245)); line.setPreferredSize(new Dimension(0, 1)); topAnggotaPanel.add(line);
                rankCount++;
            }
            topAnggotaPanel.revalidate(); topAnggotaPanel.repaint();
            
        } catch (Exception e) { System.out.println("Error Data Statistik: " + e.getMessage()); }
    }

    private void showFormBayarCicilan(String id, String nama, DefaultTableModel model) {
        String url = "jdbc:mysql://localhost:3306/db_koperasi_vsc";
        double sisaSaatIni = 0;
        try (Connection conn = DriverManager.getConnection(url, "root", "")) {
            PreparedStatement ps = conn.prepareStatement("SELECT sisa_pinjaman FROM pinjaman WHERE id_pinjaman = ?");
            ps.setString(1, id); ResultSet rs = ps.executeQuery();
            if(rs.next()) { sisaSaatIni = rs.getDouble("sisa_pinjaman"); }
        } catch (Exception ex) { System.out.println(ex.getMessage()); }

        if (sisaSaatIni <= 0) { JOptionPane.showMessageDialog(this, "Pinjaman ini sudah LUNAS!", "Info", JOptionPane.INFORMATION_MESSAGE); return; }

        String input = JOptionPane.showInputDialog(this, "Nama: " + nama + "\n" + "Sisa Hutang: Rp " + String.format("%,.0f", sisaSaatIni) + "\n\n" + "Masukkan Nominal Potong Gaji / Pembayaran (Rp):", "Bayar Cicilan", JOptionPane.QUESTION_MESSAGE);
        
        if (input != null && !input.trim().isEmpty()) {
            try {
                double bayar = Double.parseDouble(input);
                if (bayar <= 0) { JOptionPane.showMessageDialog(this, "Nominal harus lebih dari 0!"); return; }
                if (bayar > sisaSaatIni) bayar = sisaSaatIni; 
                double sisaBaru = sisaSaatIni - bayar; String statusBaru = (sisaBaru <= 0) ? "Lunas ✅" : "Belum Lunas ⏳";

                try (Connection conn = DriverManager.getConnection(url, "root", "")) {
                    PreparedStatement ps = conn.prepareStatement("UPDATE pinjaman SET sisa_pinjaman = ?, status = ? WHERE id_pinjaman = ?");
                    ps.setDouble(1, sisaBaru); ps.setString(2, statusBaru); ps.setString(3, id); ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Pembayaran berhasil!\nSisa hutang sekarang: Rp " + String.format("%,.0f", sisaBaru));
                    loadDataPinjaman(model); refreshStatistikData(); 
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Harap masukkan angka yang valid!"); }
        }
    }

    private void hapusDataSimpanan(String idTrx, DefaultTableModel model) {
        String url = "jdbc:mysql://localhost:3306/db_koperasi_vsc";
        try (Connection conn = DriverManager.getConnection(url, "root", "")) {
            PreparedStatement psDelete = conn.prepareStatement("DELETE FROM simpanan WHERE id_simpanan = ?"); 
            psDelete.setString(1, idTrx); psDelete.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data transaksi dihapus!"); 
            loadDataSimpanan(model); refreshStatistikData(); 
        } catch (Exception ex) {}
    }

    private double getSaldoAnggota(Connection conn, String nama) throws SQLException {
        PreparedStatement ps = conn.prepareStatement("SELECT SUM(IF(jenis_simpanan != 'Tarik Tunai', jumlah, -jumlah)) as saldo FROM simpanan WHERE nama_penyetor = ?");
        ps.setString(1, nama);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getDouble("saldo");
        return 0;
    }

    private void showFormTambahSimpanan(DefaultTableModel tableModel, boolean isSetor) {
        String judul = isSetor ? "Setor Simpanan" : "Tarik Tunai"; JDialog dialog = new JDialog(this, judul, true); dialog.setSize(400, 300); dialog.setLocationRelativeTo(this);
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 20)); panelForm.setBackground(colorCard); panelForm.setBorder(new EmptyBorder(20, 20, 20, 20));
        panelForm.add(new JLabel("Pilih Anggota:")); JComboBox<String> cmbNama = new JComboBox<>(); muatDropdownNama(cmbNama); panelForm.add(cmbNama);
        panelForm.add(new JLabel(isSetor ? "Jenis Simpanan:" : "Keterangan:")); String[] jenis = isSetor ? new String[]{"Simpanan Pokok", "Simpanan Wajib", "Simpanan Hari Raya"} : new String[]{"Tarik Tunai"}; JComboBox<String> cmbJenis = new JComboBox<>(jenis); panelForm.add(cmbJenis);
        panelForm.add(new JLabel("Jumlah (Rp):")); JTextField txtJumlah = new JTextField(); panelForm.add(txtJumlah);
        JButton btnSimpanAction = new JButton(isSetor ? "Simpan Setoran" : "Proses Tarik Tunai"); btnSimpanAction.setBackground(isSetor ? colorSuccess : colorDanger); btnSimpanAction.setForeground(Color.WHITE);
        JButton btnBatal = new JButton("Batal"); panelForm.add(btnSimpanAction); panelForm.add(btnBatal); dialog.add(panelForm);
        btnBatal.addActionListener(e -> dialog.dispose());
        btnSimpanAction.addActionListener(e -> {
            try {
                String nama = cmbNama.getSelectedItem().toString(); double jumlah = Double.parseDouble(txtJumlah.getText()); String url = "jdbc:mysql://localhost:3306/db_koperasi_vsc";
                try (Connection conn = DriverManager.getConnection(url, "root", "")) {
                    if (!isSetor) { 
                        double saldoSkrg = getSaldoAnggota(conn, nama);
                        if (saldoSkrg < jumlah) { 
                            JOptionPane.showMessageDialog(dialog, "Maaf, Saldo Tidak Cukup!\nSaldo saat ini: Rp " + String.format("%,.0f", saldoSkrg)); return; 
                        } 
                    }
                    String sqlLog = "INSERT INTO simpanan (nama_penyetor, jenis_simpanan, jumlah, tanggal_simpan) VALUES (?, ?, ?, CURRENT_DATE)"; 
                    PreparedStatement pstmtLog = conn.prepareStatement(sqlLog); pstmtLog.setString(1, nama); pstmtLog.setString(2, cmbJenis.getSelectedItem().toString()); pstmtLog.setDouble(3, jumlah); pstmtLog.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "Transaksi Berhasil!"); dialog.dispose(); loadDataSimpanan(tableModel); refreshStatistikData(); 
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage()); }
        });
        dialog.setVisible(true);
    }

    private void muatDropdownNama(JComboBox<String> cb) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { ResultSet rs = conn.createStatement().executeQuery("SELECT nama FROM anggota"); while(rs.next()) cb.addItem(rs.getString("nama")); } catch (Exception e) {}
    }

    private void loadDataAnggota(DefaultTableModel m, String k) {
        m.setRowCount(0);
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { 
            PreparedStatement ps = conn.prepareStatement("SELECT id_anggota, nama, no_hp, alamat, tanggal_daftar FROM anggota WHERE nama LIKE ?"); 
            ps.setString(1, "%"+k+"%"); ResultSet rs = ps.executeQuery(); 
            while(rs.next()) {
                String alamat = rs.getString("alamat"); if(alamat == null) alamat = "-";
                m.addRow(new Object[]{rs.getInt("id_anggota"), rs.getString("nama"), rs.getString("no_hp"), alamat, rs.getDate("tanggal_daftar")}); 
            }
        } catch (Exception e) { System.out.println("Error load anggota: " + e.getMessage()); }
    }

    private void loadDataSimpanan(DefaultTableModel m) {
        m.setRowCount(0); String query = "SELECT id_simpanan, nama_penyetor, jenis_simpanan, jumlah, tanggal_simpan FROM simpanan ORDER BY id_simpanan DESC";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { ResultSet rs = conn.createStatement().executeQuery(query); while(rs.next()) { m.addRow(new Object[]{rs.getInt("id_simpanan"), rs.getString("nama_penyetor"), rs.getString("jenis_simpanan"), "Rp "+String.format("%,.0f", rs.getDouble("jumlah")), rs.getDate("tanggal_simpan") }); } } catch (Exception e) {}
    }

    private void loadDataPinjaman(DefaultTableModel m) {
        m.setRowCount(0);
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM pinjaman ORDER BY id_pinjaman DESC");
            while(rs.next()) {
                String status = rs.getString("status"); if (status == null) status = "Belum Lunas ⏳"; 
                String jenis = "Pinjaman Jangka Pendek"; try { jenis = rs.getString("jenis_pinjaman"); if (jenis == null) jenis = "Pinjaman Jangka Pendek"; } catch(Exception ignored) {}
                double totalHutang = rs.getDouble("jumlah_pinjaman"); double sisa = rs.getDouble("sisa_pinjaman"); if (rs.wasNull()) sisa = totalHutang; double telahDibayar = totalHutang - sisa;
                m.addRow(new Object[]{ rs.getInt("id_pinjaman"), rs.getString("nama_peminjam"), jenis, "Rp "+String.format("%,.0f", totalHutang), "Rp "+String.format("%,.0f", telahDibayar), "Rp "+String.format("%,.0f", sisa), rs.getInt("lama_cicilan")+" Bln", rs.getDate("tanggal_pinjam"), status });
            }
        } catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private void deleteData(String t, String c, String v) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { PreparedStatement ps = conn.prepareStatement("DELETE FROM "+t+" WHERE "+c+" = ?"); ps.setString(1, v); ps.executeUpdate(); } catch (Exception e) {}
    }

    private void showFormTambahAnggota(DefaultTableModel tm) {
        JDialog d = new JDialog(this, "Tambah Anggota", true); d.setSize(400,300); d.setLocationRelativeTo(this);
        JPanel p = new JPanel(new GridLayout(4,2,10,20)); p.setBackground(colorCard); p.setBorder(new EmptyBorder(20,20,20,20)); 
        JTextField tN = new JTextField(), tH = new JTextField(), tA = new JTextField();
        p.add(new JLabel("Nama:")); p.add(tN); p.add(new JLabel("No HP:")); p.add(tH); p.add(new JLabel("Alamat/Profesi:")); p.add(tA); 
        JButton s = new JButton("Simpan"); s.setBackground(colorPrimary); s.setForeground(Color.WHITE); p.add(s); d.add(p);
        s.addActionListener(e -> { 
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { 
                PreparedStatement ps = conn.prepareStatement("INSERT INTO anggota (nama, no_hp, alamat, tanggal_daftar) VALUES (?,?,?,CURRENT_DATE)"); 
                ps.setString(1, tN.getText()); ps.setString(2, tH.getText()); ps.setString(3, tA.getText()); ps.executeUpdate(); 
                d.dispose(); loadDataAnggota(tm, ""); refreshStatistikData(); 
            } catch (Exception ex) { JOptionPane.showMessageDialog(d, "Error: " + ex.getMessage()); } 
        }); d.setVisible(true);
    }

    private void showFormEditAnggota(DefaultTableModel tm, String id, String namaLama, String hpLama, String alamatLama) {
        JDialog d = new JDialog(this, "Edit Data Anggota (ID: " + id + ")", true); 
        d.setSize(400, 300); 
        d.setLocationRelativeTo(this);
        
        JPanel p = new JPanel(new GridLayout(4, 2, 10, 20)); 
        p.setBackground(colorCard); 
        p.setBorder(new EmptyBorder(20, 20, 20, 20)); 
        
        JTextField tN = new JTextField(namaLama);
        JTextField tH = new JTextField(hpLama);
        JTextField tA = new JTextField(alamatLama.equals("-") ? "" : alamatLama);
        
        p.add(new JLabel("Nama Anggota:")); p.add(tN); 
        p.add(new JLabel("No HP:")); p.add(tH); 
        p.add(new JLabel("Alamat/Profesi:")); p.add(tA); 
        
        JButton btnSimpanEdit = new JButton("Simpan Perubahan"); 
        btnSimpanEdit.setBackground(colorSuccess); 
        btnSimpanEdit.setForeground(Color.WHITE); 
        
        JButton btnBatal = new JButton("Batal");
        btnBatal.setBackground(colorDanger);
        btnBatal.setForeground(Color.WHITE);
        
        p.add(btnSimpanEdit); p.add(btnBatal); 
        d.add(p);
        
        btnBatal.addActionListener(e -> d.dispose());

        btnSimpanEdit.addActionListener(e -> { 
            String namaBaru = tN.getText().trim();
            if (namaBaru.isEmpty()) {
                JOptionPane.showMessageDialog(d, "Nama tidak boleh kosong!");
                return;
            }

            String url = "jdbc:mysql://localhost:3306/db_koperasi_vsc";
            try (Connection conn = DriverManager.getConnection(url, "root", "")) { 
                conn.setAutoCommit(false);

                PreparedStatement psAnggota = conn.prepareStatement("UPDATE anggota SET nama = ?, no_hp = ?, alamat = ? WHERE id_anggota = ?");
                psAnggota.setString(1, namaBaru);
                psAnggota.setString(2, tH.getText());
                psAnggota.setString(3, tA.getText());
                psAnggota.setString(4, id);
                psAnggota.executeUpdate();

                if (!namaLama.equals(namaBaru)) {
                    PreparedStatement psSimpanan = conn.prepareStatement("UPDATE simpanan SET nama_penyetor = ? WHERE nama_penyetor = ?");
                    psSimpanan.setString(1, namaBaru);
                    psSimpanan.setString(2, namaLama);
                    psSimpanan.executeUpdate();

                    PreparedStatement psPinjaman = conn.prepareStatement("UPDATE pinjaman SET nama_peminjam = ? WHERE nama_peminjam = ?");
                    psPinjaman.setString(1, namaBaru);
                    psPinjaman.setString(2, namaLama);
                    psPinjaman.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(d, "Data berhasil diperbarui!");
                d.dispose(); 
                
                loadDataAnggota(tm, ""); 
                refreshStatistikData(); 
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(d, "Gagal mengedit data: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
            } 
        }); 
        
        d.setVisible(true);
    }

    private void showFormTambahPinjaman(DefaultTableModel tm) {
        JDialog d = new JDialog(this, "Data Pinjaman / Piutang Baru", true); d.setSize(450,350); d.setLocationRelativeTo(this);
        JPanel p = new JPanel(new GridLayout(5,2,10,15)); p.setBackground(colorCard); p.setBorder(new EmptyBorder(20,20,20,20)); JComboBox<String> cb = new JComboBox<>(); muatDropdownNama(cb);
        String[] jenisP = {"Pinjaman Jangka Pendek", "Pinjaman Jangka Panjang", "Piutang Barang / Minus", "Piutang Belanja Koperasi"}; JComboBox<String> cmbJenisP = new JComboBox<>(jenisP); JTextField tJ = new JTextField(), tL = new JTextField();
        p.add(new JLabel("Nama Anggota:")); p.add(cb); p.add(new JLabel("Jenis Transaksi:")); p.add(cmbJenisP); p.add(new JLabel("Jumlah (Rp):")); p.add(tJ); p.add(new JLabel("Lama (Bln):")); p.add(tL);
        JButton s = new JButton("Simpan"); s.setBackground(new Color(243, 156, 18)); s.setForeground(Color.WHITE); p.add(s); JButton b = new JButton("Batal"); b.setBackground(colorDanger); b.setForeground(Color.WHITE); p.add(b); d.add(p);
        b.addActionListener(e -> d.dispose()); 
        s.addActionListener(e -> { 
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { 
                PreparedStatement ps = conn.prepareStatement("INSERT INTO pinjaman (nama_peminjam, jenis_pinjaman, jumlah_pinjaman, sisa_pinjaman, lama_cicilan, tanggal_pinjam, status) VALUES (?,?,?,?,?,CURRENT_DATE, 'Belum Lunas ⏳')"); 
                ps.setString(1, cb.getSelectedItem().toString()); ps.setString(2, cmbJenisP.getSelectedItem().toString()); 
                double jumlah = Double.parseDouble(tJ.getText()); ps.setDouble(3, jumlah); ps.setDouble(4, jumlah); ps.setInt(5, Integer.parseInt(tL.getText())); 
                ps.executeUpdate(); d.dispose(); loadDataPinjaman(tm); refreshStatistikData(); 
            } catch (Exception ex) { JOptionPane.showMessageDialog(d, "Error: Pastikan Jumlah/Lama berupa angka!"); } 
        }); d.setVisible(true);
    }

    private void styleTable(JTable t, int[] w) {
        t.setRowHeight(45); t.setFont(new Font("Segoe UI Emoji", 0, 14)); t.setShowVerticalLines(false); t.setSelectionBackground(new Color(233, 237, 247));
        JTableHeader h = t.getTableHeader(); h.setPreferredSize(new Dimension(100, 45));
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() { public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) { JLabel l = (JLabel) super.getTableCellRendererComponent(t,v,s,f,r,c); l.setBorder(new EmptyBorder(0,15,0,15)); return l; } };
        for(int i=0; i<t.getColumnCount(); i++) { t.getColumnModel().getColumn(i).setCellRenderer(r); if(w != null && i < w.length) t.getColumnModel().getColumn(i).setPreferredWidth(w[i]); }
    }

    private JButton createMenuButton(String t) {
        JButton b = new JButton(t); b.setFont(new Font("Segoe UI Emoji", 1, 15)); b.setForeground(colorTextLight); b.setBackground(colorSidebar); b.setHorizontalAlignment(2); b.setPreferredSize(new Dimension(210, 45));
        b.setBorder(new EmptyBorder(0, 20, 0, 0)); b.setFocusPainted(false); b.setContentAreaFilled(false); b.setOpaque(true); b.setBorderPainted(false); b.setCursor(new Cursor(12));
        b.addMouseListener(new MouseAdapter() { public void mouseEntered(MouseEvent e) { b.setBackground(new Color(25, 40, 90)); b.setForeground(Color.WHITE); } public void mouseExited(MouseEvent e) { b.setBackground(colorSidebar); b.setForeground(colorTextLight); } }); return b;
    }

    class RoundedPanel extends JPanel {
        private int r; public RoundedPanel(int r) { this.r = r; setOpaque(false); }
        protected void paintComponent(Graphics g) { Graphics2D g2 = (Graphics2D) g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g2.setColor(getBackground()); g2.fillRoundRect(0, 0, getWidth(), getHeight(), r, r); }
    }

    class TrendChartPanel extends JPanel {
        private double masuk = 0, keluar = 0;
        public void setData(double masuk, double keluar) { this.masuk = masuk; this.keluar = keluar; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2 = (Graphics2D) g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth(); int height = getHeight(); int padding = 45; 
            g2.setColor(new Color(250, 251, 255)); g2.fillRect(0, 0, width, height);
            g2.setColor(new Color(230, 235, 245)); g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{5}, 0)); 
            for (int i = 0; i <= 4; i++) { int y = padding + i * ((height - padding * 2) / 4); g2.drawLine(padding, y, width - padding, y); }
            int[] xPoints = {padding, width / 4, width / 2, (width * 3) / 4, width - padding};
            double baseM = masuk == 0 ? 100 : masuk; double baseK = keluar == 0 ? 50 : keluar; double maxVal = Math.max(baseM, baseK) * 1.5;
            int[] yMasuk = { height - padding - (int)((baseM * 0.4 / maxVal) * (height - padding*2)), height - padding - (int)((baseM * 0.9 / maxVal) * (height - padding*2)), height - padding - (int)((baseM * 0.5 / maxVal) * (height - padding*2)), height - padding - (int)((baseM * 1.0 / maxVal) * (height - padding*2)), height - padding - (int)((baseM * 0.8 / maxVal) * (height - padding*2)) };
            int[] yKeluar = { height - padding - (int)((baseK * 0.3 / maxVal) * (height - padding*2)), height - padding - (int)((baseK * 0.6 / maxVal) * (height - padding*2)), height - padding - (int)((baseK * 0.4 / maxVal) * (height - padding*2)), height - padding - (int)((baseK * 0.8 / maxVal) * (height - padding*2)), height - padding - (int)((baseK * 0.5 / maxVal) * (height - padding*2)) };
            drawSmoothCurve(g2, xPoints, yMasuk, new Color(67, 24, 255), padding, height); drawSmoothCurve(g2, xPoints, yKeluar, new Color(220, 53, 69), padding, height);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12)); g2.setColor(new Color(67, 24, 255)); g2.fillOval(width/2 - 65, 10, 10, 10); g2.setColor(new Color(43, 54, 116)); g2.drawString("Pemasukan", width/2 - 50, 20);
            g2.setColor(new Color(220, 53, 69)); g2.fillOval(width/2 + 35, 10, 10, 10); g2.setColor(new Color(43, 54, 116)); g2.drawString("Pengeluaran", width/2 + 50, 20);
        }

        private void drawSmoothCurve(Graphics2D g2, int[] x, int[] y, Color color, int padding, int height) {
            java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double(); path.moveTo(x[0], y[0]);
            for (int i = 0; i < x.length - 1; i++) { double ctrlX = x[i] + (x[i + 1] - x[i]) / 2.0; path.curveTo(ctrlX, y[i], ctrlX, y[i + 1], x[i + 1], y[i + 1]); }
            java.awt.geom.Path2D.Double fillPath = (java.awt.geom.Path2D.Double) path.clone(); fillPath.lineTo(x[x.length - 1], height - padding); fillPath.lineTo(x[0], height - padding); fillPath.closePath();
            GradientPaint gp = new GradientPaint(0, padding, new Color(color.getRed(), color.getGreen(), color.getBlue(), 60), 0, height - padding, new Color(color.getRed(), color.getGreen(), color.getBlue(), 5));
            g2.setPaint(gp); g2.fill(fillPath); g2.setColor(color); g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g2.draw(path);
            for (int i = 0; i < x.length; i++) { g2.setColor(Color.WHITE); g2.fillOval(x[i] - 5, y[i] - 5, 10, 10); g2.setColor(color); g2.setStroke(new BasicStroke(2.5f)); g2.drawOval(x[i] - 5, y[i] - 5, 10, 10); }
        }
    }
}