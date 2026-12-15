package view;

import dao.LoginDAO;
import javax.swing.*;
import java.sql.SQLException;

public class FormLogin extends JFrame {
    public FormLogin() {
        initComponents();
        getRootPane().setDefaultButton(btnLogin);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                keluar();
            }
        });
    }

    private void keluar() {
        if (JOptionPane.showConfirmDialog(this, "Tutup aplikasi?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) dispose();
    }

    private void login() {
        String user = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (user.isEmpty() || password.isBlank()) {
            JOptionPane.showMessageDialog(this, user.isEmpty()
                    ? "Username wajib diisi." : "Password wajib diisi.");
            return;
        }
        try {
            if (new LoginDAO().login(user, password)) {
                JOptionPane.showMessageDialog(this, "Login berhasil.");
                new FormKendaraan().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Login gagal. Username atau password salah.");
                txtPassword.setText("");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Rental Armada");
        pnlUtama = new javax.swing.JPanel();
        pnlUtama.setBackground(new java.awt.Color(0xFFFFFF));
        lblJudul = new javax.swing.JLabel();
        lblJudul.setForeground(new java.awt.Color(0x17365D));
        lblJudul.setFont(new java.awt.Font("SansSerif", 1, 27));
        lblJudul.setText("Rental Armada");
        lblSubjudul = new javax.swing.JLabel();
        lblSubjudul.setForeground(new java.awt.Color(0x244B83));
        lblSubjudul.setFont(new java.awt.Font("SansSerif", 0, 13));
        lblSubjudul.setText("Sistem Pendataan Armada Kendaraan Rental");
        lblUsername = new javax.swing.JLabel();
        lblUsername.setForeground(new java.awt.Color(0x1E293B));
        lblUsername.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblUsername.setText("Username");
        txtUsername = new javax.swing.JTextField();
        txtUsername.setFont(new java.awt.Font("SansSerif", 0, 13));
        lblPassword = new javax.swing.JLabel();
        lblPassword.setForeground(new java.awt.Color(0x1E293B));
        lblPassword.setFont(new java.awt.Font("SansSerif", 1, 13));
        lblPassword.setText("Password");
        txtPassword = new javax.swing.JPasswordField();
        txtPassword.setFont(new java.awt.Font("SansSerif", 0, 13));
        btnLogin = new javax.swing.JButton();
        btnLogin.setBackground(new java.awt.Color(0x17365D));
        btnLogin.setForeground(new java.awt.Color(0xFFFFFF));
        btnLogin.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnLogin.setText("Login");
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        btnCancel = new javax.swing.JButton();
        btnCancel.setBackground(new java.awt.Color(0x64748B));
        btnCancel.setForeground(new java.awt.Color(0xFFFFFF));
        btnCancel.setFont(new java.awt.Font("SansSerif", 1, 13));
        btnCancel.setText("Cancel");
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });
        lblIdentitas = new javax.swing.JLabel();
        lblIdentitas.setForeground(new java.awt.Color(0x64748B));
        lblIdentitas.setFont(new java.awt.Font("SansSerif", 0, 13));
        lblIdentitas.setText("UAS Java II   •   NIM 241011750064");
        javax.swing.GroupLayout pnlUtamaLayout = new javax.swing.GroupLayout(pnlUtama);
        pnlUtama.setLayout(pnlUtamaLayout);
        pnlUtamaLayout.setHorizontalGroup(
            pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGap(35)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(lblJudul, 0, 200, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(lblSubjudul, 0, 200, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(lblUsername, 0, 200, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(txtUsername, 0, 200, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(lblPassword, 0, 200, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(txtPassword, 0, 200, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(btnLogin, 0, 230, 32767)
                .addGap(10)
                .addComponent(btnCancel, 0, 140, 32767))
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addComponent(lblIdentitas, 0, 200, 32767)))
                .addGap(35))
        );
        pnlUtamaLayout.setVerticalGroup(
            pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGap(35)
                .addGroup(pnlUtamaLayout.createSequentialGroup()
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblJudul, 36, 36, 36))
                .addGap(12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblSubjudul, 22, 22, 22))
                .addGap(12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblUsername, 20, 20, 20))
                .addGap(12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(txtUsername, 37, 37, 37))
                .addGap(12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblPassword, 20, 20, 20))
                .addGap(12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(txtPassword, 37, 37, 37))
                .addGap(12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(btnLogin, 39, 39, 39)
                .addComponent(btnCancel, 39, 39, 39))
                .addGap(12)
                .addGroup(pnlUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblIdentitas, 24, 24, 24)))
                .addGap(35))
        );
        javax.swing.GroupLayout Layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(Layout);
        Layout.setHorizontalGroup(
            Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(Layout.createSequentialGroup()
                .addGroup(Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(Layout.createSequentialGroup()
                .addComponent(pnlUtama, 0, 480, 32767))))
        );
        Layout.setVerticalGroup(
            Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(Layout.createSequentialGroup()
                .addGroup(Layout.createSequentialGroup()
                .addGroup(Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(pnlUtama, 0, 390, 32767))))
        );
        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        login();
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        keluar();
    }//GEN-LAST:event_btnCancelActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlUtama;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblSubjudul;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JTextField txtUsername;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnCancel;
    private javax.swing.JLabel lblIdentitas;
    // End of variables declaration//GEN-END:variables
}
