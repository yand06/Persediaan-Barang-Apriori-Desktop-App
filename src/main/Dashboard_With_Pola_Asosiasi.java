package main;

import chart.ModelChart;
import component.ModernScrollBarUI;
import controller.DBConnect;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import notification.Notification;
import view.AnalisaApriori;
import view.DataBarang;
import view.DataPermintaanBarang;
import view.Laporan;

public class Dashboard_With_Pola_Asosiasi extends javax.swing.JFrame {

    int xx, xy;
    private final Connection conn = new DBConnect().connect();

    public Dashboard_With_Pola_Asosiasi() {
        initComponents();
        init();
    }

    private void init() {
        setSize(new Dimension(1417, 916));
        setBackground(new Color(0, 0, 0, 0));
        polaAsosiasiApriori();
        updateButtonBackground(tombolMainUtama);
        MainPanel.add(dashboardPanel);
        totalDataBarang();
        totalDataPermintaan();
        lsJumlahBarang.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lsJumlahPermintaan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void polaAsosiasiApriori() {
        panelPolaAsosiasiApriori.removeAll();
        panelPolaAsosiasiApriori.setLayout(new java.awt.BorderLayout());
        panelPolaAsosiasiApriori.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 35, 35, 15));

        DefaultListModel<String> model = new DefaultListModel<>();

        String sql
                = "SELECT "
                + "  a2.id_barang_1, "
                + "  a2.id_barang_2, "
                + "  ROUND((a2.support / a1.support) * 100, 1) AS confidence "
                + "FROM "
                + "  apriori_2_itemset a2 "
                + "JOIN "
                + "  apriori_1_itemset a1 ON a2.id_barang_1 = a1.id_barang "
                + "ORDER BY "
                + "  confidence DESC "
                + "LIMIT 10";

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            int no = 1;
            while (rs.next()) {
                int idBarang1 = rs.getInt("id_barang_1");
                int idBarang2 = rs.getInt("id_barang_2");
                double confidence = rs.getDouble("confidence");

                String namaBarang1 = getNamaBarang(idBarang1);
                String namaBarang2 = getNamaBarang(idBarang2);

                String kalimat = no + ". Jika ada " + namaBarang1 + ", "
                        + confidence + "% kemungkinan butuh " + namaBarang2;
                model.addElement(kalimat);
                no++;
            }

        } catch (SQLException e) {
            model.addElement("Gagal memuat data asosiasi: " + e.getMessage());
            e.printStackTrace();
        }

        JList<String> list = new JList<>(model);
        list.setFont(new java.awt.Font("Bodoni MT", java.awt.Font.PLAIN, 18));
        list.setBackground(new Color(227, 242, 253));
        list.setForeground(new Color(33, 33, 33));
        list.setFixedCellHeight(50);

        JScrollPane scroll = new JScrollPane(list);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        scroll.setBorder(null);
        panelPolaAsosiasiApriori.add(scroll, java.awt.BorderLayout.CENTER);

        panelPolaAsosiasiApriori.revalidate();
        panelPolaAsosiasiApriori.repaint();
    }

    private String getNamaBarang(int id) {
        String nama = "-";
        try {
            String query = "SELECT nama_barang FROM stock_barang WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nama = rs.getString("nama_barang");
            }
        } catch (SQLException e) {
            System.err.println("Gagal mendapatkan nama barang: " + e.getMessage());
        }
        return nama;
    }

    private void updateButtonBackground(component.Button clickedButton) {
        component.Button[] buttons = {
            tombolMainUtama,
            tombolAnalisaApriori,
            tombolPermintaanBarang,
            tombolDataBarang,
            tombolLaporan,
            tombolKeluar
        };

        for (component.Button btn : buttons) {
            if (btn == clickedButton) {
                btn.setBackground(new java.awt.Color(255, 255, 255));
            } else if (btn == tombolMainUtama) {
                btn.setBackground(new java.awt.Color(183, 221, 249));
            } else {
                btn.setBackground(new java.awt.Color(183, 221, 249));
            }
        }
    }

    public void totalDataBarang() {
        String sql = "SELECT COUNT(*) FROM stock_barang;";

        try (Connection conn = new DBConnect().connect(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt(1);
                totalDataBarang.setText("" + total);
            }
        } catch (SQLException e) {
            System.err.println("Error saat mengambil data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void totalDataPermintaan() {
        String sql = "SELECT COUNT(*) FROM permintaan_barang;";

        try (Connection conn = new DBConnect().connect(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt(1);
                totalDataPermintaan.setText("" + total);
            }
        } catch (SQLException e) {
            System.err.println("Error saat mengambil data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new component.Panel();
        close = new javax.swing.JLabel();
        minimize = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        sideBar = new component.Panel();
        tombolMainUtama = new component.Button();
        tombolDataBarang = new component.Button();
        tombolPermintaanBarang = new component.Button();
        tombolAnalisaApriori = new component.Button();
        tombolLaporan = new component.Button();
        tombolKeluar = new component.Button();
        iconMenuUtama = new javax.swing.JLabel();
        iconBarang = new javax.swing.JLabel();
        iconTransaksi = new javax.swing.JLabel();
        iconAnalisisApriori = new javax.swing.JLabel();
        iconLaporan = new javax.swing.JLabel();
        iconKeluar = new javax.swing.JLabel();
        MainPanel = new component.Panel();
        dashboardPanel = new component.Panel();
        panel2 = new component.Panel();
        jLabel2 = new javax.swing.JLabel();
        panel3 = new component.Panel();
        totalDataBarang = new javax.swing.JLabel();
        lsJumlahBarang = new component.UnderlineLabel();
        panel4 = new component.Panel();
        totalDataPermintaan = new javax.swing.JLabel();
        lsJumlahPermintaan = new component.UnderlineLabel();
        panel5 = new component.Panel();
        jLabel5 = new javax.swing.JLabel();
        panelPolaAsosiasiApriori = new component.Panel();
        panel6 = new component.Panel();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomLeft(10);
        panel1.setRoundBottomRight(10);
        panel1.setRoundTopLeft(10);
        panel1.setRoundTopRight(10);
        panel1.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                panel1MouseDragged(evt);
            }
        });
        panel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                panel1MousePressed(evt);
            }
        });

        close.setIcon(new javax.swing.ImageIcon(getClass().getResource("/component/close.png"))); // NOI18N
        close.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        close.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                closeMouseClicked(evt);
            }
        });

        minimize.setIcon(new javax.swing.ImageIcon(getClass().getResource("/component/minimize.png"))); // NOI18N
        minimize.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        minimize.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                minimizeMouseClicked(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Bernard MT Condensed", 0, 30)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(33, 33, 33));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("Implementasi Algoritma Apriori Untuk Persediaan Barang Pada PT Garasi Creasindo Indonesia");

        sideBar.setBackground(new java.awt.Color(183, 221, 249));
        sideBar.setRoundBottomLeft(10);
        sideBar.setRoundTopRight(200);

        tombolMainUtama.setBackground(new java.awt.Color(255, 255, 255));
        tombolMainUtama.setForeground(new java.awt.Color(33, 33, 33));
        tombolMainUtama.setText("Menu Utama");
        tombolMainUtama.setFont(new java.awt.Font("Bodoni MT", 1, 20)); // NOI18N
        tombolMainUtama.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tombolMainUtamaActionPerformed(evt);
            }
        });

        tombolDataBarang.setBackground(new java.awt.Color(183, 221, 249));
        tombolDataBarang.setForeground(new java.awt.Color(33, 33, 33));
        tombolDataBarang.setText("Data Barang");
        tombolDataBarang.setFont(new java.awt.Font("Bodoni MT", 1, 20)); // NOI18N
        tombolDataBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tombolDataBarangActionPerformed(evt);
            }
        });

        tombolPermintaanBarang.setBackground(new java.awt.Color(183, 221, 249));
        tombolPermintaanBarang.setForeground(new java.awt.Color(33, 33, 33));
        tombolPermintaanBarang.setText("Permintaan Barang");
        tombolPermintaanBarang.setFont(new java.awt.Font("Bodoni MT", 1, 20)); // NOI18N
        tombolPermintaanBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tombolPermintaanBarangActionPerformed(evt);
            }
        });

        tombolAnalisaApriori.setBackground(new java.awt.Color(183, 221, 249));
        tombolAnalisaApriori.setForeground(new java.awt.Color(33, 33, 33));
        tombolAnalisaApriori.setText("Analisa Apriori");
        tombolAnalisaApriori.setFont(new java.awt.Font("Bodoni MT", 1, 20)); // NOI18N
        tombolAnalisaApriori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tombolAnalisaAprioriActionPerformed(evt);
            }
        });

        tombolLaporan.setBackground(new java.awt.Color(183, 221, 249));
        tombolLaporan.setForeground(new java.awt.Color(33, 33, 33));
        tombolLaporan.setText("Laporan");
        tombolLaporan.setFont(new java.awt.Font("Bodoni MT", 1, 20)); // NOI18N
        tombolLaporan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tombolLaporanActionPerformed(evt);
            }
        });

        tombolKeluar.setBackground(new java.awt.Color(183, 221, 249));
        tombolKeluar.setForeground(new java.awt.Color(33, 33, 33));
        tombolKeluar.setText("Keluar");
        tombolKeluar.setFont(new java.awt.Font("Bodoni MT", 1, 20)); // NOI18N
        tombolKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tombolKeluarActionPerformed(evt);
            }
        });

        iconMenuUtama.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconMenuUtama.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Main_Menu.png"))); // NOI18N

        iconBarang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconBarang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Barang.png"))); // NOI18N

        iconTransaksi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconTransaksi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Transaksi.png"))); // NOI18N

        iconAnalisisApriori.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconAnalisisApriori.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Data_Mining.png"))); // NOI18N

        iconLaporan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconLaporan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Laporan.png"))); // NOI18N

        iconKeluar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Keluar.png"))); // NOI18N

        javax.swing.GroupLayout sideBarLayout = new javax.swing.GroupLayout(sideBar);
        sideBar.setLayout(sideBarLayout);
        sideBarLayout.setHorizontalGroup(
            sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideBarLayout.createSequentialGroup()
                .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sideBarLayout.createSequentialGroup()
                        .addGap(64, 64, 64)
                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(iconMenuUtama, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(iconBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(iconTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(iconAnalisisApriori, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tombolDataBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(tombolMainUtama, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(tombolPermintaanBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(tombolAnalisaApriori, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sideBarLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(iconLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(iconKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tombolKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(tombolLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(59, Short.MAX_VALUE))
        );
        sideBarLayout.setVerticalGroup(
            sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideBarLayout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(sideBarLayout.createSequentialGroup()
                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(sideBarLayout.createSequentialGroup()
                                .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(sideBarLayout.createSequentialGroup()
                                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addGroup(sideBarLayout.createSequentialGroup()
                                                .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                    .addComponent(iconMenuUtama, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                    .addComponent(tombolMainUtama, javax.swing.GroupLayout.DEFAULT_SIZE, 65, Short.MAX_VALUE))
                                                .addGap(40, 40, 40)
                                                .addComponent(tombolDataBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(iconBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(40, 40, 40)
                                        .addComponent(tombolPermintaanBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(iconTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(40, 40, 40)
                                .addComponent(tombolAnalisaApriori, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(iconAnalisisApriori, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(40, 40, 40)
                        .addComponent(tombolLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(iconLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40)
                .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(tombolKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(iconKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        MainPanel.setBackground(new java.awt.Color(223, 229, 235));
        MainPanel.setRoundBottomRight(10);
        MainPanel.setLayout(new java.awt.CardLayout());

        dashboardPanel.setBackground(new java.awt.Color(255, 255, 255));
        dashboardPanel.setRoundBottomRight(10);

        panel2.setBackground(new java.awt.Color(183, 221, 249));
        panel2.setRoundTopLeft(35);
        panel2.setRoundTopRight(35);

        jLabel2.setFont(new java.awt.Font("Bodoni MT", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(33, 33, 33));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Pola Asosiasi Hasil Analisa Apriori");

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 773, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(14, 14, 14))
        );

        panel3.setBackground(new java.awt.Color(227, 242, 253));

        totalDataBarang.setFont(new java.awt.Font("Bodoni MT", 1, 80)); // NOI18N
        totalDataBarang.setForeground(new java.awt.Color(33, 33, 33));
        totalDataBarang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalDataBarang.setText("0");

        lsJumlahBarang.setForeground(new java.awt.Color(33, 33, 33));
        lsJumlahBarang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lsJumlahBarang.setText("Lihat Selengkapnya");
        lsJumlahBarang.setFont(new java.awt.Font("Bodoni MT", 0, 18)); // NOI18N
        lsJumlahBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lsJumlahBarangMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panel3Layout = new javax.swing.GroupLayout(panel3);
        panel3.setLayout(panel3Layout);
        panel3Layout.setHorizontalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel3Layout.createSequentialGroup()
                .addGroup(panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel3Layout.createSequentialGroup()
                        .addGap(83, 83, 83)
                        .addComponent(lsJumlahBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel3Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(totalDataBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panel3Layout.setVerticalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(totalDataBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lsJumlahBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33))
        );

        panel4.setBackground(new java.awt.Color(227, 242, 253));

        totalDataPermintaan.setFont(new java.awt.Font("Bodoni MT", 1, 80)); // NOI18N
        totalDataPermintaan.setForeground(new java.awt.Color(33, 33, 33));
        totalDataPermintaan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalDataPermintaan.setText("0");

        lsJumlahPermintaan.setForeground(new java.awt.Color(33, 33, 33));
        lsJumlahPermintaan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lsJumlahPermintaan.setText("Lihat Selengkapnya");
        lsJumlahPermintaan.setFont(new java.awt.Font("Bodoni MT", 0, 18)); // NOI18N
        lsJumlahPermintaan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lsJumlahPermintaanMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panel4Layout = new javax.swing.GroupLayout(panel4);
        panel4.setLayout(panel4Layout);
        panel4Layout.setHorizontalGroup(
            panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel4Layout.createSequentialGroup()
                .addGroup(panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel4Layout.createSequentialGroup()
                        .addGap(83, 83, 83)
                        .addComponent(lsJumlahPermintaan, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel4Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(totalDataPermintaan, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panel4Layout.setVerticalGroup(
            panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel4Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(totalDataPermintaan, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lsJumlahPermintaan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33))
        );

        panel5.setBackground(new java.awt.Color(183, 221, 249));
        panel5.setRoundTopLeft(35);
        panel5.setRoundTopRight(35);

        jLabel5.setFont(new java.awt.Font("Bodoni MT", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(33, 33, 33));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Jumlah Data Permintaan");

        javax.swing.GroupLayout panel5Layout = new javax.swing.GroupLayout(panel5);
        panel5.setLayout(panel5Layout);
        panel5Layout.setHorizontalGroup(
            panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 323, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );
        panel5Layout.setVerticalGroup(
            panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel5Layout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addGap(14, 14, 14))
        );

        panelPolaAsosiasiApriori.setBackground(new java.awt.Color(227, 242, 253));

        javax.swing.GroupLayout panelPolaAsosiasiAprioriLayout = new javax.swing.GroupLayout(panelPolaAsosiasiApriori);
        panelPolaAsosiasiApriori.setLayout(panelPolaAsosiasiAprioriLayout);
        panelPolaAsosiasiAprioriLayout.setHorizontalGroup(
            panelPolaAsosiasiAprioriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 805, Short.MAX_VALUE)
        );
        panelPolaAsosiasiAprioriLayout.setVerticalGroup(
            panelPolaAsosiasiAprioriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 395, Short.MAX_VALUE)
        );

        panel6.setBackground(new java.awt.Color(183, 221, 249));
        panel6.setRoundTopLeft(35);
        panel6.setRoundTopRight(35);

        jLabel3.setFont(new java.awt.Font("Bodoni MT", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(33, 33, 33));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Jumlah Data Barang");

        javax.swing.GroupLayout panel6Layout = new javax.swing.GroupLayout(panel6);
        panel6.setLayout(panel6Layout);
        panel6Layout.setHorizontalGroup(
            panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel6Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 324, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );
        panel6Layout.setVerticalGroup(
            panel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel6Layout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addComponent(jLabel3)
                .addGap(14, 14, 14))
        );

        javax.swing.GroupLayout dashboardPanelLayout = new javax.swing.GroupLayout(dashboardPanel);
        dashboardPanel.setLayout(dashboardPanelLayout);
        dashboardPanelLayout.setHorizontalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, dashboardPanelLayout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, dashboardPanelLayout.createSequentialGroup()
                        .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(panel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panel6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(100, 100, 100)
                        .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(panel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(panelPolaAsosiasiApriori, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(100, 100, 100))
        );
        dashboardPanelLayout.setVerticalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(panel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(52, 52, 52)
                .addComponent(panel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelPolaAsosiasiApriori, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(50, 50, 50))
        );

        MainPanel.add(dashboardPanel, "card2");

        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/logoApp.png"))); // NOI18N

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(minimize)
                .addGap(0, 0, 0)
                .addComponent(close)
                .addContainerGap())
            .addGroup(panel1Layout.createSequentialGroup()
                .addComponent(sideBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(MainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(minimize)
                            .addComponent(close)))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(35, 35, 35)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(sideBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(MainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void closeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_closeMouseClicked
        System.exit(0);
    }//GEN-LAST:event_closeMouseClicked

    private void minimizeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_minimizeMouseClicked
        setExtendedState(JFrame.ICONIFIED);
    }//GEN-LAST:event_minimizeMouseClicked

    private void tombolMainUtamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tombolMainUtamaActionPerformed
        totalDataBarang();
        totalDataPermintaan();
        updateButtonBackground(tombolMainUtama);
        MainPanel.removeAll();
        MainPanel.add(dashboardPanel);
        MainPanel.repaint();
        MainPanel.revalidate();
    }//GEN-LAST:event_tombolMainUtamaActionPerformed

    private void tombolDataBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tombolDataBarangActionPerformed
        updateButtonBackground(tombolDataBarang);
        MainPanel.removeAll();
        MainPanel.add(new DataBarang());
        MainPanel.repaint();
        MainPanel.revalidate();
    }//GEN-LAST:event_tombolDataBarangActionPerformed

    private void tombolPermintaanBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tombolPermintaanBarangActionPerformed
        updateButtonBackground(tombolPermintaanBarang);
        MainPanel.removeAll();
        MainPanel.add(new DataPermintaanBarang());
        MainPanel.repaint();
        MainPanel.revalidate();
    }//GEN-LAST:event_tombolPermintaanBarangActionPerformed

    private void tombolAnalisaAprioriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tombolAnalisaAprioriActionPerformed
        updateButtonBackground(tombolAnalisaApriori);
        MainPanel.removeAll();
        MainPanel.add(new AnalisaApriori());
        MainPanel.repaint();
        MainPanel.revalidate();
    }//GEN-LAST:event_tombolAnalisaAprioriActionPerformed

    private void tombolLaporanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tombolLaporanActionPerformed
        updateButtonBackground(tombolLaporan);
        MainPanel.removeAll();
        MainPanel.add(new Laporan());
        MainPanel.repaint();
        MainPanel.revalidate();
    }//GEN-LAST:event_tombolLaporanActionPerformed

    private void tombolKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tombolKeluarActionPerformed
        updateButtonBackground(tombolKeluar);
        int option = JOptionPane.showConfirmDialog(this, "Anda yakin ingin keluar dari aplikasi?", "Keluar", JOptionPane.YES_NO_OPTION);
        if (option == 0) {
            Notification noti = new Notification(this, Notification.Type.SUCCESS, Notification.Location.TOP_CENTER, "Berhasil keluar dari aplikasi!");
            noti.showNotification();
            new MainLogin().setVisible(true);
            dispose();
        } else if (option != 0) {
            updateButtonBackground(tombolMainUtama);
            MainPanel.removeAll();
            MainPanel.add(dashboardPanel);
            MainPanel.repaint();
            MainPanel.revalidate();
        }
    }//GEN-LAST:event_tombolKeluarActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened

    }//GEN-LAST:event_formWindowOpened

    private void panel1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panel1MousePressed
        xx = evt.getX();
        xy = evt.getY();
    }//GEN-LAST:event_panel1MousePressed

    private void panel1MouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panel1MouseDragged
        int X = evt.getXOnScreen();
        int Y = evt.getYOnScreen();
        this.setLocation(X - xx, Y - xy);
    }//GEN-LAST:event_panel1MouseDragged

    private void lsJumlahPermintaanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lsJumlahPermintaanMouseClicked
        updateButtonBackground(tombolPermintaanBarang);
        MainPanel.removeAll();
        MainPanel.add(new DataPermintaanBarang());
        MainPanel.repaint();
        MainPanel.revalidate();
    }//GEN-LAST:event_lsJumlahPermintaanMouseClicked

    private void lsJumlahBarangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lsJumlahBarangMouseClicked
        updateButtonBackground(tombolDataBarang);
        MainPanel.removeAll();
        MainPanel.add(new DataBarang());
        MainPanel.repaint();
        MainPanel.revalidate();
    }//GEN-LAST:event_lsJumlahBarangMouseClicked

    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Dashboard_With_Pola_Asosiasi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Dashboard_With_Pola_Asosiasi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Dashboard_With_Pola_Asosiasi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Dashboard_With_Pola_Asosiasi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Dashboard_With_Pola_Asosiasi().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.Panel MainPanel;
    private javax.swing.JLabel close;
    private component.Panel dashboardPanel;
    private javax.swing.JLabel iconAnalisisApriori;
    private javax.swing.JLabel iconBarang;
    private javax.swing.JLabel iconKeluar;
    private javax.swing.JLabel iconLaporan;
    private javax.swing.JLabel iconMenuUtama;
    private javax.swing.JLabel iconTransaksi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private component.UnderlineLabel lsJumlahBarang;
    private component.UnderlineLabel lsJumlahPermintaan;
    private javax.swing.JLabel minimize;
    private component.Panel panel1;
    private component.Panel panel2;
    private component.Panel panel3;
    private component.Panel panel4;
    private component.Panel panel5;
    private component.Panel panel6;
    private component.Panel panelPolaAsosiasiApriori;
    private component.Panel sideBar;
    private component.Button tombolAnalisaApriori;
    private component.Button tombolDataBarang;
    private component.Button tombolKeluar;
    private component.Button tombolLaporan;
    private component.Button tombolMainUtama;
    private component.Button tombolPermintaanBarang;
    private javax.swing.JLabel totalDataBarang;
    private javax.swing.JLabel totalDataPermintaan;
    // End of variables declaration//GEN-END:variables
}
