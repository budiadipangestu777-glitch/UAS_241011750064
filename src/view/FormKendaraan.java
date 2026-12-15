package view;

import config.Koneksi;
import dao.KendaraanDAO;
import model.Kendaraan;
import java.sql.*;
import java.util.List;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;

public class FormKendaraan extends JFrame {
    private final KendaraanDAO dao = new KendaraanDAO();
    private List<Kendaraan> data = List.of();
    private final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
    private final Timer pencarian = new Timer(200, e -> muat());

    public FormKendaraan() {
        initComponents();
        java.awt.Rectangle layar = java.awt.GraphicsEnvironment
                .getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), layar.width), Math.min(getHeight(), layar.height));
        setLocationRelativeTo(null);
        tblKendaraan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] lebar = {135, 165, 110, 135, 125, 95, 105, 190};
        for (int i = 0; i < lebar.length; i++) {
            tblKendaraan.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tblKendaraan.getTableHeader().setReorderingAllowed(false);
        tblKendaraan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblKendaraan.getSelectedRow() >= 0) pilih();
        });
        // Gabungkan ketikan beruntun menjadi satu permintaan pencarian.
        pencarian.setRepeats(false);
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { pencarian.restart(); }
            public void removeUpdate(DocumentEvent e) { pencarian.restart(); }
            public void changedUpdate(DocumentEvent e) { pencarian.restart(); }
        });
        muat();
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

    private boolean setuju(String teks) {
        return JOptionPane.showConfirmDialog(this, teks, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void muat() {
        pencarian.stop();
        try {
            List<Kendaraan> hasil = dao.cari(txtCari.getText().trim());
            if (!txtKodeKendaraan.isEditable()) kosongkan();
            data = hasil;
            DefaultTableModel tabel = (DefaultTableModel) tblKendaraan.getModel();
            tabel.setRowCount(0);
            for (Kendaraan k : data) {
                tabel.addRow(new Object[]{k.kode(), k.nama(), k.nomor(), k.jenis(),
                    format.format(k.tanggal()), k.transmisi(), k.status(), k.keterangan()});
            }
            lblTotalData.setText("Total kendaraan  " + data.size());
        } catch (SQLException e) {
            pesan("Gagal memuat kendaraan. " + e.getMessage());
        }
    }

    private void pilih() {
        int baris = tblKendaraan.getSelectedRow();
        if (baris < 0) return;
        Kendaraan k = data.get(baris);
        txtKodeKendaraan.setText(k.kode());
        txtKodeKendaraan.setEditable(false);
        txtNamaKendaraan.setText(k.nama());
        txtNomorPolisi.setText(k.nomor());
        rbMobil.setSelected("Mobil".equals(k.jenis()));
        rbMotor.setSelected("Motor".equals(k.jenis()));
        dcTanggalMasuk.setDate(k.tanggal());
        cmbTransmisi.setSelectedItem(k.transmisi());
        cmbStatus.setSelectedItem(k.status());
        txtKeterangan.setText(k.keterangan());
    }

    private void kosongkan() {
        tblKendaraan.clearSelection();
        txtKodeKendaraan.setEditable(true);
        txtKodeKendaraan.setText("");
        txtNamaKendaraan.setText("");
        txtNomorPolisi.setText("");
        bgJenisKendaraan.clearSelection();
        dcTanggalMasuk.setDate(null);
        cmbTransmisi.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
    }

    private void reset() {
        kosongkan();
        txtCari.setText("");
        muat();
    }

    private boolean dipilih() {
        if (tblKendaraan.getSelectedRow() >= 0) return true;
        pesan("Pilih kendaraan di tabel terlebih dahulu.");
        return false;
    }

    private void simpan(boolean ubah) {
        if (ubah && !dipilih()) return;
        if (!ubah && !txtKodeKendaraan.isEditable()) {
            pesan("Klik Reset sebelum menambah kendaraan baru.");
            return;
        }
        String kode = txtKodeKendaraan.getText().trim();
        String nama = txtNamaKendaraan.getText().trim();
        String nomor = txtNomorPolisi.getText().trim().toUpperCase(java.util.Locale.ROOT);
        java.util.Date tanggal = dcTanggalMasuk.getDate();
        if (kode.isEmpty() || nama.isEmpty() || nomor.isEmpty() || tanggal == null
                || bgJenisKendaraan.getSelection() == null || cmbTransmisi.getSelectedIndex() <= 0
                || cmbStatus.getSelectedIndex() <= 0) {
            pesan("Lengkapi semua kolom kecuali keterangan. Gunakan tanggal dd/MM/yyyy.");
            return;
        }
        if (!kode.matches("[A-Za-z0-9_-]{1,15}") || nama.length() > 100) {
            pesan("Kode maksimal 15 karakter (huruf, angka, - atau _). Nama maksimal 100 karakter.");
            return;
        }
        if (!nomor.matches("[A-Z]{1,2} *[0-9]{1,4} *[A-Z]{0,3}")) {
            pesan("Nomor polisi tidak valid. Contoh B 1234 ABC.");
            return;
        }
        nomor = nomor.replace(" ", "").replaceAll("([A-Z]+)([0-9]+)([A-Z]*)", "$1 $2 $3").trim();
        Kendaraan k = new Kendaraan(kode, nama, nomor, rbMobil.isSelected() ? "Mobil" : "Motor",
                new Date(tanggal.getTime()), cmbTransmisi.getSelectedItem().toString(),
                cmbStatus.getSelectedItem().toString(), txtKeterangan.getText().trim());
        if (!setuju((ubah ? "Ubah" : "Simpan") + " kendaraan " + kode + "?")) return;
        try {
            dao.simpan(k, ubah);
            pesan(ubah ? "Data berhasil diubah." : "Data berhasil disimpan.");
            reset();
        } catch (SQLException e) {
            pesan("Gagal menyimpan. " + e.getMessage());
        }
    }

    private void hapus() {
        if (!dipilih()) return;
        String kode = data.get(tblKendaraan.getSelectedRow()).kode();
        if (!setuju("Hapus kendaraan " + kode + "?")) return;
        try {
            dao.hapus(kode);
            pesan("Data berhasil dihapus.");
            reset();
        } catch (SQLException e) {
            pesan("Gagal menghapus. " + e.getMessage());
        }
    }

    private void cetak() {
        // Template terkompilasi disertakan dalam JAR aplikasi.
        try (Connection c = Koneksi.buka();
             java.io.InputStream laporan = getClass().getResourceAsStream("/report/LaporanKendaraan.jasper")) {
            JasperPrint hasil = JasperFillManager.fillReport(laporan, new java.util.HashMap<>(), c);
            JasperViewer.viewReport(hasil, false);
        } catch (Exception e) {
            pesan("Gagal mencetak laporan. " + e.getMessage());
        }
    }

    private void logout() {
        if (setuju("Keluar dari akun ini?")) {
            pencarian.stop();
            new FormLogin().setVisible(true);
            dispose();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        bgJenisKendaraan = new javax.swing.ButtonGroup();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Rental Armada");
        pnlHeader = new javax.swing.JPanel();
        pnlHeader.setBackground(new java.awt.Color(0x17365D));
        lblJudul = new javax.swing.JLabel();
        lblJudul.setForeground(new java.awt.Color(0xFFFFFF));
        lblJudul.setFont(new java.awt.Font("SansSerif", 1, 23));
        lblJudul.setText("Rental Armada");
        lblSubjudul = new javax.swing.JLabel();
        lblSubjudul.setForeground(new java.awt.Color(0xFFFFFF));
        lblSubjudul.setFont(new java.awt.Font("SansSerif", 0, 13));
        lblSubjudul.setText("Pendataan Armada Kendaraan Rental");
        btnLogout = new javax.swing.JButton();
        btnLogout.setBackground(new java.awt.Color(0x244B83));
        btnLogout.setForeground(new java.awt.Color(0xFFFFFF));
        btnLogout.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnLogout.setText("Logout");
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(14)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addComponent(lblJudul, 200, 200, 200)
                .addGap(10)
                .addComponent(lblSubjudul, 0, 400, 32767)
                .addGap(10)
                .addComponent(btnLogout, 100, 100, 100)))
                .addGap(14))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(14)
                .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblJudul, 35, 35, 35)
                .addComponent(lblSubjudul, 35, 35, 35)
                .addComponent(btnLogout, 35, 35, 35)))
                .addGap(14))
        );
        lblInput = new javax.swing.JLabel();
        lblInput.setForeground(new java.awt.Color(0x17365D));
        lblInput.setFont(new java.awt.Font("SansSerif", 1, 18));
        lblInput.setText("Data kendaraan");
        lblKodeKendaraan = new javax.swing.JLabel();
        lblKodeKendaraan.setForeground(new java.awt.Color(0x1E293B));
        lblKodeKendaraan.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblKodeKendaraan.setText("Kode Kendaraan");
        txtKodeKendaraan = new javax.swing.JTextField();
        txtKodeKendaraan.setFont(new java.awt.Font("SansSerif", 0, 13));
        lblNamaKendaraan = new javax.swing.JLabel();
        lblNamaKendaraan.setForeground(new java.awt.Color(0x1E293B));
        lblNamaKendaraan.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblNamaKendaraan.setText("Nama Kendaraan");
        txtNamaKendaraan = new javax.swing.JTextField();
        txtNamaKendaraan.setFont(new java.awt.Font("SansSerif", 0, 13));
        lblNomorPolisi = new javax.swing.JLabel();
        lblNomorPolisi.setForeground(new java.awt.Color(0x1E293B));
        lblNomorPolisi.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblNomorPolisi.setText("Nomor Polisi");
        txtNomorPolisi = new javax.swing.JTextField();
        txtNomorPolisi.setFont(new java.awt.Font("SansSerif", 0, 13));
        lblJenis = new javax.swing.JLabel();
        lblJenis.setForeground(new java.awt.Color(0x1E293B));
        lblJenis.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblJenis.setText("Jenis Kendaraan");
        rbMobil = new javax.swing.JRadioButton();
        rbMobil.setBackground(new java.awt.Color(0xFFFFFF));
        rbMobil.setFont(new java.awt.Font("SansSerif", 0, 13));
        rbMobil.setText("Mobil");
        bgJenisKendaraan.add(rbMobil);
        rbMotor = new javax.swing.JRadioButton();
        rbMotor.setBackground(new java.awt.Color(0xFFFFFF));
        rbMotor.setFont(new java.awt.Font("SansSerif", 0, 13));
        rbMotor.setText("Motor");
        bgJenisKendaraan.add(rbMotor);
        lblTanggal = new javax.swing.JLabel();
        lblTanggal.setForeground(new java.awt.Color(0x1E293B));
        lblTanggal.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblTanggal.setText("Tanggal Masuk");
        dcTanggalMasuk = new com.toedter.calendar.JDateChooser();
        dcTanggalMasuk.setFont(new java.awt.Font("SansSerif", 0, 13));
        dcTanggalMasuk.setDateFormatString("dd/MM/yyyy");
        lblTransmisi = new javax.swing.JLabel();
        lblTransmisi.setForeground(new java.awt.Color(0x1E293B));
        lblTransmisi.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblTransmisi.setText("Transmisi");
        cmbTransmisi = new javax.swing.JComboBox();
        cmbTransmisi.setFont(new java.awt.Font("SansSerif", 0, 13));
        cmbTransmisi.setModel(new javax.swing.DefaultComboBoxModel(new String[] {"Pilih Transmisi", "Manual", "Matic"}));
        lblStatus = new javax.swing.JLabel();
        lblStatus.setForeground(new java.awt.Color(0x1E293B));
        lblStatus.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblStatus.setText("Status Kendaraan");
        cmbStatus = new javax.swing.JComboBox();
        cmbStatus.setFont(new java.awt.Font("SansSerif", 0, 13));
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] {"Pilih Status", "Tersedia", "Disewa", "Perawatan"}));
        lblKeterangan = new javax.swing.JLabel();
        lblKeterangan.setForeground(new java.awt.Color(0x1E293B));
        lblKeterangan.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblKeterangan.setText("Keterangan");
        txtKeterangan = new javax.swing.JTextArea();
        txtKeterangan.setFont(new java.awt.Font("SansSerif", 0, 13));
        txtKeterangan.setLineWrap(true);
        txtKeterangan.setWrapStyleWord(true);
        spKeterangan = new javax.swing.JScrollPane();
        spKeterangan.setViewportView(txtKeterangan);
        pnlInput = new javax.swing.JPanel();
        pnlInput.setBackground(new java.awt.Color(0xFFFFFF));
        javax.swing.GroupLayout pnlInputLayout = new javax.swing.GroupLayout(pnlInput);
        pnlInput.setLayout(pnlInputLayout);
        pnlInputLayout.setHorizontalGroup(
            pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addGap(16)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblInput, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblKodeKendaraan, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(txtKodeKendaraan, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblNamaKendaraan, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(txtNamaKendaraan, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblNomorPolisi, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(txtNomorPolisi, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblJenis, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(rbMobil, 0, 100, 32767)
                .addGap(10)
                .addComponent(rbMotor, 0, 100, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblTanggal, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(dcTanggalMasuk, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblTransmisi, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(cmbTransmisi, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblStatus, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(cmbStatus, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(lblKeterangan, 0, 200, 32767))
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addComponent(spKeterangan, 0, 200, 32767)))
                .addGap(16))
        );
        pnlInputLayout.setVerticalGroup(
            pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addGap(16)
                .addGroup(pnlInputLayout.createSequentialGroup()
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblInput, 26, 26, 26))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblKodeKendaraan, 18, 18, 18))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(txtKodeKendaraan, 30, 30, 30))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblNamaKendaraan, 18, 18, 18))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(txtNamaKendaraan, 30, 30, 30))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblNomorPolisi, 18, 18, 18))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(txtNomorPolisi, 30, 30, 30))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblJenis, 18, 18, 18))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(rbMobil, 26, 26, 26)
                .addComponent(rbMotor, 26, 26, 26))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblTanggal, 18, 18, 18))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(dcTanggalMasuk, 30, 30, 30))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblTransmisi, 18, 18, 18))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(cmbTransmisi, 30, 30, 30))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblStatus, 18, 18, 18))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(cmbStatus, 30, 30, 30))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblKeterangan, 18, 18, 18))
                .addGap(5)
                .addGroup(pnlInputLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(spKeterangan, 0, 65, 32767)))
                .addGap(16))
        );
        pnlDaftar = new javax.swing.JPanel();
        pnlDaftar.setBackground(new java.awt.Color(0xFFFFFF));
        btnSimpan = new javax.swing.JButton();
        btnSimpan.setBackground(new java.awt.Color(0x15803D));
        btnSimpan.setForeground(new java.awt.Color(0xFFFFFF));
        btnSimpan.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnSimpan.setText("Simpan");
        btnSimpan.setFocusPainted(false);
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });
        btnUbah = new javax.swing.JButton();
        btnUbah.setBackground(new java.awt.Color(0x2563EB));
        btnUbah.setForeground(new java.awt.Color(0xFFFFFF));
        btnUbah.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnUbah.setText("Ubah");
        btnUbah.setFocusPainted(false);
        btnUbah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahActionPerformed(evt);
            }
        });
        btnHapus = new javax.swing.JButton();
        btnHapus.setBackground(new java.awt.Color(0xDC2626));
        btnHapus.setForeground(new java.awt.Color(0xFFFFFF));
        btnHapus.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnHapus.setText("Hapus");
        btnHapus.setFocusPainted(false);
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });
        btnReset = new javax.swing.JButton();
        btnReset.setBackground(new java.awt.Color(0x64748B));
        btnReset.setForeground(new java.awt.Color(0xFFFFFF));
        btnReset.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnReset.setText("Reset");
        btnReset.setFocusPainted(false);
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });
        btnCetak = new javax.swing.JButton();
        btnCetak.setBackground(new java.awt.Color(0x17365D));
        btnCetak.setForeground(new java.awt.Color(0xFFFFFF));
        btnCetak.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnCetak.setText("Cetak");
        btnCetak.setFocusPainted(false);
        btnCetak.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakActionPerformed(evt);
            }
        });
        lblCari = new javax.swing.JLabel();
        lblCari.setForeground(new java.awt.Color(0x1E293B));
        lblCari.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblCari.setText("Pencarian");
        txtCari = new javax.swing.JTextField();
        txtCari.setFont(new java.awt.Font("SansSerif", 0, 13));
        btnCari = new javax.swing.JButton();
        btnCari.setBackground(new java.awt.Color(0x244B83));
        btnCari.setForeground(new java.awt.Color(0xFFFFFF));
        btnCari.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnCari.setText("Cari");
        btnCari.setFocusPainted(false);
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });
        tblKendaraan = new javax.swing.JTable();
        tblKendaraan.setFont(new java.awt.Font("SansSerif", 0, 13));
        tblKendaraan.setModel(new javax.swing.table.DefaultTableModel(new String[] {"Kode Kendaraan", "Nama Kendaraan", "Nomor Polisi", "Jenis Kendaraan", "Tanggal Masuk", "Transmisi", "Status", "Keterangan"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        });
        tblKendaraan.setRowHeight(30);
        tblKendaraan.setAutoResizeMode(0);
        tblKendaraan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblKendaraanMouseClicked(evt);
            }
        });
        spTabel = new javax.swing.JScrollPane();
        spTabel.setViewportView(tblKendaraan);
        lblTotalData = new javax.swing.JLabel();
        lblTotalData.setForeground(new java.awt.Color(0x244B83));
        lblTotalData.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblTotalData.setText("Total kendaraan  0");
        javax.swing.GroupLayout pnlDaftarLayout = new javax.swing.GroupLayout(pnlDaftar);
        pnlDaftar.setLayout(pnlDaftarLayout);
        pnlDaftarLayout.setHorizontalGroup(
            pnlDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlDaftarLayout.createSequentialGroup()
                .addGap(18)
                .addGroup(pnlDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlDaftarLayout.createSequentialGroup()
                .addComponent(btnSimpan, 0, 130, 32767)
                .addGap(10)
                .addComponent(btnUbah, 0, 130, 32767)
                .addGap(10)
                .addComponent(btnHapus, 0, 130, 32767)
                .addGap(10)
                .addComponent(btnReset, 0, 130, 32767)
                .addGap(10)
                .addComponent(btnCetak, 0, 130, 32767))
                .addGroup(pnlDaftarLayout.createSequentialGroup()
                .addComponent(lblCari, 85, 85, 85)
                .addGap(10)
                .addComponent(txtCari, 0, 470, 32767)
                .addGap(10)
                .addComponent(btnCari, 92, 92, 92))
                .addGroup(pnlDaftarLayout.createSequentialGroup()
                .addComponent(spTabel, 0, 200, 32767))
                .addGroup(pnlDaftarLayout.createSequentialGroup()
                .addComponent(lblTotalData, 0, 200, 32767)))
                .addGap(18))
        );
        pnlDaftarLayout.setVerticalGroup(
            pnlDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlDaftarLayout.createSequentialGroup()
                .addGap(18)
                .addGroup(pnlDaftarLayout.createSequentialGroup()
                .addGroup(pnlDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(btnSimpan, 38, 38, 38)
                .addComponent(btnUbah, 38, 38, 38)
                .addComponent(btnHapus, 38, 38, 38)
                .addComponent(btnReset, 38, 38, 38)
                .addComponent(btnCetak, 38, 38, 38))
                .addGap(14)
                .addGroup(pnlDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblCari, 34, 34, 34)
                .addComponent(txtCari, 34, 34, 34)
                .addComponent(btnCari, 34, 34, 34))
                .addGap(14)
                .addGroup(pnlDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(spTabel, 0, 395, 32767))
                .addGap(14)
                .addGroup(pnlDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblTotalData, 22, 22, 22)))
                .addGap(18))
        );
        pnlUtama = new javax.swing.JPanel();
        pnlUtama.setBackground(new java.awt.Color(0xF1F5F9));
        lblIdentitas = new javax.swing.JLabel();
        lblIdentitas.setForeground(new java.awt.Color(0x17365D));
        lblIdentitas.setFont(new java.awt.Font("SansSerif", 0, 13));
        lblIdentitas.setText("Budi Adi Pangestu   •   241011750064   |   Sistem Informasi S-1   •   Universitas Pamulang   |   UAS Java II");
        javax.swing.GroupLayout pnlUtamaLayout = new javax.swing.GroupLayout(pnlUtama);
        pnlUtama.setLayout(pnlUtamaLayout);
        pnlUtamaLayout.setHorizontalGroup(
            pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGap(12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(pnlHeader, 0, 200, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(pnlInput, 312, 312, 312)
                .addGap(10)
                .addComponent(pnlDaftar, 0, 850, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(lblIdentitas, 0, 200, 32767)))
                .addGap(12))
        );
        pnlUtamaLayout.setVerticalGroup(
            pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGap(12)
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(pnlHeader, 63, 63, 63))
                .addGap(10)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(pnlInput, 0, 576, 32767)
                .addComponent(pnlDaftar, 0, 576, 32767))
                .addGap(10)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblIdentitas, 22, 22, 22)))
                .addGap(12))
        );
        javax.swing.GroupLayout Layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(Layout);
        Layout.setHorizontalGroup(
            Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(Layout.createSequentialGroup()
                .addGroup(Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(Layout.createSequentialGroup()
                .addComponent(pnlUtama, 0, 1200, 32767))))
        );
        Layout.setVerticalGroup(
            Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(Layout.createSequentialGroup()
                .addGroup(Layout.createSequentialGroup()
                .addGroup(Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(pnlUtama, 0, 710, 32767))))
        );
        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        logout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        simpan(false);
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        simpan(true);
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        hapus();
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        reset();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnCetakActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakActionPerformed
        cetak();
    }//GEN-LAST:event_btnCetakActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        muat();
    }//GEN-LAST:event_btnCariActionPerformed

    private void tblKendaraanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblKendaraanMouseClicked
        pilih();
    }//GEN-LAST:event_tblKendaraanMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgJenisKendaraan;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblSubjudul;
    private javax.swing.JButton btnLogout;
    private javax.swing.JLabel lblInput;
    private javax.swing.JLabel lblKodeKendaraan;
    private javax.swing.JTextField txtKodeKendaraan;
    private javax.swing.JLabel lblNamaKendaraan;
    private javax.swing.JTextField txtNamaKendaraan;
    private javax.swing.JLabel lblNomorPolisi;
    private javax.swing.JTextField txtNomorPolisi;
    private javax.swing.JLabel lblJenis;
    private javax.swing.JRadioButton rbMobil;
    private javax.swing.JRadioButton rbMotor;
    private javax.swing.JLabel lblTanggal;
    private com.toedter.calendar.JDateChooser dcTanggalMasuk;
    private javax.swing.JLabel lblTransmisi;
    private javax.swing.JComboBox cmbTransmisi;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JComboBox cmbStatus;
    private javax.swing.JLabel lblKeterangan;
    private javax.swing.JTextArea txtKeterangan;
    private javax.swing.JScrollPane spKeterangan;
    private javax.swing.JPanel pnlInput;
    private javax.swing.JPanel pnlDaftar;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnCetak;
    private javax.swing.JLabel lblCari;
    private javax.swing.JTextField txtCari;
    private javax.swing.JButton btnCari;
    private javax.swing.JTable tblKendaraan;
    private javax.swing.JScrollPane spTabel;
    private javax.swing.JLabel lblTotalData;
    private javax.swing.JPanel pnlUtama;
    private javax.swing.JLabel lblIdentitas;
    // End of variables declaration//GEN-END:variables
}
