# SISTEM RESERVASI KUYCAMP - Rental Alat Outdoor

Sistem manajemen rental alat camping dan hiking dengan implementasi Design Patterns (Strategy, Observer, Singleton).

## 🎯 Fitur Utama

### 👥 Untuk Pelanggan (User)

1. **Lihat Ketersediaan Alat** - Cek alat yang tersedia dan stoknya
2. **Sewa Alat** - Pesan alat dengan spesifikasi:
   - Pilih jenis alat
   - Tentukan jumlah unit
   - Pilih durasi sewa (hari)
   - Pilih metode pembayaran (Cash/Transfer Bank/E-Wallet)
3. **Cek Reservasi** - Lihat semua reservasi yang telah dibuat
4. **Info Destinasi Hiking** - Informasi destinasi populer dan rekomendasi
5. **Keluar** - Logout dari sistem

### 🔐 Untuk Admin

1. **Manajemen Inventory**
   - Lihat semua alat
   - Tambah alat baru
   - Hapus alat
   - Update stok alat
2. **Manajemen Pemesanan**
   - Lihat semua pemesanan
   - Konfirmasi pembayaran
   - Proses pengembalian dengan:
     - Cek kondisi barang (aman/rusak)
     - Hitung denda keterlambatan
     - Hitung denda kerusakan
     - Auto-update stok setelah pengembalian

## 🏗️ Design Patterns yang Digunakan

### 1. **Singleton Pattern**

- `KonfigurasiSistem` - Konfigurasi global sistem (pengali denda, harga acuan)
- `SistemReservasi` - Hub pusat untuk inventory dan pemesanan

### 2. **Strategy Pattern**

- **Metode Pembayaran:**
  - `PembayaranCash` - Bayar di kasir
  - `PembayaranBank` - Transfer bank
  - `PembayaranEWallet` - E-Wallet (OVO/GoPay/Dana)
- **Perhitungan Denda:**
  - `KeterlambatanStrategy` - Denda berdasarkan hari terlambat
  - `KerusakanStrategy` - Denda berdasarkan persentase kerusakan

### 3. **Observer Pattern**

- `LogAdmin` - Mencatat semua perubahan sistem untuk admin
- `NotifikasiPelanggan` - Mengirim notifikasi ke pelanggan saat status berubah
- Subject: `Pemesanan` memicu notifikasi saat ada perubahan status

## 📂 Struktur File

```
UAS/
├── Main.java                   # Entry point aplikasi
├── SistemReservasi.java       # Singleton hub sistem
├── KonfigurasiSistem.java     # Singleton konfigurasi
├── Inventory.java             # Manajemen inventory
├── Alat.java                  # Model alat
├── Pemesanan.java             # Model pemesanan (Subject)
├── Pelanggan.java             # Model pelanggan
├── Admin.java                 # Model admin
├── MetodePembayaran.java      # Strategy pembayaran
├── DendaStrategy.java         # Strategy denda
├── KeterlambatanStrategy.java # Implementasi denda keterlambatan
├── KerusakanStrategy.java     # Implementasi denda kerusakan
├── Observer.java              # Interface observer
├── LogAdmin.java              # Observer untuk admin
├── NotifikasiPelanggan.java   # Observer untuk pelanggan
├── Subject.java               # Interface subject
├── inventory.csv              # Data inventory
└── pemesanan.csv              # Data pemesanan
```

## 🚀 Cara Menjalankan

### Compile

```bash
javac *.java
```

### Run

```bash
java Main
```

### Login

Pilih role:

- Ketik `admin` untuk masuk sebagai admin
- Ketik `user` untuk masuk sebagai pelanggan

## 📊 Format File CSV

### inventory.csv

```csv
ID,Nama,HargaPerHari,Stok
A001,Tenda 2 Orang,35000.00,10
A002,Matras,10000.00,20
```

### pemesanan.csv

```csv
IDPemesanan,NamaPenyewa,IDAalat,Status,SudahDikembalikan
P001,John Doe,A001,Dikonfirmasi,false
```

## 💰 Perhitungan Biaya

### Biaya Sewa

```
Total = Harga Sewa Harian × Durasi (hari) × Jumlah Unit
```

### Denda Keterlambatan

```
Denda = Harga Sewa Harian × Hari Terlambat × Pengali (1.5)
```

### Denda Kerusakan

```
Denda = Harga Alat Acuan × (Persentase Kerusakan / 100)
```

## 🔄 Alur Sistem

### Alur Pemesanan (User)

1. User login
2. Pilih menu "Sewa Alat"
3. Pilih alat dan tentukan spesifikasi
4. Pilih metode pembayaran
5. Sistem generate ID pemesanan
6. Observer memberikan notifikasi
7. Data tersimpan ke CSV

### Alur Konfirmasi (Admin)

1. Admin login
2. Lihat daftar pemesanan
3. Konfirmasi pembayaran
4. Status berubah menjadi "Dikonfirmasi"
5. Observer mencatat perubahan
6. Data diupdate ke CSV

### Alur Pengembalian (Admin)

1. Admin input ID pemesanan
2. Cek kondisi barang (aman/rusak)
3. Input hari keterlambatan (jika ada)
4. Sistem hitung denda (Strategy Pattern)
5. Proses pengembalian
6. Stok otomatis dikembalikan
7. Status berubah menjadi "Selesai"
8. Data diupdate ke CSV

## 🛡️ Validasi & Error Handling

- ✅ Validasi input angka
- ✅ Cek ketersediaan stok
- ✅ Validasi status pemesanan
- ✅ Prevent duplicate processing
- ✅ Auto-save data ke CSV

## 📝 Contoh Penggunaan

### Sewa Alat

```
Masukkan ID Alat: A001
Jumlah unit: 2
Durasi: 3 hari
Metode Pembayaran: Transfer Bank

Total: Rp 210,000
Status: MenungguBayar
```

### Pengembalian dengan Denda

```
Kondisi: Rusak
Persentase kerusakan: 20%
Hari terlambat: 2

Denda Keterlambatan: Rp 105,000
Denda Kerusakan: Rp 100,000
TOTAL DENDA: Rp 205,000
```

## 👨‍💻 Developer Notes

### Design Pattern Benefits

- **Singleton**: Konsistensi data global
- **Strategy**: Fleksibilitas metode pembayaran & perhitungan denda
- **Observer**: Real-time notification & logging

### Future Enhancements

- [ ] Integration dengan payment gateway
- [ ] Email/SMS notification
- [ ] Web-based interface
- [ ] Database integration
- [ ] Multi-language support
- [ ] Report generation

## 📞 Support

Untuk pertanyaan atau bug report, silakan hubungi admin sistem.

---

**KuyCamp** - Your Outdoor Adventure Partner 🏕️⛰️
