# Klinik Sehat — Sistem Informasi Manajemen Klinik (Java + MySQL)

Aplikasi desktop sederhana berbasis **Java Swing** dan **MySQL (JDBC)** untuk manajemen operasional klinik dengan fitur **CRUD lengkap** (Create, Read, Update, Delete), pencarian data, dan dashboard ringkasan.

## Fitur Utama

- **Dashboard Ringkasan**: Menampilkan KPI Total Pasien, Total Dokter, Total Kunjungan, Total Pendapatan, serta tabel kunjungan medis terbaru.
- **CRUD Data Pasien**: Tambah, lihat, cari, ubah, dan hapus data pasien lengkap dengan generator No. Rekam Medis otomatis (`RM-001`, dst).
- **CRUD Data Dokter**: Kelola kode dokter (`DR-001`, dst), nama dokter, spesialisasi, nomor telepon, dan jadwal praktik.
- **CRUD Kunjungan & Rekam Medis**: Pencatatan pemeriksaan yang merelasikan Pasien dan Dokter, mencakup tanggal kunjungan, keluhan, diagnosa, tindakan/obat, dan biaya layanan.
- **Indikator Koneksi MySQL**: Status koneksi langsung di sidebar dengan tombol *Tes & Sambungkan* serta inisialisasi skema otomatis saat database belum tersedia.

## Penerapan Konsep PBO (OOP)

- **Encapsulation**: Seluruh atribut model bersifat `private` dengan getter/setter.
- **Abstraction & Inheritance**: Abstract class `Person` menjadi superclass bagi `Pasien` dan `Dokter`.
- **Polymorphism**: Override method `getRole()`, `getKodeIdentitas()`, dan `toString()` pada `Pasien` dan `Dokter`.
- **Interface & Generic**: Interface `CrudDAO<T>` diimplementasikan oleh `PasienDAO`, `DokterDAO`, dan `KunjunganDAO`.
- **Separation of Concerns**: Pemisahan jelas antara `config`, `model`, `dao`, dan `ui`.

## Struktur Proyek

```text
.
├── database/
│   └── db_klinik.sql              # Skema tabel & data awal (seed data)
├── lib/
│   └── mysql-connector-j-9.1.0.jar # Driver JDBC MySQL
├── src/com/klinik/
│   ├── Main.java                  # Entry point aplikasi
│   ├── config/
│   │   └── DatabaseConnection.java
│   ├── model/
│   │   ├── Person.java            # Abstract superclass
│   │   ├── Pasien.java
│   │   ├── Dokter.java
│   │   └── Kunjungan.java
│   ├── dao/
│   │   ├── CrudDAO.java           # Generic CRUD interface
│   │   ├── PasienDAO.java
│   │   ├── DokterDAO.java
│   │   └── KunjunganDAO.java
│   └── ui/
│       ├── Theme.java             # Tema warna & komponen Swing modern
│       ├── MainFrame.java         # Navigasi sidebar + CardLayout
│       ├── DashboardPanel.java
│       ├── PasienPanel.java
│       ├── DokterPanel.java
│       └── KunjunganPanel.java
├── db.properties                  # Konfigurasi host, port, user, password MySQL
├── build.sh                       # Script kompilasi (macOS / Linux)
└── run.sh                         # Script menjalankan aplikasi (macOS / Linux)
```

## Skema Database (`db_klinik`)

1. **`pasien`**: `id_pasien` (PK), `no_rm` (UNIQUE), `nama`, `jenis_kelamin`, `tanggal_lahir`, `no_telepon`, `alamat`.
2. **`dokter`**: `id_dokter` (PK), `kode_dokter` (UNIQUE), `nama`, `spesialis`, `no_telepon`, `jadwal_praktik`.
3. **`kunjungan`**: `id_kunjungan` (PK), `id_pasien` (FK → `pasien`), `id_dokter` (FK → `dokter`), `tanggal_kunjungan`, `keluhan`, `diagnosa`, `tindakan_obat`, `biaya`.

## Cara Menjalankan

### 1. Siapkan Database MySQL
- Jalankan service **MySQL** (misalnya melalui **XAMPP** atau MySQL Server).
- Import file `database/db_klinik.sql` melalui phpMyAdmin atau terminal:
  ```bash
  mysql -u root < database/db_klinik.sql
  ```
- Sesuaikan kredensial MySQL pada file `db.properties` bila diperlukan (default: `root` tanpa password, port `3306`).

### 2. Kompilasi & Jalankan (macOS / Linux)
```bash
chmod +x build.sh run.sh
./build.sh
./run.sh
```

### 3. Kompilasi & Jalankan (Windows / Manual)
```cmd
mkdir out
javac -encoding UTF-8 -cp "lib\*" -d out src\com\klinik\Main.java src\com\klinik\config\*.java src\com\klinik\model\*.java src\com\klinik\dao\*.java src\com\klinik\ui\*.java
java -cp "out;lib\*" com.klinik.Main
```
