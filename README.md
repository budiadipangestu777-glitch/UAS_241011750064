# Rental Armada

Proyek UAS Pemrograman Berorientasi Objek Java II untuk pendataan kendaraan rental. Aplikasi mencatat identitas, tanggal masuk, transmisi, status, dan keterangan kendaraan. Ruang lingkupnya terbatas pada inventaris armada.

**Budi Adi Pangestu** · 241011750064 · Sistem Informasi S-1 · Universitas Pamulang

## Menjalankan proyek

1. Gunakan Apache NetBeans 28 dengan dukungan Java SE dan Ant. IDE dapat dijalankan dengan JDK 21. Untuk proyek gunakan JDK 17 atau lebih tinggi dengan tingkat bahasa 17.
2. Aktifkan MySQL atau MariaDB melalui XAMPP. Pada komputer pengembangan, database sudah dibuat. Untuk instalasi baru, buka phpMyAdmin, pilih **Import**, pilih file [SQL](database/UAS_241011750064.sql), lalu jalankan. Alternatif terminal dari direktori proyek tersedia di bawah. Skrip ditujukan untuk database kosong. Cadangkan dahulu jika sudah ada tabel bernama sama.
3. Pilih **File > Open Project**, pilih folder UAS_241011750064 yang berisi build.xml, lalu klik **Open Project**.
4. Pilih **Clean and Build**, lalu **Run Project** (F6). Kelas utama adalah main.Main. Setelah build, aplikasi juga dapat dijalankan dengan perintah di bawah. Pertahankan folder dist/lib di samping JAR.
5. Masuk dengan username **admin** dan password **admin123**. Enter menjalankan login. Akun dan hash SHA-256 ini khusus untuk demonstrasi lokal.

```sh
mysql -h localhost -P 3306 -u root -p < database/UAS_241011750064.sql
java -jar dist/UAS_241011750064.jar
```

### Koneksi

Pengaturan awal di [Koneksi.java](src/config/Koneksi.java) menggunakan localhost, port 3306, database UAS_241011750064, pengguna root dan password kosong. Jika konfigurasi berbeda, ubah nilai lokal melalui **Project Properties > Run > VM Options**. Contoh berikut menunjukkan nama semua opsi. Hindari membagikan konfigurasi yang berisi kata sandi asli.

```
-Ddb.host=localhost -Ddb.port=3306 -Ddb.name=UAS_241011750064 -Ddb.user=root -Ddb.password=
```

## Mengedit tampilan

Di **Source Packages > view**, buka FormLogin atau FormKendaraan lalu pilih **Design**. Gunakan Navigator untuk memilih komponen, Properties untuk mengatur tampilan, dan Events untuk membuka handler. Geser komponen melalui kanvas Free Design. Gunakan tab Source untuk logika di luar blok yang dilindungi. Selalu simpan pasangan .form dan .java bersama.

JCalendar sudah masuk classpath. Untuk menambahkannya ke Palette, buka **Tools > Palette > Swing/AWT Components > Add from JAR**, pilih lib/jcalendar-1.4.jar, centang com.toedter.calendar.JDateChooser, lalu pilih kategori dan klik Finish. Jika menu berbeda, klik kanan Palette dan pilih Palette Manager.

## Mengelola kendaraan

- Isi semua kolom kecuali keterangan. Gunakan kode unik hingga 15 karakter, nomor polisi seperti B 1234 ABC dan tanggal dd/MM/yyyy. Klik **Simpan** dan konfirmasi.
- Pilih baris untuk menampilkan data. Kode dikunci selama pengeditan. Klik **Ubah** atau **Hapus**, lalu konfirmasi. **Reset** mengosongkan input dan pencarian serta menampilkan seluruh data.
- Ketik bagian kode, nama, nomor polisi, jenis, atau status. Hasil dan jumlah diperbarui setelah jeda 200 ms. **Cari** menjalankan pencarian segera. Geser tabel secara horizontal untuk melihat kolom paling kanan.
- **Cetak** membuka seluruh armada dalam JasperViewer, termasuk ketika tabel sedang difilter. Gunakan ikon printer untuk mencetak atau ikon simpan untuk memilih PDF. **Logout** kembali ke login.

## Pustaka dan laporan

Semua JAR berada di lib dan dirujuk dengan jalur relatif melalui nbproject/project.properties.

| Pustaka | Versi |
| --- | --- |
| MySQL Connector/J | 8.0.31 |
| JCalendar | 1.4 |
| JasperReports | 6.20.0 |
| OpenPDF | 1.3.30 |
| ECJ | 3.21.0 |
| Commons BeanUtils | 1.9.4 |
| Commons Collections | 3.2.2 |
| Commons Collections4 | 4.4 |
| Commons Digester | 2.1 |
| Commons Logging | 1.2 |

Template di src/report sudah dikompilasi. Setelah mengubah JRXML, jalankan perintah berikut dari folder proyek untuk membuat ulang file .jasper dengan JasperCompileManager dan versi pustaka yang sama. Setelah itu lakukan Clean and Build.

```sh
java -cp "lib/*" tools/CompileReport.java
```

## Pemecahan masalah

- Jika koneksi gagal, periksa layanan MySQL, port, kredensial dan nama database. Jika muncul Unknown column, periksa struktur tb_kendaraan terhadap skrip SQL.
- Jika login gagal, pastikan tb_login berisi akun uji dengan hash dari skrip SQL.
- Jika Design hilang, aktifkan plugin Java SE dan GUI Builder, buka proyek melalui Open Project dan pastikan kedua file form berada di paket yang sama.
- Jika komponen atau kelas tidak ditemukan, periksa bagian Libraries dan kelengkapan lib, lakukan Clean and Build lalu buka kembali form.
- Jika laporan gagal dibuka, pastikan file .jasper ada di src/report dan build/classes/report. Kompilasi ulang menggunakan perintah di atas.
