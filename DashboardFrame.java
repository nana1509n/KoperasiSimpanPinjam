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
    
    // Variabel untuk update Statistik
    private JLabel lblValMasuk, lblValKeluar, lblValSaldo;
    private TrendChartPanel trendChart;
    private JPanel topAnggotaPanel;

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

    public DashboardFrame() {
        setTitle("Dashboard - Koperasi Kosanka");
        setSize(1300, 750); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(colorSidebar);
        sidebar.setPreferredSize(new Dimension(240, 700));
        sidebar.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 15));
        sidebar.setBorder(new EmptyBorder(30, 0, 0, 0));

        JLabel lblLogo = new JLabel("MENU UTAMA");
        lblLogo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
        lblLogo.setForeground(colorTextLight);
        lblLogo.setBorder(new EmptyBorder(0, 0, 30, 0));
        sidebar.add(lblLogo);

        JButton btnHome = createMenuButton("🏠  Beranda");
        JButton btnStatistik = createMenuButton("📈  Statistik");
        JButton btnAnggota = createMenuButton("👥  Data Anggota");
        JButton btnSimpanan = createMenuButton("💰  Simpanan");
        JButton btnPinjaman = createMenuButton("💳  Pinjaman / Piutang");
        JButton btnLaporan = createMenuButton("📊  Laporan Kas");
        JButton btnLogout = createMenuButton("🚪  Keluar");

        sidebar.add(btnHome);
        sidebar.add(btnStatistik);
        sidebar.add(btnAnggota);
        sidebar.add(btnSimpanan);
        sidebar.add(btnPinjaman);
        sidebar.add(btnLaporan);
        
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
        
        btnStatistik.addActionListener(e -> {
            refreshStatistikData();
            cardLayout.show(mainContent, "STATISTIK");
        });

        btnAnggota.addActionListener(e -> cardLayout.show(mainContent, "ANGGOTA"));
        btnSimpanan.addActionListener(e -> cardLayout.show(mainContent, "SIMPANAN"));
        btnPinjaman.addActionListener(e -> cardLayout.show(mainContent, "PINJAMAN"));
        btnLaporan.addActionListener(e -> cardLayout.show(mainContent, "LAPORAN"));
        
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(null, "Yakin ingin keluar?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        add(sidebar, BorderLayout.WEST);
        add(mainContent, BorderLayout.CENTER);

        refreshStatistikData(); 
    }

    // ==========================================================
    // HALAMAN 1: BERANDA (HOME)
    // ==========================================================
    private JPanel createHomePanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        RoundedPanel card = new RoundedPanel(30); 
        card.setBackground(colorCard);
        card.setLayout(new GridBagLayout());

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false); 

        JLabel lblKOSANKA = new JLabel("K O S A N K A");
        lblKOSANKA.setFont(new Font("Segoe UI", Font.BOLD, 85));
        lblKOSANKA.setForeground(colorSidebar);
        lblKOSANKA.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("PONDOK PESANTREN TARBIYAH ISLAMIYAH MTs NEGERI 1 PURWAKARTA");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 18)); 
        lblSub.setForeground(colorTextLight);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        textPanel.add(lblKOSANKA);
        textPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        textPanel.add(lblSub);

        card.add(textPanel);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    // ==========================================================
    // HALAMAN 2: STATISTIK (DASHBOARD GRAFIK)
    // ==========================================================
    private JPanel createStatistikPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(20, 20));
        wrapper.setOpaque(false);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false); 
        JLabel lblTitle = new JLabel("System Overview");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(colorTextDark);
        headerPanel.add(lblTitle);
        wrapper.add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(20, 20));
        centerPanel.setOpaque(false);

        // Cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(0, 110));

        lblValMasuk = new JLabel("Rp 0");
        cardsPanel.add(createSummaryCard("TOTAL PEMASUKAN", lblValMasuk, colorSuccess, "📈"));

        lblValKeluar = new JLabel("Rp 0");
        cardsPanel.add(createSummaryCard("TOTAL PENGELUARAN", lblValKeluar, colorDanger, "📉"));

        lblValSaldo = new JLabel("Rp 0");
        cardsPanel.add(createSummaryCard("SALDO KAS KOPERASI", lblValSaldo, colorPurple, "💰"));

        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        // Chart
        RoundedPanel chartWrapper = new RoundedPanel(20);
        chartWrapper.setBackground(colorCard);
        chartWrapper.setLayout(new BorderLayout());
        chartWrapper.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblChartTitle = new JLabel("Statistik Arus Kas");
        lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblChartTitle.setForeground(colorTextDark);
        chartWrapper.add(lblChartTitle, BorderLayout.NORTH);

        trendChart = new TrendChartPanel();
        chartWrapper.add(trendChart, BorderLayout.CENTER);

        centerPanel.add(chartWrapper, BorderLayout.CENTER);
        wrapper.add(centerPanel, BorderLayout.CENTER);

        // Right Panel (Anggota Top 5)
        RoundedPanel rightPanel = new RoundedPanel(20);
        rightPanel.setBackground(colorCard);
        rightPanel.setPreferredSize(new Dimension(340, 0));
        rightPanel.setLayout(new BorderLayout());
        rightPanel.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel lblTopTitle = new JLabel("Top 5 Saldo Terbanyak");
        lblTopTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTopTitle.setForeground(colorTextDark);
        lblTopTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        rightPanel.add(lblTopTitle, BorderLayout.NORTH);

        topAnggotaPanel = new JPanel();
        topAnggotaPanel.setLayout(new BoxLayout(topAnggotaPanel, BoxLayout.Y_AXIS));
        topAnggotaPanel.setBackground(colorCard); 

        JScrollPane scrollAnggota = new JScrollPane(topAnggotaPanel);
        scrollAnggota.setBorder(BorderFactory.createEmptyBorder());
        scrollAnggota.getViewport().setBackground(colorCard);
        scrollAnggota.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        rightPanel.add(scrollAnggota, BorderLayout.CENTER);
        wrapper.add(rightPanel, BorderLayout.EAST);

        return wrapper;
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel, Color iconColor, String icon) {
        RoundedPanel card = new RoundedPanel(20);
        card.setBackground(colorCard);
        
        // GridBagLayout otomatis meletakkan komponen di tengah (center alignment)
        card.setLayout(new GridBagLayout()); 

        // Panel bungkus untuk ikon dan teks biar sejajar menyamping
        JPanel innerContent = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        innerContent.setOpaque(false);

        // Kotak warna-warni untuk ikon
        RoundedPanel iconBox = new RoundedPanel(15);
        iconBox.setBackground(iconColor);
        iconBox.setPreferredSize(new Dimension(65, 65));
        iconBox.setLayout(new GridBagLayout());
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        lblIcon.setForeground(Color.WHITE);
        iconBox.add(lblIcon);

        // Bagian Teks (Angka & Judul)
        JPanel textPanel = new JPanel();
        // Pakai GridLayout biar teks dipaksa tampil dan gak ilang lagi
        textPanel.setLayout(new GridLayout(2, 1, 0, 2)); 
        textPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(colorTextLight);

        // Settingan font label angka
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(colorTextDark);

        textPanel.add(valueLabel);
        textPanel.add(lblTitle);

        innerContent.add(iconBox);
        innerContent.add(textPanel);

        // Masukkan semua ke dalam card
        card.add(innerContent);
        
        return card;
    }

    // ==========================================================
    // HALAMAN 3-6: CRUD (ANGGOTA, SIMPANAN, PINJAMAN, LAPORAN)
    // ==========================================================
    private JPanel createAnggotaPanel() {
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false);
        RoundedPanel card = new RoundedPanel(25); card.setBackground(colorCard); card.setLayout(new BorderLayout(0, 20)); card.setBorder(new EmptyBorder(25, 25, 25, 25));
        JPanel topPanel = new JPanel(new BorderLayout()); topPanel.setOpaque(false); 
        JLabel lblTitle = new JLabel("Data Anggota Koperasi"); lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22)); lblTitle.setForeground(colorTextDark); topPanel.add(lblTitle, BorderLayout.WEST); 
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actionPanel.setOpaque(false);
        JTextField txtSearch = new JTextField(15); txtSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        JButton btnSearch = new JButton("🔍 Cari"); btnSearch.setBackground(new Color(41, 128, 185)); btnSearch.setForeground(Color.WHITE);
        JButton btnHapus = new JButton("🗑 Hapus"); btnHapus.setBackground(colorDanger); btnHapus.setForeground(Color.WHITE);
        JButton btnTambah = new JButton("+ Tambah Baru"); btnTambah.setBackground(colorPrimary); btnTambah.setForeground(Color.WHITE);
        actionPanel.add(txtSearch); actionPanel.add(btnSearch); actionPanel.add(btnHapus); actionPanel.add(btnTambah);
        topPanel.add(actionPanel, BorderLayout.EAST); card.add(topPanel, BorderLayout.NORTH);
        
        String[] kolom = {"ID", "Nama Anggota", "No HP", "Saldo Utama", "Tgl Daftar"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        }; 
        JTable table = new JTable(model); styleTable(table, new int[]{50, 250, 150, 180, 120});
        loadDataAnggota(model, "");
        
        btnSearch.addActionListener(e -> loadDataAnggota(model, txtSearch.getText())); 
        btnTambah.addActionListener(e -> showFormTambahAnggota(model));
        btnHapus.addActionListener(e -> { 
            int row = table.getSelectedRow(); 
            if (row != -1) { 
                String id = model.getValueAt(row, 0).toString(); 
                if (JOptionPane.showConfirmDialog(null, "Hapus data anggota ini?") == JOptionPane.YES_OPTION) { 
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
        JButton btnHapus = new JButton("🗑 Hapus"); btnHapus.setBackground(colorSecondary); btnHapus.setForeground(Color.WHITE);
        JButton btnTarik = new JButton("💸 Tarik Tunai"); btnTarik.setBackground(colorDanger); btnTarik.setForeground(Color.WHITE);
        JButton btnSetor = new JButton("+ Setor Simpanan"); btnSetor.setBackground(colorSuccess); btnSetor.setForeground(Color.WHITE);
        actionPanel.add(btnHapus); actionPanel.add(btnTarik); actionPanel.add(btnSetor);
        topPanel.add(actionPanel, BorderLayout.EAST); card.add(topPanel, BorderLayout.NORTH);
        
        String[] kolom = {"ID Trx", "Nama Penyetor", "Jenis Transaksi", "Jml Transaksi", "Tgl Transaksi", "Sisa Saldo (Now)"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        }; 
        JTable table = new JTable(model); styleTable(table, new int[]{50, 180, 160, 120, 100, 140});
        loadDataSimpanan(model);
        
        btnSetor.addActionListener(e -> showFormTambahSimpanan(model, true)); 
        btnTarik.addActionListener(e -> showFormTambahSimpanan(model, false)); 
        btnHapus.addActionListener(e -> { 
            int row = table.getSelectedRow(); 
            if (row != -1) { 
                String idTrx = model.getValueAt(row, 0).toString(); 
                if (JOptionPane.showConfirmDialog(null, "Yakin hapus transaksi ini? Saldo anggota akan disesuaikan otomatis kembali.", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) { 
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
        JButton btnHapus = new JButton("🗑 Hapus"); btnHapus.setBackground(colorDanger); btnHapus.setForeground(Color.WHITE);
        JButton btnTambah = new JButton("+ Tambah Data"); btnTambah.setBackground(new Color(243, 156, 18)); btnTambah.setForeground(Color.WHITE);
        actionPanel.add(lblHint); actionPanel.add(btnHapus); actionPanel.add(btnTambah);
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); top.add(lblTitle, BorderLayout.WEST); top.add(actionPanel, BorderLayout.EAST); card.add(top, BorderLayout.NORTH);
        
        String[] kolom = {"ID", "Nama Anggota", "Jenis Transaksi", "Total Hutang", "Telah Dibayar", "Sisa Hutang", "Lama", "Tanggal", "Status"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        }; 
        JTable table = new JTable(model); 
        styleTable(table, new int[]{40, 140, 150, 110, 110, 110, 60, 90, 110}); 
        
        loadDataPinjaman(model);

        btnTambah.addActionListener(e -> showFormTambahPinjaman(model));
        btnHapus.addActionListener(e -> { 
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
                if (e.getClickCount() == 2) { 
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

    private JPanel createLaporanPanel() {
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false);
        RoundedPanel card = new RoundedPanel(25); card.setBackground(colorCard); card.setLayout(new BorderLayout(0, 20)); card.setBorder(new EmptyBorder(25, 25, 25, 25));
        JPanel topPanel = new JPanel(new BorderLayout()); topPanel.setOpaque(false); 
        JLabel lblTitle = new JLabel("Laporan Arus Kas Koperasi"); lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22)); lblTitle.setForeground(colorTextDark); topPanel.add(lblTitle, BorderLayout.WEST); 
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); filterPanel.setOpaque(false);
        JLabel lblFilter = new JLabel("Pilih Periode: "); lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 14));
        String[] periode = {"Semua Waktu", "Minggu Ini", "Bulan Ini", "Tahun Ini"}; JComboBox<String> cmbPeriode = new JComboBox<>(periode);
        JButton btnCetak = new JButton("🖨 Cetak PDF"); btnCetak.setBackground(new Color(52, 73, 94)); btnCetak.setForeground(Color.WHITE);
        filterPanel.add(lblFilter); filterPanel.add(cmbPeriode); filterPanel.add(btnCetak); topPanel.add(filterPanel, BorderLayout.EAST); card.add(topPanel, BorderLayout.NORTH);
        
        String[] kolom = {"Tanggal", "Kategori", "Keterangan", "Pemasukan (Rp)", "Pengeluaran (Rp)"};
        DefaultTableModel model = new DefaultTableModel(null, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        }; 
        JTable table = new JTable(model); styleTable(table, new int[]{100, 150, 250, 150, 150});
        JScrollPane scrollPane = new JScrollPane(table); scrollPane.setBorder(BorderFactory.createEmptyBorder()); scrollPane.getViewport().setBackground(colorCard); card.add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 10)); bottomPanel.setOpaque(false);
        JLabel lblTotalMasuk = new JLabel("Total Pemasukan: Rp 0"); lblTotalMasuk.setFont(new Font("Segoe UI", Font.BOLD, 16)); lblTotalMasuk.setForeground(colorSuccess);
        JLabel lblTotalKeluar = new JLabel("Total Pengeluaran: Rp 0"); lblTotalKeluar.setFont(new Font("Segoe UI", Font.BOLD, 16)); lblTotalKeluar.setForeground(colorDanger);
        bottomPanel.add(lblTotalMasuk); bottomPanel.add(lblTotalKeluar); card.add(bottomPanel, BorderLayout.SOUTH);
        
        loadDataLaporan(model, "Semua Waktu", lblTotalMasuk, lblTotalKeluar);
        
        cmbPeriode.addActionListener(e -> { String pilihan = cmbPeriode.getSelectedItem().toString(); loadDataLaporan(model, pilihan, lblTotalMasuk, lblTotalKeluar); });
        
        btnCetak.addActionListener(e -> { 
            try {
                String judulHeader = "Laporan Arus Kas Kosanka - " + cmbPeriode.getSelectedItem().toString();
                MessageFormat header = new MessageFormat(judulHeader);
                MessageFormat footer = new MessageFormat("Halaman {0}");
                boolean success = table.print(JTable.PrintMode.FIT_WIDTH, header, footer, true, null, true, null);
                if (success) JOptionPane.showMessageDialog(this, "Berhasil mencetak laporan!", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) { JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        });
        
        wrapper.add(card, BorderLayout.CENTER); return wrapper;
    }

    // ==========================================================
    // METHOD LOGIKA DATABASE
    // ==========================================================
    private void loadDataLaporan(DefaultTableModel model, String periode, JLabel lblMasuk, JLabel lblKeluar) {
        model.setRowCount(0); double totalMasuk = 0; double totalKeluar = 0; String filterSql = "";
        if (periode.equals("Minggu Ini")) { filterSql = " WHERE YEARWEEK(tgl, 1) = YEARWEEK(CURRENT_DATE(), 1)"; } else if (periode.equals("Bulan Ini")) { filterSql = " WHERE MONTH(tgl) = MONTH(CURRENT_DATE()) AND YEAR(tgl) = YEAR(CURRENT_DATE())"; } else if (periode.equals("Tahun Ini")) { filterSql = " WHERE YEAR(tgl) = YEAR(CURRENT_DATE())"; }
        String sql = "SELECT * FROM (" + "SELECT tanggal_simpan as tgl, 'Simpanan' as kategori, CONCAT(nama_penyetor, ' - ', jenis_simpanan) as ket, " + "IF(jenis_simpanan != 'Tarik Tunai', jumlah, 0) as pemasukan, " + "IF(jenis_simpanan = 'Tarik Tunai', jumlah, 0) as pengeluaran " + "FROM simpanan " + "UNION ALL " + "SELECT tanggal_pinjam as tgl, 'Pinjaman/Piutang' as kategori, CONCAT(nama_peminjam, ' - ', jenis_pinjaman) as ket, " + "0 as pemasukan, jumlah_pinjaman as pengeluaran " + "FROM pinjaman" + ") as arus_kas " + filterSql + " ORDER BY tgl DESC";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) {
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while(rs.next()) { 
                double masuk = rs.getDouble("pemasukan"); double keluar = rs.getDouble("pengeluaran"); totalMasuk += masuk; totalKeluar += keluar;
                model.addRow(new Object[]{ rs.getDate("tgl"), rs.getString("kategori"), rs.getString("ket"), masuk == 0 ? "-" : "Rp " + String.format("%,.0f", masuk), keluar == 0 ? "-" : "Rp " + String.format("%,.0f", keluar) });
            }
            lblMasuk.setText("Total Pemasukan: Rp " + String.format("%,.0f", totalMasuk)); lblKeluar.setText("Total Pengeluaran: Rp " + String.format("%,.0f", totalKeluar));
        } catch (Exception e) {}
    }

    private void refreshStatistikData() {
        if (lblValMasuk == null) return;
        double totalMasuk = 0;
        double totalKeluar = 0;
        double saldoKas = 0;
        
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
            
            ResultSet rsSaldo = conn.createStatement().executeQuery("SELECT SUM(saldo_utama) as total FROM anggota");
            if(rsSaldo.next()) saldoKas = rsSaldo.getDouble("total");
            
            lblValMasuk.setText("Rp " + String.format("%,.0f", totalMasuk));
            lblValKeluar.setText("Rp " + String.format("%,.0f", totalKeluar));
            lblValSaldo.setText("Rp " + String.format("%,.0f", saldoKas));
            
            trendChart.setData(totalMasuk, totalKeluar);

            topAnggotaPanel.removeAll();
            
            // --- LOGIKA MENAMPILKAN TOP 5 ANGGOTA DENGAN LEADERBOARD STYLE ---
            ResultSet rsTop = conn.createStatement().executeQuery("SELECT nama, saldo_utama FROM anggota ORDER BY saldo_utama DESC LIMIT 5");
            int rankCount = 1;
            while(rsTop.next()) {
                String nama = rsTop.getString("nama");
                double saldo = rsTop.getDouble("saldo_utama");
                
                JPanel pnlRow = new JPanel(new BorderLayout(15, 0));
                pnlRow.setOpaque(false);
                pnlRow.setBorder(new EmptyBorder(12, 10, 12, 10));
                
                // Menentukan ikon medali berdasarkan rank
                String iconRank = (rankCount == 1) ? "🥇" : (rankCount == 2) ? "🥈" : (rankCount == 3) ? "🥉" : " " + rankCount + ". ";
                JLabel lblRank = new JLabel(iconRank);
                lblRank.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
                lblRank.setForeground(colorTextLight);
                
                JLabel lblN = new JLabel(nama);
                lblN.setFont(new Font("Segoe UI", Font.BOLD, 14));
                lblN.setForeground(colorTextDark);
                
                JLabel lblS = new JLabel("Rp " + String.format("%,.0f", saldo));
                lblS.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                lblS.setForeground(colorSuccess);
                
                JPanel pnlLeft = new JPanel(new BorderLayout(10, 0));
                pnlLeft.setOpaque(false);
                pnlLeft.add(lblRank, BorderLayout.WEST);
                pnlLeft.add(lblN, BorderLayout.CENTER);
                
                pnlRow.add(pnlLeft, BorderLayout.WEST);
                pnlRow.add(lblS, BorderLayout.EAST);
                topAnggotaPanel.add(pnlRow);
                
                JPanel line = new JPanel();
                line.setBackground(new Color(235, 238, 245));
                line.setPreferredSize(new Dimension(0, 1));
                topAnggotaPanel.add(line);
                
                rankCount++;
            }
            topAnggotaPanel.revalidate();
            topAnggotaPanel.repaint();
            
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
                if (bayar < 0) { JOptionPane.showMessageDialog(this, "Nominal tidak boleh minus!"); return; }
                if (bayar > sisaSaatIni) bayar = sisaSaatIni; 
                double sisaBaru = sisaSaatIni - bayar; String statusBaru = (sisaBaru <= 0) ? "Lunas ✅" : "Belum Lunas ⏳";

                try (Connection conn = DriverManager.getConnection(url, "root", "")) {
                    PreparedStatement ps = conn.prepareStatement("UPDATE pinjaman SET sisa_pinjaman = ?, status = ? WHERE id_pinjaman = ?");
                    ps.setDouble(1, sisaBaru); ps.setString(2, statusBaru); ps.setString(3, id); ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Pembayaran berhasil!\nSisa hutang sekarang: Rp " + String.format("%,.0f", sisaBaru));
                    loadDataPinjaman(model); refreshStatistikData(); 
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Harap masukkan angka yang valid tanpa titik/koma!"); }
        }
    }

    private void hapusDataSimpanan(String idTrx, DefaultTableModel model) {
        String url = "jdbc:mysql://localhost:3306/db_koperasi_vsc";
        try (Connection conn = DriverManager.getConnection(url, "root", "")) {
            conn.setAutoCommit(false); 
            PreparedStatement psCek = conn.prepareStatement("SELECT nama_penyetor, jenis_simpanan, jumlah FROM simpanan WHERE id_simpanan = ?"); psCek.setString(1, idTrx); ResultSet rs = psCek.executeQuery();
            if (rs.next()) {
                String nama = rs.getString("nama_penyetor"); String jenis = rs.getString("jenis_simpanan"); double jumlah = rs.getDouble("jumlah");
                String sqlUpdate = jenis.equals("Tarik Tunai") ? "UPDATE anggota SET saldo_utama = saldo_utama + ? WHERE nama = ?" : "UPDATE anggota SET saldo_utama = saldo_utama - ? WHERE nama = ?";
                PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate); psUpdate.setDouble(1, jumlah); psUpdate.setString(2, nama); psUpdate.executeUpdate();
                PreparedStatement psDelete = conn.prepareStatement("DELETE FROM simpanan WHERE id_simpanan = ?"); psDelete.setString(1, idTrx); psDelete.executeUpdate();
                conn.commit(); JOptionPane.showMessageDialog(this, "Data dihapus. Saldo otomatis disesuaikan!"); loadDataSimpanan(model); refreshStatistikData(); 
            }
        } catch (Exception ex) {}
    }

    private void showFormTambahSimpanan(DefaultTableModel tableModel, boolean isSetor) {
        String judul = isSetor ? "Setor Simpanan" : "Tarik Tunai"; JDialog dialog = new JDialog(this, judul, true); dialog.setSize(400, 300); dialog.setLocationRelativeTo(this);
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 20)); panelForm.setBackground(colorCard); panelForm.setBorder(new EmptyBorder(20, 20, 20, 20));
        panelForm.add(new JLabel("Pilih Anggota:")); JComboBox<String> cmbNama = new JComboBox<>(); muatDropdownNama(cmbNama); panelForm.add(cmbNama);
        panelForm.add(new JLabel(isSetor ? "Jenis Simpanan:" : "Keterangan:")); String[] jenis = isSetor ? new String[]{"Simpanan Pokok", "Simpanan Wajib", "Simpanan Hari Raya"} : new String[]{"Tarik Tunai"}; JComboBox<String> cmbJenis = new JComboBox<>(jenis); panelForm.add(cmbJenis);
        panelForm.add(new JLabel("Jumlah (Rp):")); JTextField txtJumlah = new JTextField(); panelForm.add(txtJumlah);
        JButton btnSimpan = new JButton(isSetor ? "Simpan Setoran" : "Proses Tarik Tunai"); btnSimpan.setBackground(isSetor ? colorSuccess : colorDanger); btnSimpan.setForeground(Color.WHITE);
        JButton btnBatal = new JButton("Batal"); panelForm.add(btnSimpan); panelForm.add(btnBatal); dialog.add(panelForm);
        btnBatal.addActionListener(e -> dialog.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String nama = cmbNama.getSelectedItem().toString(); double jumlah = Double.parseDouble(txtJumlah.getText()); String url = "jdbc:mysql://localhost:3306/db_koperasi_vsc";
                try (Connection conn = DriverManager.getConnection(url, "root", "")) {
                    conn.setAutoCommit(false); 
                    if (!isSetor) { PreparedStatement psCek = conn.prepareStatement("SELECT saldo_utama FROM anggota WHERE nama = ?"); psCek.setString(1, nama); ResultSet rs = psCek.executeQuery(); if (rs.next()) { double saldoSkrg = rs.getDouble("saldo_utama"); if (saldoSkrg < jumlah) { JOptionPane.showMessageDialog(dialog, "Maaf, Saldo Tidak Cukup!\nSaldo saat ini: Rp " + String.format("%,.0f", saldoSkrg)); return; } } }
                    String sqlUpdate = isSetor ? "UPDATE anggota SET saldo_utama = saldo_utama + ? WHERE nama = ?" : "UPDATE anggota SET saldo_utama = saldo_utama - ? WHERE nama = ?"; PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate); pstmtUpdate.setDouble(1, jumlah); pstmtUpdate.setString(2, nama); pstmtUpdate.executeUpdate();
                    String sqlLog = "INSERT INTO simpanan (nama_penyetor, jenis_simpanan, jumlah, tanggal_simpan) VALUES (?, ?, ?, CURRENT_DATE)"; PreparedStatement pstmtLog = conn.prepareStatement(sqlLog); pstmtLog.setString(1, nama); pstmtLog.setString(2, cmbJenis.getSelectedItem().toString()); pstmtLog.setDouble(3, jumlah); pstmtLog.executeUpdate();
                    conn.commit(); JOptionPane.showMessageDialog(dialog, "Transaksi Berhasil!"); dialog.dispose(); loadDataSimpanan(tableModel); refreshStatistikData(); 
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
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { PreparedStatement ps = conn.prepareStatement("SELECT * FROM anggota WHERE nama LIKE ?"); ps.setString(1, "%"+k+"%"); ResultSet rs = ps.executeQuery(); while(rs.next()) m.addRow(new Object[]{rs.getInt("id_anggota"), rs.getString("nama"), rs.getString("no_hp"), "Rp "+String.format("%,.0f", rs.getDouble("saldo_utama")), rs.getDate("tanggal_daftar")}); } catch (Exception e) {}
    }

    private void loadDataSimpanan(DefaultTableModel m) {
        m.setRowCount(0); String query = "SELECT s.id_simpanan, s.nama_penyetor, s.jenis_simpanan, s.jumlah, s.tanggal_simpan, a.saldo_utama FROM simpanan s LEFT JOIN anggota a ON s.nama_penyetor = a.nama ORDER BY s.id_simpanan DESC";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { ResultSet rs = conn.createStatement().executeQuery(query); while(rs.next()) { double sisaSaldo = rs.getDouble("saldo_utama"); if (rs.wasNull()) sisaSaldo = 0; m.addRow(new Object[]{rs.getInt("id_simpanan"), rs.getString("nama_penyetor"), rs.getString("jenis_simpanan"), "Rp "+String.format("%,.0f", rs.getDouble("jumlah")), rs.getDate("tanggal_simpan"), "Rp "+String.format("%,.0f", sisaSaldo) }); } } catch (Exception e) {}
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
        JPanel p = new JPanel(new GridLayout(4,2,10,20)); p.setBackground(colorCard); p.setBorder(new EmptyBorder(20,20,20,20)); JTextField tN = new JTextField(), tH = new JTextField(), tS = new JTextField();
        p.add(new JLabel("Nama:")); p.add(tN); p.add(new JLabel("No HP:")); p.add(tH); p.add(new JLabel("Saldo Awal:")); p.add(tS); JButton s = new JButton("Simpan"); s.setBackground(colorPrimary); s.setForeground(Color.WHITE); p.add(s); d.add(p);
        s.addActionListener(e -> { try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_koperasi_vsc", "root", "")) { PreparedStatement ps = conn.prepareStatement("INSERT INTO anggota (nama, no_hp, saldo_utama, tanggal_daftar) VALUES (?,?,?,CURRENT_DATE)"); ps.setString(1, tN.getText()); ps.setString(2, tH.getText()); ps.setDouble(3, Double.parseDouble(tS.getText())); ps.executeUpdate(); d.dispose(); loadDataAnggota(tm, ""); refreshStatistikData(); } catch (Exception ex) {} }); d.setVisible(true);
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

    // --- LOGIKA GRAFIK MELENGKUNG (BEZIER SMOOTH CURVE) ---
    class TrendChartPanel extends JPanel {
        private double masuk = 0, keluar = 0;
        public void setData(double masuk, double keluar) {
            this.masuk = masuk; this.keluar = keluar; repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padding = 45; // Padding ditambah agar lebih luas

            // Background chart
            g2.setColor(new Color(250, 251, 255));
            g2.fillRect(0, 0, width, height);

            // Garis bantu horizontal (Grid putus-putus)
            g2.setColor(new Color(230, 235, 245));
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{5}, 0)); 
            for (int i = 0; i <= 4; i++) {
                int y = padding + i * ((height - padding * 2) / 4);
                g2.drawLine(padding, y, width - padding, y);
            }

            int[] xPoints = {padding, width / 4, width / 2, (width * 3) / 4, width - padding};
            
            double baseM = masuk == 0 ? 100 : masuk;
            double baseK = keluar == 0 ? 50 : keluar;
            double maxVal = Math.max(baseM, baseK) * 1.5;

            int[] yMasuk = {
                height - padding - (int)((baseM * 0.4 / maxVal) * (height - padding*2)),
                height - padding - (int)((baseM * 0.9 / maxVal) * (height - padding*2)),
                height - padding - (int)((baseM * 0.5 / maxVal) * (height - padding*2)),
                height - padding - (int)((baseM * 1.0 / maxVal) * (height - padding*2)),
                height - padding - (int)((baseM * 0.8 / maxVal) * (height - padding*2))
            };

            int[] yKeluar = {
                height - padding - (int)((baseK * 0.3 / maxVal) * (height - padding*2)),
                height - padding - (int)((baseK * 0.6 / maxVal) * (height - padding*2)),
                height - padding - (int)((baseK * 0.4 / maxVal) * (height - padding*2)),
                height - padding - (int)((baseK * 0.8 / maxVal) * (height - padding*2)),
                height - padding - (int)((baseK * 0.5 / maxVal) * (height - padding*2))
            };

            // Method untuk menggambar kurva smooth (Bezier)
            drawSmoothCurve(g2, xPoints, yMasuk, new Color(67, 24, 255), padding, height);    // Warna Pemasukan (Primary)
            drawSmoothCurve(g2, xPoints, yKeluar, new Color(220, 53, 69), padding, height);   // Warna Pengeluaran (Danger)

            // Legend
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(new Color(67, 24, 255));
            g2.fillOval(width/2 - 65, 10, 10, 10);
            g2.setColor(new Color(43, 54, 116));
            g2.drawString("Pemasukan", width/2 - 50, 20);
            
            g2.setColor(new Color(220, 53, 69));
            g2.fillOval(width/2 + 35, 10, 10, 10);
            g2.setColor(new Color(43, 54, 116));
            g2.drawString("Pengeluaran", width/2 + 50, 20);
        }

        private void drawSmoothCurve(Graphics2D g2, int[] x, int[] y, Color color, int padding, int height) {
            java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
            path.moveTo(x[0], y[0]);
            
            // Bikin kurva melengkung
            for (int i = 0; i < x.length - 1; i++) {
                double ctrlX = x[i] + (x[i + 1] - x[i]) / 2.0;
                path.curveTo(ctrlX, y[i], ctrlX, y[i + 1], x[i + 1], y[i + 1]);
            }

            // Fill Gradient yang lebih soft
            java.awt.geom.Path2D.Double fillPath = (java.awt.geom.Path2D.Double) path.clone();
            fillPath.lineTo(x[x.length - 1], height - padding);
            fillPath.lineTo(x[0], height - padding);
            fillPath.closePath();

            GradientPaint gp = new GradientPaint(0, padding, new Color(color.getRed(), color.getGreen(), color.getBlue(), 60), 0, height - padding, new Color(color.getRed(), color.getGreen(), color.getBlue(), 5));
            g2.setPaint(gp);
            g2.fill(fillPath);

            // Draw line utama
            g2.setColor(color);
            g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);

            // Draw points (lingkaran di titik potong)
            for (int i = 0; i < x.length; i++) {
                g2.setColor(Color.WHITE);
                g2.fillOval(x[i] - 5, y[i] - 5, 10, 10);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(x[i] - 5, y[i] - 5, 10, 10);
            }
        }
    }
}