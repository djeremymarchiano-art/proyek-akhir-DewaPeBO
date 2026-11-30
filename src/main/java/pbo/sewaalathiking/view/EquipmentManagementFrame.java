/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package pbo.sewaalathiking.view;

import pbo.sewaalathiking.entity.Equipment;
import pbo.sewaalathiking.entity.User;
import pbo.sewaalathiking.repository.EquipmentRepository;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Image;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author ASUS
 */
public class EquipmentManagementFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(EquipmentManagementFrame.class.getName());

    private String currentImagePath = null;
    private List<Equipment> equipmentList;
    private User currentUser;
    private final EquipmentRepository equipmentRepo = new EquipmentRepository();
    private int selectedEquipmentId = -1;
    
    /**
     * Creates new form EquipmentManagementFrame
     */
    public EquipmentManagementFrame() {
        initComponents();
        this.setLocationRelativeTo(null);
    }
    
    public EquipmentManagementFrame(User user) {
        initComponents();
        this.currentUser = user;
        this.setLocationRelativeTo(null);
        
        comboKategori.setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[]{"Tenda", "Tas Gunung", "Alat Tidur", "Alat Masak", "Penerangan", "Lainnya"}
        ));
        
        setupTable();
        loadDataAlat();
    }
    
    private void setupTable() {
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama Alat", "Kategori", "Harga/Hari", "Total Stok", "Stok Tersedia"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelAlat.setModel(model);
    }
    private void loadDataAlat() {
        DefaultTableModel model = (DefaultTableModel) tabelAlat.getModel();
        model.setRowCount(0);

        equipmentList = equipmentRepo.getAllEquipment();
        for (Equipment eq : equipmentList) {
            model.addRow(new Object[]{
                eq.getId(),
                eq.getName(),
                eq.getCategory(),
                eq.getPricePerDay(),
                eq.getTotalStock(),
                eq.getAvailableStock()
            });
        }
    }
    private void resetForm() {
        selectedEquipmentId = -1;
    currentImagePath = null;
    fieldNama.setText("");
    comboKategori.setSelectedIndex(0);
    fieldHarga.setText("");
    fieldTotalStok.setText("");
    fieldStokTersedia.setText("");
    tampilkanGambar(null);
    tabelAlat.clearSelection();
    }
    
    private void tampilkanGambar(String path) {
        if (path != null && !path.isEmpty()) {
            File file = new File(path);
            if (file.exists()) {
                ImageIcon icon = new ImageIcon(path);
                int width = lblPreviewGambar.getWidth() > 0 ? lblPreviewGambar.getWidth() : 140;
                int height = lblPreviewGambar.getHeight() > 0 ? lblPreviewGambar.getHeight() : 140;
                Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                lblPreviewGambar.setIcon(new ImageIcon(scaled));
                lblPreviewGambar.setText("");
                return;
            }
        }
        lblPreviewGambar.setIcon(null);
        lblPreviewGambar.setText("No Image");
    }
    
    // Helper validasi input form alat (isUpdate = true saat menekan tombol Ubah)
    private Equipment validasiInputAlat(boolean isUpdate) {
        String nama = fieldNama.getText().trim();
        String kategori = comboKategori.getSelectedItem().toString();
        String hargaStr = fieldHarga.getText().trim();
        String totalStr = fieldTotalStok.getText().trim();
        String tersediaStr = fieldStokTersedia.getText().trim();

        // 1. Validasi Nama Alat
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama alat wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            fieldNama.requestFocus();
            return null;
        }
        if (nama.length() < 3 || nama.matches("^[0-9]+$")) {
            JOptionPane.showMessageDialog(this, "Nama alat minimal 3 karakter dan tidak boleh hanya berisi angka!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            fieldNama.requestFocus();
            return null;
        }

        // Cek duplikasi nama alat di daftar yang sudah ada
        if (equipmentList != null) {
            for (Equipment existing : equipmentList) {
                if (existing.getName().equalsIgnoreCase(nama)) {
                    if (!isUpdate || existing.getId() != selectedEquipmentId) {
                        JOptionPane.showMessageDialog(this, "Nama alat \"" + nama + "\" sudah terdaftar!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                        fieldNama.requestFocus();
                        return null;
                    }
                }
            }
        }

        // 2. Validasi Harga Sewa per Hari
        double harga;
        if (hargaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Harga sewa wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            fieldHarga.requestFocus();
            return null;
        }
        try {
            harga = Double.parseDouble(hargaStr);
            if (harga < 1000) {
                JOptionPane.showMessageDialog(this, "Harga sewa minimal Rp 1.000 per hari!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                fieldHarga.requestFocus();
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga sewa harus berupa angka valid (tanpa titik/huruf)!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            fieldHarga.requestFocus();
            return null;
        }

        // 3. Validasi Total Stok
        int totalStok;
        if (totalStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Total stok wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            fieldTotalStok.requestFocus();
            return null;
        }
        try {
            totalStok = Integer.parseInt(totalStr);
            if (totalStok <= 0) {
                JOptionPane.showMessageDialog(this, "Total stok minimal 1 unit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                fieldTotalStok.requestFocus();
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Total stok harus berupa bilangan bulat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            fieldTotalStok.requestFocus();
            return null;
        }

        // 4. Validasi Stok Tersedia
        int stokTersedia;
        try {
            stokTersedia = tersediaStr.isEmpty() ? totalStok : Integer.parseInt(tersediaStr);
            if (stokTersedia < 0 || stokTersedia > totalStok) {
                JOptionPane.showMessageDialog(this, "Stok tersedia harus antara 0 sampai " + totalStok + "!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                fieldStokTersedia.requestFocus();
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stok tersedia harus berupa bilangan bulat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            fieldStokTersedia.requestFocus();
            return null;
        }

        int id = isUpdate ? selectedEquipmentId : 0;
        return new Equipment(id, nama, kategori, harga, totalStok, stokTersedia, currentImagePath);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        fieldNama = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        comboKategori = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        fieldHarga = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        fieldTotalStok = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        fieldStokTersedia = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        lblPreviewGambar = new javax.swing.JLabel();
        btnPilihGambar = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelAlat = new javax.swing.JTable();
        btnTambah = new javax.swing.JButton();
        btnKembali = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(45, 106, 79));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Kelola Data Alat Hiking ");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 2, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Tambah, ubah dan kelola stok alat anda");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(jLabel5))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(48, 48, 48)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setForeground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setText("Nama Alat");

        fieldNama.addActionListener(this::fieldNamaActionPerformed);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Kategori");

        comboKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        comboKategori.addPropertyChangeListener(this::comboKategoriPropertyChange);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Harga Sewa/Hari");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Total Stok");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Stok Tersedia");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setText("Preview Gambar");

        lblPreviewGambar.setText("No Image");
        lblPreviewGambar.setMaximumSize(new java.awt.Dimension(140, 140));
        lblPreviewGambar.setMinimumSize(new java.awt.Dimension(140, 140));
        lblPreviewGambar.setPreferredSize(new java.awt.Dimension(140, 140));

        btnPilihGambar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnPilihGambar.setText("Pilih Gambar");
        btnPilihGambar.addActionListener(this::btnPilihGambarActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jLabel1)
                                        .addComponent(fieldNama)
                                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(comboKategori, 0, 101, Short.MAX_VALUE)
                                        .addComponent(jLabel2)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(fieldHarga)
                                        .addComponent(fieldTotalStok)
                                        .addComponent(fieldStokTersedia, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel8))
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(btnPilihGambar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(15, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPreviewGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fieldNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(comboKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fieldHarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fieldTotalStok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fieldStokTersedia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPreviewGambar, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPilihGambar)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        tabelAlat.setBackground(new java.awt.Color(242, 242, 242));
        tabelAlat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Nama Alat", "Kategori", "Harga/Hari", "Total Stok", "Stok"
            }
        ));
        tabelAlat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelAlatMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabelAlat);

        btnTambah.setBackground(new java.awt.Color(45, 106, 79));
        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah");
        btnTambah.addActionListener(this::btnTambahActionPerformed);

        btnKembali.setBackground(new java.awt.Color(108, 117, 125));
        btnKembali.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnKembali.setForeground(new java.awt.Color(255, 255, 255));
        btnKembali.setText("Kembali");
        btnKembali.addActionListener(this::btnKembaliActionPerformed);

        btnUbah.setBackground(new java.awt.Color(45, 106, 79));
        btnUbah.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnUbah.setForeground(new java.awt.Color(255, 255, 255));
        btnUbah.setText("Ubah");
        btnUbah.addActionListener(this::btnUbahActionPerformed);

        btnHapus.setBackground(new java.awt.Color(220, 53, 69));
        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnReset.setForeground(new java.awt.Color(33, 37, 41));
        btnReset.setText("Reset");
        btnReset.addActionListener(this::btnResetActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(btnTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnReset)
                        .addGap(18, 18, 18)
                        .addComponent(btnKembali)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 396, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnKembali)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnReset))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(9, 9, 9))
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void comboKategoriPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_comboKategoriPropertyChange
        // TODO add your handling code here:
    }//GEN-LAST:event_comboKategoriPropertyChange

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        Equipment eq = validasiInputAlat(false);
        if (eq == null) return;

        if (equipmentRepo.addEquipment(eq)) {
            JOptionPane.showMessageDialog(this, "Alat berhasil ditambahkan!");
            loadDataAlat();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambah alat.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnTambahActionPerformed

    private void tabelAlatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelAlatMouseClicked
        int row = tabelAlat.getSelectedRow();
        if (row != -1) {
            Equipment eq = equipmentList.get(row);
            selectedEquipmentId = eq.getId();
            fieldNama.setText(eq.getName());
            comboKategori.setSelectedItem(eq.getCategory());
            fieldHarga.setText(String.format("%.0f", eq.getPricePerDay()));
            fieldTotalStok.setText(String.valueOf(eq.getTotalStock()));
            fieldStokTersedia.setText(String.valueOf(eq.getAvailableStock()));

            currentImagePath = eq.getImagePath();
            tampilkanGambar(currentImagePath);
        }
    }//GEN-LAST:event_tabelAlatMouseClicked

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        if (selectedEquipmentId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih alat dari tabel yang ingin diubah terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Equipment eq = validasiInputAlat(true);
        if (eq == null) return;

        if (equipmentRepo.updateEquipment(eq)) {
            JOptionPane.showMessageDialog(this, "Data alat berhasil diperbarui!");
            loadDataAlat();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data alat.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (selectedEquipmentId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih alat dari tabel yang ingin dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus alat \"" + fieldNama.getText() + "\"?\nRiwayat transaksi terkait alat ini juga akan terhapus.",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (equipmentRepo.deleteEquipment(selectedEquipmentId)) {
                JOptionPane.showMessageDialog(this, "Alat berhasil dihapus!");
                loadDataAlat();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus alat.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKembaliActionPerformed
        new AdminDashboardFrame(currentUser).setVisible(true);
        this.dispose();
    
    }//GEN-LAST:event_btnKembaliActionPerformed

    private void btnPilihGambarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihGambarActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                // Buat folder 'images' di direktori proyek jika belum ada
                File folderImages = new File("images");
                if (!folderImages.exists()) {
                    folderImages.mkdirs();
                }

                // Beri nama unik agar tidak menimpa file lain
                String newFileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                File destFile = new File(folderImages, newFileName);
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                currentImagePath = "images/" + newFileName;
                tampilkanGambar(currentImagePath);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal memuat gambar: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnPilihGambarActionPerformed

    private void fieldNamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fieldNamaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_fieldNamaActionPerformed

    /**
     * @param args the command line arguments
     */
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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new EquipmentManagementFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnKembali;
    private javax.swing.JButton btnPilihGambar;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> comboKategori;
    private javax.swing.JTextField fieldHarga;
    private javax.swing.JTextField fieldNama;
    private javax.swing.JTextField fieldStokTersedia;
    private javax.swing.JTextField fieldTotalStok;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblPreviewGambar;
    private javax.swing.JTable tabelAlat;
    // End of variables declaration//GEN-END:variables
}