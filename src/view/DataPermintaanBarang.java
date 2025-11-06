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
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import notification.Notification;

public class DataPermintaanBarang extends javax.swing.JPanel {

    private final Connection conn = new DBConnect().connect();
    private TableRowSorter<DefaultTableModel> sorterDataBarang;
    String id, satuan;

    public DataPermintaanBarang() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        tabelPermintaanBarang.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelPermintaanBarang.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelPermintaanBarang.getTableHeader().setReorderingAllowed(false);
        tabelPermintaanBarang.getTableHeader().setResizingAllowed(false);
        tabelPermintaanBarang.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabelPermintaanBarang.setRowHeight(30);
        component.Button[] buttons = {btnSimpan, btnUbah, btnHapus, btnBersih};
        for (component.Button btn : buttons) {
            addHoverEffect(btn);
        }
        addHoverEffectBtnPilih();
        clear();
        jScrollPane1.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        jScrollPane1.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        addPlaceholder(txtCari, "Pencarian Permintaan Barang");
        initSorter();
    }

    private void initSorter() {
        DefaultTableModel model = (DefaultTableModel) tabelPermintaanBarang.getModel();
        if (sorterDataBarang == null) {
            sorterDataBarang = new TableRowSorter<>(model);
            tabelPermintaanBarang.setRowSorter(sorterDataBarang);
        } else {
            sorterDataBarang.setModel(model);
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

    private void addHoverEffectBtnPilih() {
        btnPilihBarang.setBackground(new java.awt.Color(181, 181, 181));

        btnPilihBarang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnPilihBarang.setBackground(new java.awt.Color(183, 221, 249));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnPilihBarang.setBackground(new java.awt.Color(181, 181, 181));
            }
        });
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

    private void clear() {
        loadDataPermintaanBarang();
        txtNoPermintaan.setText("Otomatis (Tidak Bisa Di Ubah)");
        tanggalPermintaan.setDate(new Date());
        txtJumlah.setText("");
        txtNamaBarang.setText("");
        loadDataPermintaanBarang();
    }

    public void addStockBarang(Date tanggalPermintaan, String jumlahBarang) {
        System.out.println("Memulai proses tambah barang...");
        String kodeBarang = generateNoPermintaan();
        System.out.println("Kode yang dihasilkan: " + kodeBarang);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String tglPermintaanFormat = sdf.format(tanggalPermintaan);

        String sql = "INSERT INTO permintaan_barang (no_permintaan, tanggal_permintaan, jumlah_barang, satuan, id_stock_barang) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = new DBConnect().connect(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kodeBarang);
            ps.setString(2, tglPermintaanFormat);
            ps.setString(3, jumlahBarang);
            ps.setString(4, satuan);
            ps.setString(5, id);

            ps.executeUpdate();
            System.out.println("Data berhasil ditambahkan.");
            Notification notif = new Notification((Frame) SwingUtilities
                    .getWindowAncestor(this), Notification.Type.SUCCESS,
                    Notification.Location.TOP_CENTER,
                    "Berhasil menyimpan data!");
            notif.showNotification();
            JOptionPane.showMessageDialog(this, "Data Berhasil DiSimpan!", "Tambah Data", JOptionPane.INFORMATION_MESSAGE);
            clear();
        } catch (SQLException e) {
            System.err.println("Data Gagal DiSimpan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateStockBarang(String noPermintaan, Date tanggalPermintaanRaw, String jumlahBarang) {
        String sql = "UPDATE permintaan_barang SET tanggal_permintaan = ?, jumlah_barang = ? WHERE no_permintaan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            // Format tanggal jadi yyyy-MM-dd
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String tanggalPermintaan = sdf.format(tanggalPermintaanRaw);

            ps.setString(1, tanggalPermintaan);
            ps.setString(2, jumlahBarang);
            ps.setString(3, noPermintaan);

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Data berhasil diperbarui.");
                Notification notif = new Notification((Frame) SwingUtilities
                        .getWindowAncestor(this), Notification.Type.SUCCESS,
                        Notification.Location.TOP_CENTER,
                        "Berhasil mengubah data!");
                notif.showNotification();
                JOptionPane.showMessageDialog(this, "Data Berhasil DiUbah!", "Ubah Data", JOptionPane.INFORMATION_MESSAGE);
                clear();
            } else {
                System.out.println("Kode permintaan tidak ditemukan.");
                JOptionPane.showMessageDialog(this, "Data Gagal DiUbah!", "Ubah Data", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteStockBarang(String noPermintaan) {
        String sql = "DELETE FROM permintaan_barang WHERE no_permintaan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, noPermintaan);
            int rowsDeleted = ps.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("Data berhasil dihapus.");
                Notification notif = new Notification((Frame) SwingUtilities
                        .getWindowAncestor(this), Notification.Type.SUCCESS,
                        Notification.Location.TOP_CENTER,
                        "Berhasil menghapus data!");
                notif.showNotification();
                JOptionPane.showMessageDialog(this, "Data Berhasil DiHapus!", "Hapus Data", JOptionPane.INFORMATION_MESSAGE);
                clear();
            } else {
                System.out.println("Kode barang tidak ditemukan.");
                JOptionPane.showMessageDialog(this, "Data Gagal DiHapus!", "Hapus Data", JOptionPane.ERROR);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadDataPermintaanBarang() {
        DefaultTableModel model = (DefaultTableModel) tabelPermintaanBarang.getModel();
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

            while (rs.next()) {
                String a = rs.getString("no_permintaan");
                Date b = rs.getDate("tanggal_permintaan");
                String tglPermintaan = sdf.format(b);
                String c = rs.getString("nama_barang");
                String d = rs.getString("jumlah_barang");
                String e = rs.getString("satuan");

                model.addRow(new Object[]{a, tglPermintaan, c, d, e});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data barang: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateBeforeSave() {
        if (txtJumlah.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama barang tidak boleh kosong!",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            txtJumlah.requestFocus();
            return false;
        }
        if (tanggalPermintaan.getDate() == null) {
            JOptionPane.showMessageDialog(this,
                    "Tanggal Permintaan barang tidak boleh kosong!",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            txtJumlah.requestFocus();
            return false;
        }

        return true;
    }

    private String generateNoPermintaan() {
        String prefix = "PO2025GCI-";
        String noPermintaan = prefix + "0001"; // Default
        String sql = "SELECT no_permintaan FROM permintaan_barang "
                + "WHERE no_permintaan LIKE '" + prefix + "%' "
                + "ORDER BY no_permintaan DESC LIMIT 1";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                String lastNoPermintaan = rs.getString("no_permintaan");

                // Ambil hanya bagian angka
                String lastNumStr = lastNoPermintaan.replace(prefix, "");  // Hasil: 0001
                int lastNum = Integer.parseInt(lastNumStr);                // Hasil: 1
                int nextNum = lastNum + 1;

                // Format ulang dengan leading zero
                noPermintaan = prefix + String.format("%04d", nextNum);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error generating no permintaan: " + e.getMessage());
        }
        return noPermintaan;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelPermintaanBarang = new javax.swing.JTable();
        btnSimpan = new component.Button();
        btnUbah = new component.Button();
        btnHapus = new component.Button();
        btnBersih = new component.Button();
        txtCari = new component.TextField();
        panel2 = new component.Panel();
        underlineLabel1 = new component.UnderlineLabel();
        txtNoPermintaan = new component.TextField();
        underlineLabel2 = new component.UnderlineLabel();
        txtJumlah = new component.TextField();
        underlineLabel3 = new component.UnderlineLabel();
        tanggalPermintaan = new com.toedter.calendar.JDateChooser();
        btnPilihBarang = new component.Button();
        underlineLabel4 = new component.UnderlineLabel();
        txtNamaBarang = new component.TextField();

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomRight(10);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Data Permintaan Barang");

        tabelPermintaanBarang.setBackground(new java.awt.Color(244, 244, 244));
        tabelPermintaanBarang.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabelPermintaanBarang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "No Permintaan", "Tanggal Permintaan", "Nama Barang", "Jumlah", "Satuan"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelPermintaanBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelPermintaanBarangMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabelPermintaanBarang);
        if (tabelPermintaanBarang.getColumnModel().getColumnCount() > 0) {
            tabelPermintaanBarang.getColumnModel().getColumn(0).setResizable(false);
            tabelPermintaanBarang.getColumnModel().getColumn(1).setResizable(false);
            tabelPermintaanBarang.getColumnModel().getColumn(2).setResizable(false);
            tabelPermintaanBarang.getColumnModel().getColumn(3).setResizable(false);
            tabelPermintaanBarang.getColumnModel().getColumn(4).setResizable(false);
        }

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

        btnUbah.setBackground(new java.awt.Color(229, 229, 229));
        btnUbah.setForeground(new java.awt.Color(0, 0, 0));
        btnUbah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Update.png"))); // NOI18N
        btnUbah.setText("Ubah");
        btnUbah.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnUbah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahActionPerformed(evt);
            }
        });

        btnHapus.setBackground(new java.awt.Color(229, 229, 229));
        btnHapus.setForeground(new java.awt.Color(0, 0, 0));
        btnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Delete.png"))); // NOI18N
        btnHapus.setText("Hapus");
        btnHapus.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnBersih.setBackground(new java.awt.Color(229, 229, 229));
        btnBersih.setForeground(new java.awt.Color(0, 0, 0));
        btnBersih.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/cancel.png"))); // NOI18N
        btnBersih.setText("Batal");
        btnBersih.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        btnBersih.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBersihActionPerformed(evt);
            }
        });

        txtCari.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCariKeyTyped(evt);
            }
        });

        panel2.setBackground(new java.awt.Color(244, 244, 244));
        panel2.setRoundBottomLeft(25);
        panel2.setRoundBottomRight(25);
        panel2.setRoundTopLeft(25);
        panel2.setRoundTopRight(25);

        underlineLabel1.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel1.setText("No Permintaan");
        underlineLabel1.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtNoPermintaan.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtNoPermintaan.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txtNoPermintaan.setText("Otomatis (Tidak Bisa Di Ubah)");
        txtNoPermintaan.setEnabled(false);

        underlineLabel2.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel2.setText("Jumlah");
        underlineLabel2.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtJumlah.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtJumlah.setHorizontalAlignment(javax.swing.JTextField.LEFT);

        underlineLabel3.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel3.setText("Tanggal");
        underlineLabel3.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        tanggalPermintaan.setBackground(new java.awt.Color(244, 244, 244));
        tanggalPermintaan.setForeground(new java.awt.Color(0, 0, 0));
        tanggalPermintaan.setDateFormatString("dd MMMM yyyy");
        tanggalPermintaan.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        btnPilihBarang.setBackground(new java.awt.Color(181, 181, 181));
        btnPilihBarang.setForeground(new java.awt.Color(0, 0, 0));
        btnPilihBarang.setText("Pilih Data Barang");
        btnPilihBarang.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnPilihBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPilihBarangActionPerformed(evt);
            }
        });

        underlineLabel4.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel4.setText("Nama Barang");
        underlineLabel4.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtNamaBarang.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtNamaBarang.setHorizontalAlignment(javax.swing.JTextField.LEFT);

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(underlineLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(underlineLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtNoPermintaan, javax.swing.GroupLayout.DEFAULT_SIZE, 239, Short.MAX_VALUE)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(30, 30, 30)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(underlineLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(underlineLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addComponent(txtNamaBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(btnPilihBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(tanggalPermintaan, javax.swing.GroupLayout.DEFAULT_SIZE, 336, Short.MAX_VALUE))
                .addGap(50, 50, 50))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(tanggalPermintaan, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                            .addComponent(underlineLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnPilihBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNamaBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(underlineLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNoPermintaan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(underlineLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(24, 24, 24))
        );

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnBersih, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(35, 35, 35))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addGap(25, 25, 25)
                .addComponent(panel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnBersih, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txtCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 530, Short.MAX_VALUE)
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

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        try {
            updateStockBarang(
                    txtNoPermintaan.getText(),
                    tanggalPermintaan.getDate(),
                    txtJumlah.getText());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnBersihActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBersihActionPerformed
        clear();
    }//GEN-LAST:event_btnBersihActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        if (validateBeforeSave()) {
            addStockBarang(
                    tanggalPermintaan.getDate(),
                    txtJumlah.getText()
            );
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        deleteStockBarang(txtNoPermintaan.getText());
    }//GEN-LAST:event_btnHapusActionPerformed

    private void tabelPermintaanBarangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelPermintaanBarangMouseClicked
        int pilih = tabelPermintaanBarang.getSelectedRow();
        if (pilih != -1) {
            String kodeBarang = tabelPermintaanBarang.getValueAt(pilih, 0).toString();
            String tanggalStr = tabelPermintaanBarang.getValueAt(pilih, 1).toString();
            String namaBarang = tabelPermintaanBarang.getValueAt(pilih, 2).toString();
            String jumlahBarang = tabelPermintaanBarang.getValueAt(pilih, 3).toString();

            txtNoPermintaan.setText(kodeBarang);
            txtNamaBarang.setText(namaBarang);

            try {
                // Format sesuai dengan format di loadDataPermintaanBarang
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy");
                Date parsedDate = sdf.parse(tanggalStr);
                tanggalPermintaan.setDate(parsedDate); // ✅ set ke JDateChooser
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal parsing tanggal: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            txtJumlah.setText(jumlahBarang);
        }
    }//GEN-LAST:event_tabelPermintaanBarangMouseClicked

    private void btnPilihBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihBarangActionPerformed
        try {
            PilihDataBarang pilihDataBarang = new PilihDataBarang();
            pilihDataBarang.setBarangSelectionListener(new PilihDataBarang.BarangSelectionListener() {
                @Override
                public void onBarangSelected(String idBarang, String namaBarang, String satuanBarang) {
                    id = idBarang;
                    txtNamaBarang.setText(namaBarang);
                    satuan = satuanBarang;
                    txtNamaBarang.setEditable(false);
                    System.out.println("Satuan Barang : " + id);
                    System.out.println("Satuan Barang : " + satuanBarang);
                }
            });
            pilihDataBarang.setVisible(true);
            pilihDataBarang.setResizable(false);
        } catch (Exception e) {
        }
    }//GEN-LAST:event_btnPilihBarangActionPerformed

    private void txtCariKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariKeyTyped
        if (sorterDataBarang == null) {
            return; // cegah NPE kalau belum siap
        }
        String text = txtCari.getText();
        if (text == null) {
            text = "";
        }
        text = text.trim();

        if (text.isEmpty()) {
            sorterDataBarang.setRowFilter(null);
        } else {
            try {
                sorterDataBarang.setRowFilter(RowFilter.regexFilter("(?i)" + text, 0, 1, 2, 3, 4));
            } catch (java.util.regex.PatternSyntaxException ex) {
                sorterDataBarang.setRowFilter(null);
            }
        }
    }//GEN-LAST:event_txtCariKeyTyped

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.Button btnBersih;
    private component.Button btnHapus;
    private component.Button btnPilihBarang;
    private component.Button btnSimpan;
    private component.Button btnUbah;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private component.Panel panel1;
    private component.Panel panel2;
    private javax.swing.JTable tabelPermintaanBarang;
    private com.toedter.calendar.JDateChooser tanggalPermintaan;
    private component.TextField txtCari;
    private component.TextField txtJumlah;
    private component.TextField txtNamaBarang;
    private component.TextField txtNoPermintaan;
    private component.UnderlineLabel underlineLabel1;
    private component.UnderlineLabel underlineLabel2;
    private component.UnderlineLabel underlineLabel3;
    private component.UnderlineLabel underlineLabel4;
    // End of variables declaration//GEN-END:variables
}
