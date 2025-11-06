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
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import notification.Notification;

public class DataBarang extends javax.swing.JPanel {

    private final Connection conn = new DBConnect().connect();
    private TableRowSorter<DefaultTableModel> sorterDataBarang;

    public DataBarang() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        tabelBarang.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelBarang.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelBarang.getTableHeader().setReorderingAllowed(false);
        tabelBarang.getTableHeader().setResizingAllowed(false);
        tabelBarang.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabelBarang.setRowHeight(30);
        component.Button[] buttons = {btnSimpan, btnUbah, btnHapus, btnBersih};
        for (component.Button btn : buttons) {
            addHoverEffect(btn);
        }
        jScrollPane1.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        jScrollPane1.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        loadDataBarang();
        initSorter();
        clear();
    }

    private void initSorter() {
        DefaultTableModel model = (DefaultTableModel) tabelBarang.getModel();
        if (sorterDataBarang == null) {
            sorterDataBarang = new TableRowSorter<>(model);
            tabelBarang.setRowSorter(sorterDataBarang);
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

    private void clear() {
        txtKodeBarang.setText("Otomatis (Tidak Bisa Di Ubah)");
        addPlaceholder(txtNamaBarang, "Nama Barang");
        addPlaceholder(txtStok, "Stok Barang");
        cbbSatuan.setSelectedIndex(0);
        addPlaceholder(txtCari, "Pencarian Barang");
        loadDataBarang();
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

    public void addStockBarang(String namaBarang, String stok, String satuan) {
        System.out.println("Memulai proses tambah barang...");
        String kodeBarang = generateKodeBarang();
        System.out.println("Kode yang dihasilkan: " + kodeBarang);

        String sql = "INSERT INTO stock_barang (kode_barang, nama_barang, stok, satuan) VALUES (?, ?, ?, ?)";

        try (Connection conn = new DBConnect().connect(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kodeBarang);
            ps.setString(2, namaBarang);
            ps.setString(3, stok);
            ps.setString(4, satuan);

            ps.executeUpdate();
            System.out.println("Data berhasil disimpan dengan kode: " + kodeBarang);
            Notification notif = new Notification((Frame) SwingUtilities
                    .getWindowAncestor(this), Notification.Type.SUCCESS,
                    Notification.Location.TOP_CENTER,
                    "Berhasil menyimpan data!");
            notif.showNotification();
            JOptionPane.showMessageDialog(this, "Data Berhasil DiSimpan!", "Tambah Data", JOptionPane.INFORMATION_MESSAGE);
            clear();
        } catch (SQLException e) {
            System.err.println("Error saat menyimpan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateStockBarang(String kodeBarang, String namaBarang, String stok, String satuan) {
        String sql = "UPDATE stock_barang SET nama_barang = ?, stok = ?, satuan = ? WHERE kode_barang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, namaBarang);
            ps.setString(2, stok);
            ps.setString(3, satuan);
            ps.setString(4, kodeBarang);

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
                System.out.println("Kode barang tidak ditemukan.");
                JOptionPane.showMessageDialog(this, "Data Gagal DiUbah!", "Ubah Data", JOptionPane.ERROR);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteStockBarang(String kodeBarang) {
        String sql = "DELETE FROM stock_barang WHERE kode_barang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kodeBarang);
            int rowsDeleted = ps.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("Data berhasil dihapus.");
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

    private void loadDataBarang() {
        DefaultTableModel model = (DefaultTableModel) tabelBarang.getModel();
        model.setRowCount(0); // Clear existing data

        String sql = "SELECT * FROM stock_barang";

        try (Statement stat = conn.createStatement(); ResultSet rs = stat.executeQuery(sql)) {

            while (rs.next()) {
                String a = rs.getString("kode_barang");
                String b = rs.getString("nama_barang");
                String c = rs.getString("stok");
                String d = rs.getString("satuan");

                model.addRow(new Object[]{a, b, c, d});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data barang: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateBeforeSave() {
        if (txtNamaBarang.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama barang tidak boleh kosong!",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            txtNamaBarang.requestFocus();
            return false;
        }

        if (cbbSatuan.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Silakan pilih satuan barang!",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            cbbSatuan.requestFocus();
            return false;
        }

        return true;
    }

    private String generateKodeBarang() {
        String kodeBarang = "INV/GCI/2025/0001"; // Default fallback

        try {
            String sql = "SELECT kode_barang FROM stock_barang "
                    + "WHERE kode_barang LIKE 'INV/GCI/2025/%' "
                    + "ORDER BY kode_barang DESC LIMIT 1";

            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    String lastKode = rs.getString("kode_barang");
                    String[] parts = lastKode.split("/");
                    if (parts.length == 4) {
                        int lastNum = Integer.parseInt(parts[3]);
                        int nextNum = lastNum + 1;
                        kodeBarang = String.format("INV/GCI/2025/%04d", nextNum);
                    }
                }
            }

        } catch (SQLException | NumberFormatException e) {
            System.err.println("Error generating kode barang: " + e.getMessage());
            e.printStackTrace();

            // Fallback jika error
            long timestamp = System.currentTimeMillis() % 10000;
            kodeBarang = String.format("INV/GCI/2025/%04d", timestamp);
        }

        return kodeBarang;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelBarang = new javax.swing.JTable();
        btnSimpan = new component.Button();
        btnUbah = new component.Button();
        btnHapus = new component.Button();
        btnBersih = new component.Button();
        txtCari = new component.TextField();
        panel2 = new component.Panel();
        underlineLabel1 = new component.UnderlineLabel();
        txtKodeBarang = new component.TextField();
        underlineLabel2 = new component.UnderlineLabel();
        txtNamaBarang = new component.TextField();
        underlineLabel3 = new component.UnderlineLabel();
        txtStok = new component.TextField();
        underlineLabel4 = new component.UnderlineLabel();
        cbbSatuan = new component.UnderlineComboBox();

        panel1.setBackground(new java.awt.Color(255, 255, 255));
        panel1.setRoundBottomRight(10);

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Data Barang");

        tabelBarang.setBackground(new java.awt.Color(244, 244, 244));
        tabelBarang.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        tabelBarang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Kode Barang", "Nama Barang", "Stok", "Satuan"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelBarangMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabelBarang);
        if (tabelBarang.getColumnModel().getColumnCount() > 0) {
            tabelBarang.getColumnModel().getColumn(0).setResizable(false);
            tabelBarang.getColumnModel().getColumn(1).setResizable(false);
            tabelBarang.getColumnModel().getColumn(2).setResizable(false);
            tabelBarang.getColumnModel().getColumn(3).setResizable(false);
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
        txtCari.setText("Pencarian Barang");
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
        underlineLabel1.setText("Kode Barang");
        underlineLabel1.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtKodeBarang.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtKodeBarang.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txtKodeBarang.setText("Otomatis (Tidak Bisa Di Ubah)");
        txtKodeBarang.setEnabled(false);

        underlineLabel2.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel2.setText("Nama Barang");
        underlineLabel2.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtNamaBarang.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtNamaBarang.setHorizontalAlignment(javax.swing.JTextField.LEFT);

        underlineLabel3.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel3.setText("Stok ");
        underlineLabel3.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        txtStok.setBackground(new java.awt.Color(255, 255, 255, 0));
        txtStok.setHorizontalAlignment(javax.swing.JTextField.LEFT);

        underlineLabel4.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel4.setText("Satuan");
        underlineLabel4.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N

        cbbSatuan.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbSatuan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Pilih Satuan", "Lembar", "Ikat", "Roll" }));
        cbbSatuan.setFont(new java.awt.Font("Sans Serif", 1, 14)); // NOI18N

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtNamaBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtKodeBarang, javax.swing.GroupLayout.DEFAULT_SIZE, 264, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 92, Short.MAX_VALUE)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(underlineLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(underlineLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtStok, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbbSatuan, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(underlineLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(underlineLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbbSatuan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(underlineLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtKodeBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNamaBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(underlineLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(25, 25, 25))
        );

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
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
                    .addComponent(txtCari, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 523, Short.MAX_VALUE)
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
        updateStockBarang(
                txtKodeBarang.getText(),
                txtNamaBarang.getText(),
                txtStok.getText(),
                cbbSatuan.getSelectedItem().toString());

    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnBersihActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBersihActionPerformed
        clear();
    }//GEN-LAST:event_btnBersihActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        if (validateBeforeSave()) {
            addStockBarang(
                    txtNamaBarang.getText(),
                    txtStok.getText(),
                    cbbSatuan.getSelectedItem().toString()
            );
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        deleteStockBarang(txtKodeBarang.getText());
        Notification notif = new Notification((Frame) SwingUtilities
                .getWindowAncestor(this), Notification.Type.SUCCESS,
                Notification.Location.TOP_CENTER,
                "Berhasil menghapus data!");
        notif.showNotification();
    }//GEN-LAST:event_btnHapusActionPerformed

    private void tabelBarangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelBarangMouseClicked
        int pilih = tabelBarang.getSelectedRow();
        if (pilih != -1) {
            String kodeBarang = tabelBarang.getValueAt(pilih, 0).toString();
            String namaBarang = tabelBarang.getValueAt(pilih, 1).toString();
            String ukuran = tabelBarang.getValueAt(pilih, 2).toString();
            String satuan = tabelBarang.getValueAt(pilih, 3).toString();

            txtKodeBarang.setText(kodeBarang);
            txtNamaBarang.setText(namaBarang);
            txtNamaBarang.setForeground(Color.BLACK);
            txtStok.setText(ukuran);
            txtStok.setForeground(Color.BLACK);
            cbbSatuan.setSelectedItem(satuan);
        }
    }//GEN-LAST:event_tabelBarangMouseClicked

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
    private component.Button btnSimpan;
    private component.Button btnUbah;
    private component.UnderlineComboBox cbbSatuan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private component.Panel panel1;
    private component.Panel panel2;
    private javax.swing.JTable tabelBarang;
    private component.TextField txtCari;
    private component.TextField txtKodeBarang;
    private component.TextField txtNamaBarang;
    private component.TextField txtStok;
    private component.UnderlineLabel underlineLabel1;
    private component.UnderlineLabel underlineLabel2;
    private component.UnderlineLabel underlineLabel3;
    private component.UnderlineLabel underlineLabel4;
    // End of variables declaration//GEN-END:variables
}
