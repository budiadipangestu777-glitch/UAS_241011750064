package dao;

import config.Koneksi;
import model.Kendaraan;
import java.sql.*;
import java.util.*;

public class KendaraanDAO {
    public List<Kendaraan> cari(String kata) throws SQLException {
        List<Kendaraan> hasil = new ArrayList<>();
        String sql = "SELECT kode_kendaraan,nama_kendaraan,nomor_polisi,jenis_kendaraan,"
                + "tanggal_masuk,transmisi,status,keterangan FROM tb_kendaraan WHERE "
                + "kode_kendaraan LIKE ? OR nama_kendaraan LIKE ? OR nomor_polisi LIKE ? "
                + "OR jenis_kendaraan LIKE ? OR status LIKE ? ORDER BY kode_kendaraan";
        try (Connection c = Koneksi.buka(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) p.setString(i, "%" + kata + "%");
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    hasil.add(new Kendaraan(r.getString(1), r.getString(2), r.getString(3),
                            r.getString(4), r.getDate(5), r.getString(6), r.getString(7), r.getString(8)));
                }
            }
        }
        return hasil;
    }

    public void simpan(Kendaraan k, boolean ubah) throws SQLException {
        String kolom = "nama_kendaraan=?, nomor_polisi=?, jenis_kendaraan=?, tanggal_masuk=?, "
                + "transmisi=?, status=?, keterangan=?";
        String sql = ubah ? "UPDATE tb_kendaraan SET " + kolom + " WHERE kode_kendaraan=?"
                : "INSERT INTO tb_kendaraan SET " + kolom + ", kode_kendaraan=?";
        try (Connection c = Koneksi.buka(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, k.nama());
            p.setString(2, k.nomor());
            p.setString(3, k.jenis());
            p.setDate(4, k.tanggal());
            p.setString(5, k.transmisi());
            p.setString(6, k.status());
            p.setString(7, k.keterangan());
            p.setString(8, k.kode());
            if (p.executeUpdate() == 0) throw new SQLException("Data tidak ditemukan.");
        } catch (SQLException e) {
            // Indeks unik database juga mencegah duplikasi saat dua pengguna menyimpan bersamaan.
            if (e.getErrorCode() == 1062) {
                throw new SQLException(e.getMessage().contains("PRIMARY")
                        ? "Kode kendaraan sudah digunakan." : "Nomor polisi sudah digunakan.", e);
            }
            throw e;
        }
    }

    public void hapus(String kode) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement p = c.prepareStatement("DELETE FROM tb_kendaraan WHERE kode_kendaraan=?")) {
            p.setString(1, kode);
            if (p.executeUpdate() == 0) throw new SQLException("Data tidak ditemukan.");
        }
    }
}
