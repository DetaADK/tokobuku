/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package penjualan;
import javax.swing.table.DefaultTableModel;
import koneksi.koneksi;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;
import java.time.LocalDate;

/**
 *
 * @author karnavarodeta
 */
public class penjualan extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(penjualan.class.getName());
    private DefaultTableModel model;
    /**
     * Creates new form penjualan
     */
    public penjualan() {
        initComponents();
        buatTabel();
        generateIdPenjualan();
        setTanggalHariIni();
        loadMember();
        loadBuku();
 
        // Agar saat buku dipilih, field langsung terisi
        cmbjdl.addActionListener(this::cmbjdlActionPerformed);
 
        // Diskon bisa diedit, grand total dihitung ulang saat berubah
        dis.setEditable(true);
        dis.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungGrandTotal();
            }
        });
    }

    private void buatTabel() {
        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // semua sel tidak bisa diedit langsung
            }
        };
        model.addColumn("ID Buku");
        model.addColumn("Judul");
        model.addColumn("Harga");
        model.addColumn("Jumlah");
        model.addColumn("Subtotal");
        tbl.setModel(model);
    }

    
    private void generateIdPenjualan() {
        try {
            Connection conn = koneksi.getKoneksi();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT id_penjualan FROM penjualan ORDER BY id_penjualan DESC LIMIT 1");
 
            if (rs.next()) {
                String lastId = rs.getString("id_penjualan"); // contoh: PJ003
                int angka = Integer.parseInt(lastId.substring(2)); // ambil 003 -> 3
                String newId = String.format("PJ%03d", angka + 1);  // PJ004
                id.setText(newId);
            } else {
                id.setText("PJ001");
            }
 
        } catch (Exception e) {
            id.setText("PJ001");
            JOptionPane.showMessageDialog(this, "Error generate ID: " + e.getMessage());
        }
    }
    
    private void setTanggalHariIni() {
        tgl.setText(LocalDate.now().toString()); // format: YYYY-MM-DD
        tgl.setEditable(false);
    }

    private void loadMember() {
        try {
            cmbmem.removeAllItems();
            Connection conn = koneksi.getKoneksi();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id_member, nama FROM member ORDER BY nama");
 
            while (rs.next()) {
                cmbmem.addItem(rs.getString("id_member") + " - " + rs.getString("nama"));
            }
 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load member: " + e.getMessage());
        }
    }

    private void loadBuku() {
        try {
            cmbjdl.removeAllItems();
            Connection conn = koneksi.getKoneksi();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id_buku, judul FROM buku ORDER BY judul");
 
            while (rs.next()) {
                cmbjdl.addItem(rs.getString("id_buku") + " - " + rs.getString("judul"));
            }
 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load buku: " + e.getMessage());
        }
    }

        private void cmbjdlActionPerformed(java.awt.event.ActionEvent evt) {
        if (cmbjdl.getSelectedItem() == null) return;
 
        try {
            String data = cmbjdl.getSelectedItem().toString();
            String idBuku = data.split(" - ")[0];
 
            Connection conn = koneksi.getKoneksi();
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT * FROM buku WHERE id_buku = ?");
            pst.setString(1, idBuku);
            ResultSet rs = pst.executeQuery();
 
            if (rs.next()) {
                idbuk.setText(rs.getString("id_buku"));
                hrg.setText(rs.getString("harga"));
                stk.setText(rs.getString("stok"));
            }
 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load buku: " + e.getMessage());
        }
    }


    private void hitungTotal() {
        int total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            total += Integer.parseInt(model.getValueAt(i, 4).toString());
        }
        tot.setText(String.valueOf(total));
        
        int diskonOtomatis = 0;
        if (total >= 5000) {
            diskonOtomatis = 500;
        } else if (total >= 2000) {
            diskonOtomatis = 200;
        } else if (total >= 1000) {
            diskonOtomatis = 100;
        }
        
        dis.setText(String.valueOf(diskonOtomatis));
        
        hitungGrandTotal();
    }

    private void hitungGrandTotal() {
        try {
            int total   = tot.getText().isEmpty() ? 0 : Integer.parseInt(tot.getText());
            int diskon  = dis.getText().isEmpty()  ? 0 : Integer.parseInt(dis.getText().trim());
 
            if (diskon < 0) diskon = 0;
            if (diskon > total) {
                JOptionPane.showMessageDialog(this, "Diskon tidak boleh melebihi total!");
                dis.setText("0");
                diskon = 0;
            }
 
            totsem.setText(String.valueOf(total - diskon));
 
        } catch (NumberFormatException e) {
            totsem.setText(tot.getText());
        }
    }
    
        private void simpanHeader(Connection conn, String idPenjualan, String idMember,
            double total, double diskon, double grandTotal) throws Exception {
 
        String sql = "INSERT INTO penjualan (id_penjualan, tgl_jual, id_member, total, diskon, grand_total) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
 
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, idPenjualan);
        pst.setString(2, tgl.getText());          // YYYY-MM-DD
        pst.setString(3, idMember);
        pst.setDouble(4, total);
        pst.setDouble(5, diskon);
        pst.setDouble(6, grandTotal);
        pst.executeUpdate();
    }
        
    private void simpanDetailDanUpdateStok(Connection conn, String idPenjualan) throws Exception {
 
        String sqlDetail = "INSERT INTO detail_penjualan (id_penjualan, id_buku, jumlah, harga_satuan, subtotal) "
                         + "VALUES (?, ?, ?, ?, ?)";
 
        String sqlStok = "UPDATE buku SET stok = stok - ? WHERE id_buku = ?";
 
        PreparedStatement pstDetail = conn.prepareStatement(sqlDetail);
        PreparedStatement pstStok   = conn.prepareStatement(sqlStok);
 
        for (int i = 0; i < model.getRowCount(); i++) {
            String idBuku   = model.getValueAt(i, 0).toString();
            double harga    = Double.parseDouble(model.getValueAt(i, 2).toString());
            int    jumlah   = Integer.parseInt(model.getValueAt(i, 3).toString());
            double subtotal = Double.parseDouble(model.getValueAt(i, 4).toString());
 
            // Insert detail
            pstDetail.setString(1, idPenjualan);
            pstDetail.setString(2, idBuku);
            pstDetail.setInt(3, jumlah);
            pstDetail.setDouble(4, harga);
            pstDetail.setDouble(5, subtotal);
            pstDetail.executeUpdate();
 
            // Update stok
            pstStok.setInt(1, jumlah);
            pstStok.setString(2, idBuku);
            pstStok.executeUpdate();
        }
    }

    private void updatePoin(Connection conn, String idMember, double grandTotal) throws Exception {
        int poinBaru = (int) (grandTotal / 10000);
 
        if (poinBaru > 0) {
            PreparedStatement pst = conn.prepareStatement(
                    "UPDATE member SET poin = poin + ? WHERE id_member = ?");
            pst.setInt(1, poinBaru);
            pst.setString(2, idMember);
            pst.executeUpdate();
        }
    }

        private void resetForm() {
        model.setRowCount(0);       // kosongkan tabel
        tot.setText("");
        dis.setText("");
        totsem.setText("");
        jum.setText("");
        idbuk.setText("");
        hrg.setText("");
        stk.setText("");
 
        generateIdPenjualan();      // generate ID baru
        setTanggalHariIni();
        loadMember();
        loadBuku();
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        id = new javax.swing.JTextField();
        tgl = new javax.swing.JTextField();
        cmbmem = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        idbuk = new javax.swing.JTextField();
        hrg = new javax.swing.JTextField();
        cmbjdl = new javax.swing.JComboBox<>();
        jum = new javax.swing.JTextField();
        stk = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        tmbhbuku = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl = new javax.swing.JTable();
        totsem = new javax.swing.JTextField();
        tot = new javax.swing.JTextField();
        dis = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        smpntran = new javax.swing.JButton();
        hpritm = new javax.swing.JButton();
        btl = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel2.setFont(new java.awt.Font("Liberation Sans", 1, 24)); // NOI18N
        jLabel2.setText("Transaksi Penjualan");

        jLabel3.setText("ID Penjualan");

        jLabel4.setText("Tanggal");

        jLabel5.setText("Member");

        jLabel6.setText("Judul Buku");

        idbuk.setEditable(false);

        hrg.setEditable(false);

        cmbjdl.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        stk.setEditable(false);
        stk.addActionListener(this::stkActionPerformed);

        jLabel7.setText("ID Buku");

        jLabel8.setText("Harga");

        jLabel9.setText("Stok");

        jLabel10.setText("Jumlah");

        tmbhbuku.setText("Tambah");
        tmbhbuku.addActionListener(this::tmbhbukuActionPerformed);

        tbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tbl);

        totsem.setEditable(false);
        totsem.addActionListener(this::totsemActionPerformed);

        tot.setEditable(false);

        dis.setEditable(false);

        jLabel11.setText("Total");

        jLabel12.setText("Diskon");

        jLabel13.setText("Total Semua");

        smpntran.setText("SImpan Transaksi");
        smpntran.addActionListener(this::smpntranActionPerformed);

        hpritm.setText("Hapus Item");
        hpritm.addActionListener(this::hpritmActionPerformed);

        btl.setText("Batal");
        btl.addActionListener(this::btlActionPerformed);

        jMenu1.setText("Kembali");

        jMenuItem1.setText("Kembali ke Menu");
        jMenuItem1.addActionListener(this::jMenuItem1ActionPerformed);
        jMenu1.add(jMenuItem1);

        jMenuBar1.add(jMenu1);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(107, 107, 107)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(tmbhbuku, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7)
                            .addComponent(jLabel8)
                            .addComponent(jLabel9)
                            .addComponent(jLabel10))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbjdl, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(idbuk)
                            .addComponent(tgl, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                            .addComponent(id)
                            .addComponent(cmbmem, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(hrg)
                            .addComponent(jum)
                            .addComponent(stk))
                        .addGap(93, 93, 93))))
            .addGroup(layout.createSequentialGroup()
                .addGap(264, 264, 264)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(104, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(197, 197, 197))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel11)
                                    .addComponent(jLabel12)
                                    .addComponent(jLabel13)
                                    .addComponent(smpntran, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addComponent(hpritm, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btl, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(tot, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(totsem, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                                    .addComponent(dis, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE))))
                        .addGap(90, 90, 90))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(id, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tgl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbmem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(63, 63, 63)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbjdl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(idbuk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(hrg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(stk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jum, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addGap(18, 18, 18)
                .addComponent(tmbhbuku, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(49, 49, 49)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(totsem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13))
                .addGap(45, 45, 45)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btl, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(hpritm, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(smpntran, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(81, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void stkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_stkActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_stkActionPerformed

    private void totsemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_totsemActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_totsemActionPerformed

    private void tmbhbukuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tmbhbukuActionPerformed
        if (idbuk.getText().isEmpty() || hrg.getText().isEmpty()
                || stk.getText().isEmpty() || jum.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi data buku terlebih dahulu!");
            return;
        }

        try {
            int harga    = Integer.parseInt(hrg.getText().replace(",", "").replace(".", ""));
            int jumlah   = Integer.parseInt(jum.getText().trim());
            int stokAda = Integer.parseInt(stk.getText().trim());

            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0!");
                return;
            }
            
            // Cek apakah buku ini sudah ada di keranjang/tabel sebelumnya
            int rowBukuSama = -1;
            int jumlahDiKeranjang = 0;
            for (int i = 0; i < model.getRowCount(); i++) {
                if (model.getValueAt(i, 0).toString().equals(idbuk.getText())) {
                    rowBukuSama = i;
                    jumlahDiKeranjang = Integer.parseInt(model.getValueAt(i, 3).toString());
                    break;
                }
            }

            // Validasi gabungan jumlah baru + yang sudah ada di keranjang vs stok database
            if ((jumlah + jumlahDiKeranjang) > (stokAda + jumlahDiKeranjang)) { 
                JOptionPane.showMessageDialog(this,
                        "Total jumlah di keranjang melebihi stok!\nStok asli: " + (stokAda + jumlahDiKeranjang));
                return;
            }

            String judul = cmbjdl.getSelectedItem().toString().split(" - ", 2)[1];

            if (rowBukuSama != -1) {
                // Jika buku sudah ada di tabel, update baris yang sudah ada
                int jumlahBaru = jumlahDiKeranjang + jumlah;
                int subtotalBaru = harga * jumlahBaru;
                model.setValueAt(jumlahBaru, rowBukuSama, 3);
                model.setValueAt(subtotalBaru, rowBukuSama, 4);
            } else {
                // Jika belum ada, tambah baris baru
                int subtotal = harga * jumlah;
                model.addRow(new Object[]{
                    idbuk.getText(),
                    judul,
                    harga,
                    jumlah,
                    subtotal
                });
            }

            // Efek Visual: Langsung kurangi sisa stok yang tampil di textfield 'stk'
            int sisaStokVisual = stokAda - jumlah;
            stk.setText(String.valueOf(sisaStokVisual));

            hitungTotal();
            jum.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!");
        }
    }//GEN-LAST:event_tmbhbukuActionPerformed

    private void hpritmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_hpritmActionPerformed
        int selectedRow = tbl.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus!");
            return;
        }
        
        // Ambil data dari baris yang dihapus untuk mengembalikan stok di textfield visual
        String idBukuDihapus = model.getValueAt(selectedRow, 0).toString();
        int jumlahDikembalikan = Integer.parseInt(model.getValueAt(selectedRow, 3).toString());
        
        model.removeRow(selectedRow);
        
        // Jika buku yang dihapus kebetulan sedang terpilih di combo box, kembalikan angka stoknya di layar
        if (idbuk.getText().equals(idBukuDihapus)) {
            int stokSekarang = Integer.parseInt(stk.getText());
            stk.setText(String.valueOf(stokSekarang + jumlahDikembalikan));
        }
        
        hitungTotal();

    }//GEN-LAST:event_hpritmActionPerformed

    private void smpntranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_smpntranActionPerformed
        if (id.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Penjualan tidak boleh kosong!"); return;
        }
        if (cmbmem.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih member terlebih dahulu!"); return;
        }
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tambahkan buku ke keranjang terlebih dahulu!"); return;
        }
        if (tot.getText().isEmpty() || totsem.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Total belum dihitung!"); return;
        }
 
        try {
            Connection conn = koneksi.getKoneksi();
            conn.setAutoCommit(false); // mulai transaksi
 
            String idPenjualan = id.getText();
            String idMember    = cmbmem.getSelectedItem().toString().split(" - ")[0];
            double total       = Double.parseDouble(tot.getText());
            double diskon      = dis.getText().isEmpty() ? 0 : Double.parseDouble(dis.getText());
            double grandTotal  = Double.parseDouble(totsem.getText());
 
            // A. Simpan header penjualan
            simpanHeader(conn, idPenjualan, idMember, total, diskon, grandTotal);
 
            // B. Simpan detail & C. Update stok
            simpanDetailDanUpdateStok(conn, idPenjualan);
 
            // D. Update poin member
            updatePoin(conn, idMember, grandTotal);
 
            conn.commit(); // commit transaksi
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan!");
            resetForm();
 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi: " + e.getMessage());
            e.printStackTrace();
        }

    }//GEN-LAST:event_smpntranActionPerformed

    private void btlActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btlActionPerformed
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin membatalkan transaksi?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            resetForm();
        }
    }//GEN-LAST:event_btlActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        ta.Menu halamanMenu = new ta.Menu();
        halamanMenu.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenuItem1ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new penjualan().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btl;
    private javax.swing.JComboBox<String> cmbjdl;
    private javax.swing.JComboBox<String> cmbmem;
    private javax.swing.JTextField dis;
    private javax.swing.JButton hpritm;
    private javax.swing.JTextField hrg;
    private javax.swing.JTextField id;
    private javax.swing.JTextField idbuk;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jum;
    private javax.swing.JButton smpntran;
    private javax.swing.JTextField stk;
    private javax.swing.JTable tbl;
    private javax.swing.JTextField tgl;
    private javax.swing.JButton tmbhbuku;
    private javax.swing.JTextField tot;
    private javax.swing.JTextField totsem;
    // End of variables declaration//GEN-END:variables
}
