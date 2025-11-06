package view;

import component.CustomCellRenderer;
import component.CustomHeaderRenderer;
import component.ModernScrollBarUI;
import controller.DBConnect;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import notification.Notification;

public class AnalisaApriori extends javax.swing.JPanel {

    private final Connection conn = new DBConnect().connect();

    public AnalisaApriori() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        clear();
    }

    private void clear() {
        addPlaceholder(txtMinimalSupport, "Input Minimal Support.");
        addPlaceholder(txtMinimalConfidence, "Input Minimal Confidence.");
        addPlaceholder(txtJumlah, "Otomatis seluruh data.");
        txtJumlah.setEnabled(false);
        setTableRenderer();
    }

    private void addPlaceholder(JTextField textField, String placeholder) {
        textField.setText(placeholder);
        textField.setForeground(Color.GRAY);

        textField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setForeground(Color.GRAY);
                    textField.setText(placeholder);
                }
            }
        });
    }

    private void setTableRenderer() {
        JTable[] tables = {tabel1, tabel2, tabel3};

        for (JTable table : tables) {
            table.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
            table.setDefaultRenderer(Object.class, new CustomCellRenderer());
            table.getTableHeader().setReorderingAllowed(false);
            table.getTableHeader().setResizingAllowed(false);
            table.getTableHeader().setPreferredSize(new Dimension(0, 30));
            table.setRowHeight(30);
            jScrollPane1.getVerticalScrollBar().setUI(new ModernScrollBarUI());
            jScrollPane1.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
            jScrollPane2.getVerticalScrollBar().setUI(new ModernScrollBarUI());
            jScrollPane2.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
            jScrollPane3.getVerticalScrollBar().setUI(new ModernScrollBarUI());
            jScrollPane3.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
            setButton();
            refreshData();
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
        }

    }

    private void setButton() {
        component.Button[] buttons = {btnPola, btnSimpan, btnBatal};
        for (component.Button btn : buttons) {
            addHoverEffect(btn);
        }
    }

    private void addHoverEffect(component.Button button) {
        button.setBackground(new java.awt.Color(229, 229, 229));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new java.awt.Color(183, 221, 249));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new java.awt.Color(229, 229, 229));
            }
        });
    }

    private void refreshData() {
        tanggalAnalisa.setDate(new Date());
    }

    private void analisaAprioriFrekuensi1Itemset() {
        DefaultTableModel model = (DefaultTableModel) tabel1.getModel();
        model.setRowCount(0);

        try {
            Statement st = conn.createStatement();
            String sql = "SELECT tanggal_permintaan, id_stock_barang FROM permintaan_barang ORDER BY tanggal_permintaan";
            ResultSet rs = st.executeQuery(sql);

            Map<String, Set<String>> transaksiMap = new HashMap<>();
            while (rs.next()) {
                String tanggal = rs.getString("tanggal_permintaan");
                String barang = rs.getString("id_stock_barang");

                transaksiMap.putIfAbsent(tanggal, new HashSet<>());
                transaksiMap.get(tanggal).add(barang);
            }

            Map<String, Integer> itemFrekuensi = new HashMap<>();
            for (Set<String> transaksi : transaksiMap.values()) {
                for (String barang : transaksi) {
                    itemFrekuensi.put(barang, itemFrekuensi.getOrDefault(barang, 0) + 1);
                }
            }

            int totalTransaksi = transaksiMap.size();
            txtJumlah.setText(String.valueOf(totalTransaksi));

            Map<String, String> namaBarangMap = new HashMap<>();
            ResultSet rsBarang = st.executeQuery("SELECT id, nama_barang FROM stock_barang");
            while (rsBarang.next()) {
                namaBarangMap.put(rsBarang.getString("id"), rsBarang.getString("nama_barang"));
            }

            double minSupport = 0;
            try {
                minSupport = Double.parseDouble(txtMinimalSupport.getText().trim());
            } catch (NumberFormatException e) {
                Notification notif = new Notification(
                        (Frame) SwingUtilities.getWindowAncestor(this),
                        Notification.Type.ERROR,
                        Notification.Location.TOP_CENTER,
                        "Nilai minimum support tidak valid. Masukkan angka!"
                );
                notif.showNotification();
                JOptionPane.showMessageDialog(this, "Nilai minimum support tidak valid. Masukkan angka!");
                return;
            }

            int i = 1;
            for (Map.Entry<String, Integer> entry : itemFrekuensi.entrySet()) {
                String idBarang = entry.getKey();
                int count = entry.getValue();
                double support = (double) count / totalTransaksi * 100;

                if (support >= minSupport) {
                    String namaBarang = namaBarangMap.getOrDefault(idBarang, "Tidak Dikenal");

                    // Hitung Confidence
                    double confidence = calculateConfidenceForItemset(idBarang, support, totalTransaksi);

                    model.addRow(new Object[]{
                        idBarang,
                        i++,
                        namaBarang,
                        String.format("%.0f%%", support),
                        String.format("%.0f%%", confidence) // Menambahkan Confidence di kolom terakhir
                    });
                }
            }

            Notification notif1 = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.SUCCESS,
                    Notification.Location.TOP_CENTER,
                    "Berhasil analisa frekuensi 1-Itemset!"
            );
            notif1.showNotification();

        } catch (SQLException e) {
            e.printStackTrace();
            Notification notif1 = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    "Gagal analisa frekuensi 1-Itemset!"
            );
            notif1.showNotification();
            JOptionPane.showMessageDialog(this, "Gagal analisa frekuensi 1-itemset\n" + e.getMessage());
        }
    }

    private double calculateConfidenceForItemset(String itemset, double support, int totalTransaksi) throws SQLException {
        int itemsetSupportCount = getItemsetSupportCount(itemset);
        return (double) itemsetSupportCount / totalTransaksi * 100;
    }

    private void analisaAprioriFrekuensi2Itemset() {
        DefaultTableModel model = (DefaultTableModel) tabel2.getModel();
        model.setRowCount(0);

        try {
            double minSupport = 0;
            try {
                minSupport = Double.parseDouble(txtMinimalSupport.getText().trim());
            } catch (NumberFormatException e) {
                Notification notif = new Notification(
                        (Frame) SwingUtilities.getWindowAncestor(this),
                        Notification.Type.ERROR,
                        Notification.Location.TOP_CENTER,
                        "Nilai minimum support tidak valid. Masukkan angka!"
                );
//                notif.showNotification();
//                JOptionPane.showMessageDialog(this, "Nilai minimum support tidak valid. Masukkan angka!");
                return;
            }

            Statement st = conn.createStatement();
            String sql = "SELECT tanggal_permintaan, id_stock_barang FROM permintaan_barang ORDER BY tanggal_permintaan";
            ResultSet rs = st.executeQuery(sql);

            Map<String, Set<String>> transaksiMap = new HashMap<>();
            while (rs.next()) {
                String tanggal = rs.getString("tanggal_permintaan");
                String barang = rs.getString("id_stock_barang");

                transaksiMap.putIfAbsent(tanggal, new HashSet<>());
                transaksiMap.get(tanggal).add(barang);
            }

            Map<Set<String>, Integer> frekuensi2Item = new HashMap<>();
            for (Set<String> transaksi : transaksiMap.values()) {
                List<String> list = new ArrayList<>(transaksi);
                int n = list.size();
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {
                        Set<String> pair = new TreeSet<>();
                        pair.add(list.get(i));
                        pair.add(list.get(j));
                        frekuensi2Item.put(pair, frekuensi2Item.getOrDefault(pair, 0) + 1);
                    }
                }
            }

            int totalTransaksi = transaksiMap.size();
            txtJumlah.setText(String.valueOf(totalTransaksi));

            Map<String, String> namaBarangMap = new HashMap<>();
            ResultSet rsBarang = st.executeQuery("SELECT id, nama_barang FROM stock_barang");
            while (rsBarang.next()) {
                namaBarangMap.put(rsBarang.getString("id"), rsBarang.getString("nama_barang"));
            }

            int i = 1;
            for (Map.Entry<Set<String>, Integer> entry : frekuensi2Item.entrySet()) {
                List<String> pair = new ArrayList<>(entry.getKey());
                int count = entry.getValue();
                double support = (double) count / totalTransaksi * 100;

                if (support >= minSupport) {
                    // Hitung Confidence
                    double confidence = calculateConfidenceForItemset(pair.get(0), support, totalTransaksi);

                    model.addRow(new Object[]{
                        pair.get(0),
                        i++,
                        namaBarangMap.getOrDefault(pair.get(0), "Tidak Dikenal"),
                        namaBarangMap.getOrDefault(pair.get(1), "Tidak Dikenal"),
                        String.format("%.0f%%", support),
                        String.format("%.0f%%", confidence) // Menambahkan Confidence di kolom terakhir
                    });
                }
            }

            Notification notif = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.SUCCESS,
                    Notification.Location.TOP_CENTER,
                    "Berhasil analisa frekuensi 2-Itemset!"
            );
            notif.showNotification();

        } catch (SQLException e) {
            e.printStackTrace();
            Notification notif = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    "Gagal analisa frekuensi 2-Itemset!"
            );
            notif.showNotification();
            JOptionPane.showMessageDialog(this, "Gagal analisa frekuensi 2-itemset\n" + e.getMessage());
        }
    }

    private void analisaAprioriFrekuensi3Itemset() {
        DefaultTableModel model = (DefaultTableModel) tabel3.getModel();
        model.setRowCount(0);

        try {
            double minSupport = 0;
            try {
                minSupport = Double.parseDouble(txtMinimalSupport.getText().trim());
            } catch (NumberFormatException e) {
                Notification notif = new Notification(
                        (Frame) SwingUtilities.getWindowAncestor(this),
                        Notification.Type.ERROR,
                        Notification.Location.TOP_CENTER,
                        "Nilai minimum support tidak valid. Masukkan angka!"
                );
//                notif.showNotification();
//                JOptionPane.showMessageDialog(this, "Nilai minimum support tidak valid. Masukkan angka!");
                return;
            }

            Statement st = conn.createStatement();
            String sql = "SELECT tanggal_permintaan, id_stock_barang FROM permintaan_barang ORDER BY tanggal_permintaan";
            ResultSet rs = st.executeQuery(sql);

            Map<String, Set<String>> transaksiMap = new HashMap<>();
            while (rs.next()) {
                String tanggal = rs.getString("tanggal_permintaan");
                String barang = rs.getString("id_stock_barang");

                transaksiMap.putIfAbsent(tanggal, new HashSet<>());
                transaksiMap.get(tanggal).add(barang);
            }

            Map<Set<String>, Integer> frekuensi3Item = new HashMap<>();
            for (Set<String> transaksi : transaksiMap.values()) {
                List<String> list = new ArrayList<>(transaksi);
                int n = list.size();
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {
                        for (int k = j + 1; k < n; k++) {
                            Set<String> triplet = new TreeSet<>();
                            triplet.add(list.get(i));
                            triplet.add(list.get(j));
                            triplet.add(list.get(k));
                            frekuensi3Item.put(triplet, frekuensi3Item.getOrDefault(triplet, 0) + 1);
                        }
                    }
                }
            }

            int totalTransaksi = transaksiMap.size();
            txtJumlah.setText(String.valueOf(totalTransaksi));

            Map<String, String> namaBarangMap = new HashMap<>();
            ResultSet rsBarang = st.executeQuery("SELECT id, nama_barang FROM stock_barang");
            while (rsBarang.next()) {
                namaBarangMap.put(rsBarang.getString("id"), rsBarang.getString("nama_barang"));
            }

            int i = 1;
            for (Map.Entry<Set<String>, Integer> entry : frekuensi3Item.entrySet()) {
                List<String> triplet = new ArrayList<>(entry.getKey());
                int count = entry.getValue();
                double support = (double) count / totalTransaksi * 100;

                if (support >= minSupport) {
                    // Hitung Confidence
                    double confidence = calculateConfidenceForItemset(triplet.get(0), support, totalTransaksi);

                    model.addRow(new Object[]{
                        triplet.get(0),
                        i++,
                        namaBarangMap.getOrDefault(triplet.get(0), "Tidak Dikenal"),
                        namaBarangMap.getOrDefault(triplet.get(1), "Tidak Dikenal"),
                        namaBarangMap.getOrDefault(triplet.get(2), "Tidak Dikenal"),
                        String.format("%.0f%%", support),
                        String.format("%.0f%%", confidence)
                    });
                }
            }

            Notification notif = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.SUCCESS,
                    Notification.Location.TOP_CENTER,
                    "Berhasil analisa frekuensi 3-Itemset!"
            );
            notif.showNotification();

        } catch (SQLException e) {
            e.printStackTrace();
            Notification notif = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    "Gagal analisa frekuensi 3-Itemset!"
            );
            notif.showNotification();
            JOptionPane.showMessageDialog(this, "Gagal analisa frekuensi 3-itemset\n" + e.getMessage());
        }
    }

    private int getItemsetSupportCount(String itemset) throws SQLException {
        String sql = "SELECT COUNT(*) FROM permintaan_barang WHERE id_stock_barang = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, itemset);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            } else {
                return 0;
            }
        }
    }

    private String getIdBarangByName(String namaBarang) throws SQLException {
        String sql = "SELECT id FROM stock_barang WHERE nama_barang = ?";
        try (java.sql.PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, namaBarang);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("id");
                } else {
                    throw new SQLException("Nama barang tidak ditemukan: " + namaBarang);
                }
            }
        }
    }

    private void deleteOldData() throws SQLException {
        String deleteSQL1 = "DELETE FROM apriori_1_itemset";
        String deleteSQL2 = "DELETE FROM apriori_2_itemset";
        String deleteSQL3 = "DELETE FROM apriori_3_itemset";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(deleteSQL1);
            stmt.executeUpdate(deleteSQL2);
            stmt.executeUpdate(deleteSQL3);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabel1 = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tabel3 = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        tabel2 = new javax.swing.JTable();
        panel2 = new component.Panel();
        underlineLabel1 = new component.UnderlineLabel();
        txtMinimalConfidence = new component.TextField();
        underlineLabel2 = new component.UnderlineLabel();
        txtJumlah = new component.TextField();
        underlineLabel3 = new component.UnderlineLabel();
        tanggalAnalisa = new com.toedter.calendar.JDateChooser();
        jLabel2 = new javax.swing.JLabel();
        underlineLabel4 = new component.UnderlineLabel();
        txtMinimalSupport = new component.TextField();
        jLabel3 = new javax.swing.JLabel();
        btnPola = new component.Button();
        btnSimpan = new component.Button();
        btnBatal = new component.Button();
        labelNamaTabel = new javax.swing.JLabel();
        labelNamaTabel1 = new javax.swing.JLabel();
        labelNamaTabel2 = new javax.swing.JLabel();

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomRight(10);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Analisa Apriori");

        tabel1.setBackground(new java.awt.Color(244, 244, 244));
        tabel1.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabel1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Kode Barang", "No", "Nama Barang", "Support", "Confidence"
            }
        ));
        jScrollPane1.setViewportView(tabel1);
        if (tabel1.getColumnModel().getColumnCount() > 0) {
            tabel1.getColumnModel().getColumn(0).setMinWidth(0);
            tabel1.getColumnModel().getColumn(0).setMaxWidth(0);
            tabel1.getColumnModel().getColumn(1).setMinWidth(50);
            tabel1.getColumnModel().getColumn(1).setMaxWidth(50);
        }

        tabel3.setBackground(new java.awt.Color(244, 244, 244));
        tabel3.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabel3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Kode Barang", "No", "Nama Barang 1", "Nama Barang 2", "Nama Barang 3", "Support", "Confidence"
            }
        ));
        jScrollPane2.setViewportView(tabel3);
        if (tabel3.getColumnModel().getColumnCount() > 0) {
            tabel3.getColumnModel().getColumn(0).setMinWidth(0);
            tabel3.getColumnModel().getColumn(0).setMaxWidth(0);
            tabel3.getColumnModel().getColumn(1).setMinWidth(50);
            tabel3.getColumnModel().getColumn(1).setMaxWidth(50);
        }

        tabel2.setBackground(new java.awt.Color(244, 244, 244));
        tabel2.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabel2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Kode Barang", "No", "Nama Barang 1", "Nama Barang 2", "Support", "Confidence"
            }
        ));
        jScrollPane3.setViewportView(tabel2);
        if (tabel2.getColumnModel().getColumnCount() > 0) {
            tabel2.getColumnModel().getColumn(0).setMinWidth(0);
            tabel2.getColumnModel().getColumn(0).setMaxWidth(0);
            tabel2.getColumnModel().getColumn(1).setMinWidth(50);
            tabel2.getColumnModel().getColumn(1).setMaxWidth(50);
        }

        panel2.setBackground(new java.awt.Color(244, 244, 244));
        panel2.setRoundBottomLeft(25);
        panel2.setRoundBottomRight(25);
        panel2.setRoundTopLeft(25);
        panel2.setRoundTopRight(25);

        underlineLabel1.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel1.setText("Minimal Confidence");
        underlineLabel1.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtMinimalConfidence.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtMinimalConfidence.setHorizontalAlignment(javax.swing.JTextField.LEFT);

        underlineLabel2.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel2.setText("Jumlah Transaksi");
        underlineLabel2.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtJumlah.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtJumlah.setHorizontalAlignment(javax.swing.JTextField.LEFT);

        underlineLabel3.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel3.setText("Tanggal");
        underlineLabel3.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        tanggalAnalisa.setBackground(new java.awt.Color(244, 244, 244));
        tanggalAnalisa.setForeground(new java.awt.Color(0, 0, 0));
        tanggalAnalisa.setDateFormatString("dd MMMM yy");
        tanggalAnalisa.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        jLabel2.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel2.setText("Persen (%)");

        underlineLabel4.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel4.setText("Minimal Support");
        underlineLabel4.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtMinimalSupport.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtMinimalSupport.setHorizontalAlignment(javax.swing.JTextField.LEFT);

        jLabel3.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel3.setText("Persen (%)");

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(underlineLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(underlineLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtMinimalSupport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtMinimalConfidence, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addComponent(underlineLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(tanggalAnalisa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtJumlah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(25, 25, 25))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(underlineLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(tanggalAnalisa, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtMinimalSupport, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(underlineLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtMinimalConfidence, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(32, 32, 32))
        );

        btnPola.setBackground(new java.awt.Color(229, 229, 229));
        btnPola.setForeground(new java.awt.Color(0, 0, 0));
        btnPola.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/apriori-1-32.png"))); // NOI18N
        btnPola.setText("Pola");
        btnPola.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnPola.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPolaActionPerformed(evt);
            }
        });

        btnSimpan.setBackground(new java.awt.Color(229, 229, 229));
        btnSimpan.setForeground(new java.awt.Color(0, 0, 0));
        btnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Save.png"))); // NOI18N
        btnSimpan.setText("Simpan");
        btnSimpan.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnBatal.setBackground(new java.awt.Color(229, 229, 229));
        btnBatal.setForeground(new java.awt.Color(0, 0, 0));
        btnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/cancel.png"))); // NOI18N
        btnBatal.setText("Batal");
        btnBatal.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalActionPerformed(evt);
            }
        });

        labelNamaTabel.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        labelNamaTabel.setForeground(new java.awt.Color(0, 0, 0));
        labelNamaTabel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelNamaTabel.setText("Hasil Analisa Frekuensi 1 Itemset");

        labelNamaTabel1.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        labelNamaTabel1.setForeground(new java.awt.Color(0, 0, 0));
        labelNamaTabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelNamaTabel1.setText("Hasil Analisa Frekuensi 2 Itemset");

        labelNamaTabel2.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        labelNamaTabel2.setForeground(new java.awt.Color(0, 0, 0));
        labelNamaTabel2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelNamaTabel2.setText("Hasil Analisa Frekuensi 3 Itemset");

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(btnPola, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(panel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane2)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panel1Layout.createSequentialGroup()
                                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 385, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(labelNamaTabel, javax.swing.GroupLayout.PREFERRED_SIZE, 385, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(labelNamaTabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 345, Short.MAX_VALUE)))
                            .addComponent(labelNamaTabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(35, 35, 35))))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(panel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPola, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelNamaTabel)
                    .addComponent(labelNamaTabel1))
                .addGap(4, 4, 4)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 244, Short.MAX_VALUE)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(labelNamaTabel2)
                .addGap(4, 4, 4)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 273, Short.MAX_VALUE)
                .addGap(35, 35, 35))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnPolaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPolaActionPerformed
        analisaAprioriFrekuensi1Itemset();
        new javax.swing.Timer(1500, e1 -> {
            analisaAprioriFrekuensi2Itemset();
            new javax.swing.Timer(1500, e2 -> {
                analisaAprioriFrekuensi3Itemset();
            }) {
                {
                    setRepeats(false);
                    start();
                }
            };
        }) {
            {
                setRepeats(false);
                start();
            }
        };
    }//GEN-LAST:event_btnPolaActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        try {
            double minimalSupport = Double.parseDouble(txtMinimalSupport.getText().trim());
            double minimalConfidence = Double.parseDouble(txtMinimalConfidence.getText().trim());
            java.sql.Date tanggal = new java.sql.Date(tanggalAnalisa.getDate().getTime());

            deleteOldData();

            String sql1 = "INSERT INTO apriori_1_itemset (id_barang, support, confidence, tanggal_analisa) VALUES (?, ?, ?, ?)";
            try (java.sql.PreparedStatement pst1 = conn.prepareStatement(sql1)) {
                for (int i = 0; i < tabel1.getRowCount(); i++) {
                    String idBarang = tabel1.getValueAt(i, 0).toString();
                    String supportStr = tabel1.getValueAt(i, 3).toString().replace("%", "");
                    double support = Double.parseDouble(supportStr);
                    String confidenceStr = tabel1.getValueAt(i, 4).toString().replace("%", "");
                    double confidence = Double.parseDouble(confidenceStr);

                    // Hanya simpan data jika support dan confidence memenuhi batas minimal
                    if (support >= minimalSupport && confidence >= minimalConfidence) {
                        pst1.setString(1, idBarang);
                        pst1.setDouble(2, support);
                        pst1.setDouble(3, confidence);
                        pst1.setDate(4, tanggal);
                        pst1.addBatch();
                    }
                }
                pst1.executeBatch();
            }

            String sql2 = "INSERT INTO apriori_2_itemset (id_barang_1, id_barang_2, support, confidence, tanggal_analisa) VALUES (?, ?, ?, ?, ?)";
            try (java.sql.PreparedStatement pst2 = conn.prepareStatement(sql2)) {
                for (int i = 0; i < tabel2.getRowCount(); i++) {
                    String idBarang1 = tabel2.getValueAt(i, 0).toString();
                    String namaBarang2 = tabel2.getValueAt(i, 3).toString();
                    String idBarang2 = getIdBarangByName(namaBarang2);
                    String supportStr = tabel2.getValueAt(i, 4).toString().replace("%", "");
                    double support = Double.parseDouble(supportStr);
                    String confidenceStr = tabel2.getValueAt(i, 5).toString().replace("%", "");
                    double confidence = Double.parseDouble(confidenceStr);

                    if (support >= minimalSupport && confidence >= minimalConfidence) {
                        pst2.setString(1, idBarang1);
                        pst2.setString(2, idBarang2);
                        pst2.setDouble(3, support);
                        pst2.setDouble(4, confidence);
                        pst2.setDate(5, tanggal);
                        pst2.addBatch();
                    }
                }
                pst2.executeBatch();
            }

            String sql3 = "INSERT INTO apriori_3_itemset (id_barang_1, id_barang_2, id_barang_3, support, confidence, tanggal_analisa) VALUES (?, ?, ?, ?, ?, ?)";
            try (java.sql.PreparedStatement pst3 = conn.prepareStatement(sql3)) {
                for (int i = 0; i < tabel3.getRowCount(); i++) {
                    String idBarang1 = tabel3.getValueAt(i, 0).toString();
                    String namaBarang2 = tabel3.getValueAt(i, 3).toString();
                    String namaBarang3 = tabel3.getValueAt(i, 4).toString();
                    String idBarang2 = getIdBarangByName(namaBarang2);
                    String idBarang3 = getIdBarangByName(namaBarang3);
                    String supportStr = tabel3.getValueAt(i, 5).toString().replace("%", "");
                    double support = Double.parseDouble(supportStr);
                    String confidenceStr = tabel3.getValueAt(i, 6).toString().replace("%", "");
                    double confidence = Double.parseDouble(confidenceStr);
                    if (support >= minimalSupport && confidence >= minimalConfidence) {
                        pst3.setString(1, idBarang1);
                        pst3.setString(2, idBarang2);
                        pst3.setString(3, idBarang3);
                        pst3.setDouble(4, support);
                        pst3.setDouble(5, confidence);
                        pst3.setDate(6, tanggal);
                        pst3.addBatch();
                    }
                }
                pst3.executeBatch();
            }

            Notification notif = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.SUCCESS,
                    Notification.Location.TOP_CENTER,
                    "Berhasil menyimpan data hasil analisa!"
            );
            notif.showNotification();
            clear();
        } catch (NumberFormatException | SQLException e) {
            e.printStackTrace();
            Notification notif = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.ERROR,
                    Notification.Location.TOP_CENTER,
                    "Gagal menyimpan data hasil analisa!"
            );
            notif.showNotification();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan hasil analisa: " + e.getMessage());
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        clear();
    }//GEN-LAST:event_btnBatalActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.Button btnBatal;
    private component.Button btnPola;
    private component.Button btnSimpan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel labelNamaTabel;
    private javax.swing.JLabel labelNamaTabel1;
    private javax.swing.JLabel labelNamaTabel2;
    private component.Panel panel1;
    private component.Panel panel2;
    private javax.swing.JTable tabel1;
    private javax.swing.JTable tabel2;
    private javax.swing.JTable tabel3;
    private com.toedter.calendar.JDateChooser tanggalAnalisa;
    private component.TextField txtJumlah;
    private component.TextField txtMinimalConfidence;
    private component.TextField txtMinimalSupport;
    private component.UnderlineLabel underlineLabel1;
    private component.UnderlineLabel underlineLabel2;
    private component.UnderlineLabel underlineLabel3;
    private component.UnderlineLabel underlineLabel4;
    // End of variables declaration//GEN-END:variables
}
