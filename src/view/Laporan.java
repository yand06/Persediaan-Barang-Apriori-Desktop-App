package view;

import component.CustomCellRenderer;
import component.CustomHeaderRenderer;
import component.ModernScrollBarUI;
import controller.DBConnect;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.HeadlessException;
import java.awt.Image;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import notification.Notification;

public class Laporan extends javax.swing.JPanel {

    private final Connection conn = new DBConnect().connect();
    ImageIcon icon = new ImageIcon("src/component/success.png");

    public Laporan() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        tableName.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tableName.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tableName.getTableHeader().setReorderingAllowed(false);
        tableName.getTableHeader().setResizingAllowed(false);
        tableName.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tableName.setRowHeight(30);
        pilihLaporan();
        addHoverEffect(btnCetak);
        cbbPilihLaporan.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = (String) e.getItem();
                pilihLaporan();
                System.out.println("Item terpilih:  " + selected);
            } else {
                System.out.println("Error Combo Box Type.");
            }
        });
        jScrollPane1.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        jScrollPane1.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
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

    private void pilihLaporan() {
        String pilihLaporan = cbbPilihLaporan.getSelectedItem().toString();
        switch (pilihLaporan) {
            case "Laporan Data Barang":
                labelNamaTabel.setText("Tabel Data Barang");
                loadDataBarang();
                break;
            case "Laporan Data Permintaan":
                labelNamaTabel.setText("Tabel Data Permintaan");
                loadDataPermintaanBarang();
                break;
            case "Laporan Hasil Apriori 1-Itemset":
                labelNamaTabel.setText("Tabel Hasil Apriori 1-Itemset");
                loadHasilApriori1Itemset();
                break;
            case "Laporan Hasil Apriori 2-Itemset":
                labelNamaTabel.setText("Tabel Hasil Apriori 2-Itemset");
                loadHasilApriori2Itemset();
                break;
            case "Laporan Hasil Apriori 3-Itemset":
                labelNamaTabel.setText("Tabel Hasil Apriori 3-Itemset");
                loadHasilApriori3Itemset();
                break;
            default:
                System.out.println("Error.");
                break;
        }
    }

    private void loadDataBarang() {
        DefaultTableModel model = (DefaultTableModel) tableName.getModel();
        model.setColumnCount(0);
        model.addColumn("No");
        model.addColumn("Kode Barang");
        model.addColumn("Nama Barang");
        model.addColumn("Stok");
        model.addColumn("Satuan");
        model.setRowCount(0); // Clear existing data

        String sql = "SELECT * FROM stock_barang";

        try (Statement stat = conn.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
            int i = 0;
            while (rs.next()) {
                i++;
                String a = rs.getString("kode_barang");
                String b = rs.getString("nama_barang");
                String c = rs.getString("stok");
                String d = rs.getString("satuan");

                model.addRow(new Object[]{i, a, b, c, d});
            }
            tableName.getColumnModel().getColumn(0).setMinWidth(50);
            tableName.getColumnModel().getColumn(0).setMaxWidth(50);
            tableName.getColumnModel().getColumn(3).setMinWidth(100);
            tableName.getColumnModel().getColumn(3).setMaxWidth(100);
            tableName.getColumnModel().getColumn(4).setMinWidth(100);
            tableName.getColumnModel().getColumn(4).setMaxWidth(100);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data barang: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataPermintaanBarang() {
        DefaultTableModel model = (DefaultTableModel) tableName.getModel();
        model.setColumnCount(0);
        model.addColumn("No");
        model.addColumn("No Permintaan");
        model.addColumn("Tanggal Permintaan");
        model.addColumn("Nama Barang");
        model.addColumn("Jumlah");
        model.addColumn("Satuan");
        model.setRowCount(0); // Clear existing data

        String sql = "SELECT "
                + "pb.no_permintaan, "
                + "pb.tanggal_permintaan, "
                + "pb.jumlah_barang, "
                + "sb.nama_barang, "
                + "sb.satuan "
                + "FROM permintaan_barang pb "
                + "JOIN stock_barang sb ON pb.id_stock_barang = sb.id "
                + "ORDER BY pb.tanggal_permintaan DESC;";

        try (Statement stat = conn.createStatement(); ResultSet rs = stat.executeQuery(sql)) {

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMMM yyyy");
            int i = 0;
            while (rs.next()) {
                i++;
                String a = rs.getString("no_permintaan");
                Date b = rs.getDate("tanggal_permintaan");
                String tglPermintaan = sdf.format(b);
                String c = rs.getString("nama_barang");
                String d = rs.getString("jumlah_barang");
                String e = rs.getString("satuan");

                model.addRow(new Object[]{i, a, tglPermintaan, c, d, e});
            }
            tableName.getColumnModel().getColumn(0).setMinWidth(50);
            tableName.getColumnModel().getColumn(0).setMaxWidth(50);
            tableName.getColumnModel().getColumn(4).setMinWidth(100);
            tableName.getColumnModel().getColumn(4).setMaxWidth(100);
            tableName.getColumnModel().getColumn(5).setMinWidth(100);
            tableName.getColumnModel().getColumn(5).setMaxWidth(100);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data barang: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadHasilApriori1Itemset() {
        DefaultTableModel model = (DefaultTableModel) tableName.getModel();
        model.setColumnCount(0);
        model.addColumn("No");
        model.addColumn("Tanggal Analisa");
        model.addColumn("Nama Barang");
        model.addColumn("Support");
        model.addColumn("Confidence");
        model.setRowCount(0);

        String sql = "SELECT "
                + " a.id, "
                + " a.id_barang, "
                + " s.nama_barang, "
                + " a.support, "
                + " a.confidence, "
                + " a.tanggal_analisa "
                + "FROM apriori_1_itemset a "
                + "JOIN stock_barang s ON a.id_barang = s.id;";

        try (Statement stat = conn.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
            int i = 0;
            while (rs.next()) {
                i++;
                Date rawDate = rs.getDate("tanggal_analisa");
                String formattedDate = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID")).format(rawDate);
                String namaBarang = rs.getString("nama_barang");
                int support = rs.getInt("support");
                int confidence = rs.getInt("confidence");
                String persenSupport = String.valueOf(support).replace(".", "");
                String persenConfidence = String.valueOf(confidence).replace(".", "");

                model.addRow(new Object[]{i, formattedDate, namaBarang, persenSupport + "%", persenConfidence + "%"});
            }
            tableName.getColumnModel().getColumn(0).setMinWidth(50);
            tableName.getColumnModel().getColumn(0).setMaxWidth(50);
            tableName.getColumnModel().getColumn(0).setMinWidth(50);
            tableName.getColumnModel().getColumn(0).setMaxWidth(50);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data barang: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadHasilApriori2Itemset() {
        DefaultTableModel model = (DefaultTableModel) tableName.getModel();
        model.setColumnCount(0);
        model.addColumn("No");
        model.addColumn("Tanggal Analisa");
        model.addColumn("Nama Barang 1");
        model.addColumn("Nama Barang 2");
        model.addColumn("Support");
        model.addColumn("Confidence");
        model.setRowCount(0); // Clear existing data

        String sql = "SELECT "
                + " a.id, "
                + " a.id_barang_1, "
                + " sb1.nama_barang AS nama_barang_1, "
                + " a.id_barang_2, "
                + " sb2.nama_barang AS nama_barang_2, "
                + " a.support, "
                + " a.confidence, "
                + " a.tanggal_analisa "
                + "FROM apriori_2_itemset a "
                + "JOIN stock_barang sb1 ON a.id_barang_1 = sb1.id "
                + "JOIN stock_barang sb2 ON a.id_barang_2 = sb2.id;";

        try (Statement stat = conn.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
            int i = 0;
            while (rs.next()) {
                i++;
                Date rawDate = rs.getDate("tanggal_analisa");
                String formattedDate = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID")).format(rawDate);
                String namaBarang1 = rs.getString("nama_barang_1");
                String namaBarang2 = rs.getString("nama_barang_2");
                int support = rs.getInt("support");
                int confidence = rs.getInt("confidence");
                String persenSupport = String.valueOf(support).replace(".", "");
                String persenConfidence = String.valueOf(confidence).replace(".", "");

                model.addRow(new Object[]{i, formattedDate, namaBarang1, namaBarang2, persenSupport + "%", persenConfidence + "%"});
            }
            tableName.getColumnModel().getColumn(0).setMinWidth(50);
            tableName.getColumnModel().getColumn(0).setMaxWidth(50);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data barang: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadHasilApriori3Itemset() {
        DefaultTableModel model = (DefaultTableModel) tableName.getModel();
        model.setColumnCount(0);
        model.addColumn("No");
        model.addColumn("Tanggal Analisa");
        model.addColumn("Nama Barang 1");
        model.addColumn("Nama Barang 2");
        model.addColumn("Nama Barang 3");
        model.addColumn("Support");
        model.addColumn("Confidence");
        model.setRowCount(0); // Clear existing data

        String sql = "SELECT "
                + " a.id, "
                + " a.id_barang_1, "
                + " sb1.nama_barang AS nama_barang_1, "
                + " a.id_barang_2, "
                + " sb2.nama_barang AS nama_barang_2, "
                + " a.id_barang_3, "
                + " sb3.nama_barang AS nama_barang_3, "
                + " a.support, "
                + " a.confidence, "
                + " a.tanggal_analisa "
                + "FROM apriori_3_itemset a "
                + "JOIN stock_barang sb1 ON a.id_barang_1 = sb1.id "
                + "JOIN stock_barang sb2 ON a.id_barang_2 = sb2.id "
                + "JOIN stock_barang sb3 ON a.id_barang_3 = sb3.id;";

        try (Statement stat = conn.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
            int i = 0;
            while (rs.next()) {
                i++;
                Date rawDate = rs.getDate("tanggal_analisa");
                String formattedDate = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID")).format(rawDate);
                String namaBarang1 = rs.getString("nama_barang_1");
                String namaBarang2 = rs.getString("nama_barang_2");
                String namaBarang3 = rs.getString("nama_barang_3");
                int support = rs.getInt("support");
                int confidence = rs.getInt("confidence");
                String persenSupport = String.valueOf(support).replace(".", "");
                String persenConfidence = String.valueOf(confidence).replace(".", "");

                model.addRow(new Object[]{i, formattedDate, namaBarang1, namaBarang2, namaBarang3, persenSupport + "%", persenConfidence + "%"});
            }
            tableName.getColumnModel().getColumn(0).setMinWidth(50);
            tableName.getColumnModel().getColumn(0).setMaxWidth(50);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data barang: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakLaporan(String reportStream) {
        try {
            // 1. Ambil gambar logo dari resource (dalam folder /icons di resources)
            InputStream logoStream = getClass().getResourceAsStream("/icons/logoApp.png");
            if (logoStream == null) {
                throw new IOException("File logoApp.png tidak ditemukan di path /icons/");
            }

            // 2. Baca gambar menjadi BufferedImage
            BufferedImage logoImage = ImageIO.read(logoStream);
            if (logoImage == null) {
                throw new IOException("Gagal membaca isi gambar logoApp.png.");
            }

            // 3. Masukkan gambar sebagai parameter laporan
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("logoPath", logoImage); // Harus cocok dengan nama parameter di .jrxml

            // 4. Tampilkan notifikasi sukses (jika ada)
            Notification notif = new Notification(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    Notification.Type.SUCCESS,
                    Notification.Location.TOP_CENTER,
                    "Berhasil mencetak laporan!"
            );
            notif.showNotification();

            JOptionPane.showMessageDialog(
                    null,
                    "Berhasil mencetak laporan!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE,
                    icon
            );

            // 5. Load file template report
            InputStream printReportStream = getClass().getResourceAsStream(reportStream);
            if (printReportStream == null) {
                throw new IOException("Template laporan tidak ditemukan: " + reportStream);
            }

            // 6. Isi laporan dan tampilkan
            JasperPrint jasperPrint = JasperFillManager.fillReport(printReportStream, parameters, conn);

            // 7. Buat JasperViewer dalam mode viewer
            JasperViewer viewer = new JasperViewer(jasperPrint, false);

            // 8. Ambil JFrame internal dan set fullscreen
            java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(viewer.getContentPane());
            if (window instanceof java.awt.Frame) {
                java.awt.Frame frame = (java.awt.Frame) window;
                frame.setExtendedState(JFrame.MAXIMIZED_BOTH); // Fullscreen
            }

            viewer.setVisible(true); // Tampilkan setelah diatur ukuran
        } catch (HeadlessException | IOException | JRException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mencetak laporan: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        cbbPilihLaporan = new component.UnderlineComboBox();
        jLabel2 = new javax.swing.JLabel();
        btnCetak = new component.Button();
        labelNamaTabel = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableName = new javax.swing.JTable();

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomRight(10);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Laporan");

        cbbPilihLaporan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Laporan Data Barang", "Laporan Data Permintaan", "Laporan Hasil Apriori 1-Itemset", "Laporan Hasil Apriori 2-Itemset", "Laporan Hasil Apriori 3-Itemset" }));
        cbbPilihLaporan.setFont(new java.awt.Font("Sans Serif", 1, 14)); // NOI18N

        jLabel2.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Pilih Laporan :");

        btnCetak.setBackground(new java.awt.Color(229, 229, 229));
        btnCetak.setForeground(new java.awt.Color(0, 0, 0));
        btnCetak.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Print.png"))); // NOI18N
        btnCetak.setText("Cetak");
        btnCetak.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnCetak.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakActionPerformed(evt);
            }
        });

        labelNamaTabel.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        labelNamaTabel.setForeground(new java.awt.Color(0, 0, 0));
        labelNamaTabel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        labelNamaTabel.setText("Nama Tabel");

        tableName.setBackground(new java.awt.Color(244, 244, 244));
        tableName.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tableName.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Kode Barang", "Nama Barang", "Stok", "Satuan"
            }
        ));
        tableName.setRowHeight(30);
        jScrollPane1.setViewportView(tableName);

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbbPilihLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 313, Short.MAX_VALUE)
                        .addComponent(btnCetak, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(labelNamaTabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1))
                .addGap(40, 40, 40))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbbPilihLaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCetak, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(labelNamaTabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1)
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

    private void btnCetakActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakActionPerformed
        switch (labelNamaTabel.getText()) {
            case "Tabel Data Barang":
                cetakLaporan("/report/DataBarang.jasper");
                break;
            case "Tabel Data Permintaan":
                cetakLaporan("/report/DataPermintaanBarang.jasper");
                break;
            case "Tabel Hasil Apriori 1-Itemset":
                cetakLaporan("/report/Apriori1Itemset.jasper");
                break;
            case "Tabel Hasil Apriori 2-Itemset":
                cetakLaporan("/report/Apriori2Itemset.jasper");
                break;
            case "Tabel Hasil Apriori 3-Itemset":
                cetakLaporan("/report/Apriori3Itemset.jasper");
                break;
            default:
                Notification notif = new Notification((Frame) SwingUtilities
                        .getWindowAncestor(this), Notification.Type.ERROR,
                        Notification.Location.TOP_CENTER,
                        "Gagal mencetak laporan!");
                notif.showNotification();
                JOptionPane.showMessageDialog(this, "Gagal menampilkan laporan.");
                break;
        }
    }//GEN-LAST:event_btnCetakActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.Button btnCetak;
    private component.UnderlineComboBox cbbPilihLaporan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel labelNamaTabel;
    private component.Panel panel1;
    private javax.swing.JTable tableName;
    // End of variables declaration//GEN-END:variables
}
