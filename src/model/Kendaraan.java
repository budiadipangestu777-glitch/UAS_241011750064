package model;

import java.sql.Date;

public record Kendaraan(String kode, String nama, String nomor, String jenis,
                        Date tanggal, String transmisi, String status, String keterangan) {}
