import java.util.Scanner;

public class Main {
    private static final String PEMESANAN_FILE = "pemesanan.csv";
    private static final String INVENTORY_FILE = "inventory.csv";
    
    public static void main(String[] args) {
        // Konfigurasi global sudah di SistemReservasi

        System.out.println("=======================================================");
        System.out.println("  SISTEM RESERVASI KUYCAMP - RENTAL ALAT CAMPING");
        System.out.println("  (Strategy, Observer, Singleton Patterns)");
        System.out.println("=======================================================");

        try (Scanner sc = new Scanner(System.in)) {
            SistemReservasi hub = SistemReservasi.getInstance();
            Inventory inventory = hub.getInventory();

            // Muat data dari file
            inventory.muatDariFile(INVENTORY_FILE);
            hub.muatPemesananDariCSV(PEMESANAN_FILE);

            boolean running = true;
            while (running) {
                System.out.println("\n==============================================");
                System.out.println("  SELAMAT DATANG DI SISTEM RESERVASI KUYCAMP");
                System.out.println("==============================================");
                System.out.println("Pilih role:");
                System.out.println("1. Admin");
                System.out.println("2. User");
                System.out.println("3. Keluar");
                System.out.print("Pilihan Anda [1/2/3]: ");
                String pilihan = sc.nextLine().trim();

                switch (pilihan) {
                    case "1" -> {
                        System.out.print("Masukkan nama Admin: ");
                        String namaAdmin = sc.nextLine();
                        System.out.print("Masukkan kata sandi admin: ");
                        String pass = sc.nextLine();
                        if (pass.equals("admin123")) {
                            menuAdmin(sc, hub, inventory, namaAdmin);
                        } else {
                            System.out.println("Kata sandi admin salah!");
                        }
                    }
                    case "2" -> {
                        menuUser(sc, hub, inventory);
                    }
                    case "3" -> running = false;
                    default -> System.out.println(" Pilihan tidak valid! Pilih 1, 2, atau 3.");
                }
            }

            // Simpan semua data sebelum keluar
            inventory.simpanKeFile(INVENTORY_FILE);
            hub.simpanPemesananKeCSV(PEMESANAN_FILE);
            System.out.println("\n=== Terima kasih telah menggunakan KuyCamp! ===");
        }
    }
    
    private static void menuUser(Scanner sc, SistemReservasi hub, Inventory inventory) {
        System.out.print("Masukkan username: ");
        String namaPelanggan = sc.nextLine().trim();
        System.out.print("Masukkan kata sandi: ");
        String pass = sc.nextLine();

        java.io.File userFile = new java.io.File("user.txt");
        java.util.List<String> users = new java.util.ArrayList<>();
        boolean userTerdaftar = false;
        if (userFile.exists()) {
            try (java.util.Scanner fileScanner = new java.util.Scanner(userFile)) {
                while (fileScanner.hasNextLine()) {
                    String userLine = fileScanner.nextLine().trim();
                    if (userLine.equals(namaPelanggan)) userTerdaftar = true;
                    users.add(userLine);
                }
            } catch (Exception e) {
                System.out.println("[PERINGATAN] Tidak bisa membaca user.txt: " + e.getMessage());
            }
        }

        if (!userTerdaftar) {
            // Daftar user baru
            if (pass.equals("user123")) {
                try (java.io.FileWriter fw = new java.io.FileWriter(userFile, true)) {
                    fw.write(namaPelanggan + System.lineSeparator());
                } catch (Exception e) {
                    System.out.println("[PERINGATAN] Tidak bisa menyimpan user ke file: " + e.getMessage());
                }
                System.out.println("User baru berhasil didaftarkan!");
            } else {
                System.out.println("Kata sandi salah! Akses ditolak.");
                return;
            }
        } else {
            // User sudah terdaftar, cek sandi
            if (!pass.equals("user123")) {
                System.out.println("Kata sandi salah! Akses ditolak.");
                return;
            }
        }

        Pelanggan user = new Pelanggan(namaPelanggan);
        // Daftarkan observer untuk notifikasi
        NotifikasiPelanggan notif = new NotifikasiPelanggan(namaPelanggan);
        hub.addGlobalObserver(notif);
        
        boolean running = true;
        while (running) {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║        MENU PELANGGAN              ║");
            System.out.println("╠════════════════════════════════════╣");
            System.out.println("║ 1. Lihat Ketersediaan Alat         ║");
            System.out.println("║ 2. Sewa Alat                       ║");
            System.out.println("║ 3. Cek Reservasi Saya              ║");
            System.out.println("║ 4. Info Destinasi Hiking           ║");
            System.out.println("║ 5. Keluar                          ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.print("Pilih menu: ");
            String pilih = sc.nextLine().trim();
            switch (pilih) {
                case "1" -> inventory.tampilkanDaftar();
                case "2" -> prosesSewa(sc, user, hub, inventory);
                case "3" -> cekReservasiPelanggan(hub, namaPelanggan);
                case "4" -> tampilkanDestinasiHiking();
                case "5" -> {
                    System.out.println("-> Terima kasih, " + namaPelanggan + "!");
                    running = false;
                }
                default -> System.out.println(" Pilihan tidak valid!");
            }
        }
    }
    
    private static void prosesSewa(Scanner sc, Pelanggan user, SistemReservasi hub, Inventory inventory) {
        System.out.println("\n=== PROSES SEWA ALAT ===");
        inventory.tampilkanDaftar();
        
        System.out.print("\nMasukkan ID Alat yang ingin disewa: ");
        String idAlat = sc.nextLine().trim();
        Alat alat = inventory.cariAlatById(idAlat);
        
        if (alat == null) {
            System.out.println(" Alat tidak ditemukan!");
            return;
        }
        
        if (alat.getStok() == 0) {
            System.out.println(" Maaf, stok alat habis!");
            return;
        }
        
        System.out.print("Berapa unit yang ingin disewa? (Tersedia: " + alat.getStok() + "): ");
        int jumlahUnit;
        try {
            jumlahUnit = Integer.parseInt(sc.nextLine().trim());
            if (jumlahUnit <= 0 || jumlahUnit > alat.getStok()) {
                System.out.println(" Jumlah tidak valid!");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println(" Input tidak valid!");
            return;
        }
        
        System.out.print("Berapa hari durasi sewa? ");
        int durasiSewa;
        try {
            durasiSewa = Integer.parseInt(sc.nextLine().trim());
            if (durasiSewa <= 0) {
                System.out.println(" Durasi harus lebih dari 0 hari!");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println(" Input tidak valid!");
            return;
        }
        
        // Hitung total biaya
        double totalBiaya = alat.getHargaSewaHarian() * durasiSewa * jumlahUnit;
        System.out.printf("\nTotal Biaya: Rp %,.2f%n", totalBiaya);
        
        // Pilih metode pembayaran
        System.out.println("\nPilih Metode Pembayaran:");
        System.out.println("1. Cash (Bayar di kasir)");
        System.out.println("2. Transfer Bank");
        System.out.println("3. E-Wallet");
        System.out.print("Pilihan: ");
        
        MetodePembayaran metodeBayar;
        String pilihanBayar = sc.nextLine().trim();
        
        switch (pilihanBayar) {
            case "1" -> metodeBayar = new PembayaranCash();
            case "2" -> metodeBayar = new PembayaranBank("BSI", "7258151199");
            case "3" -> metodeBayar = new PembayaranEWallet("OVO/GoPay/Dana", "08195632087399");
            default -> {
                System.out.println(" Metode pembayaran tidak valid!");
                return;
            }
        }
        
        // Generate ID pemesanan
        String idPemesanan = "P" + System.currentTimeMillis();
        
        // Buat pemesanan
        Pemesanan pemesanan = user.buatPemesanan(idPemesanan, alat, durasiSewa, jumlahUnit, metodeBayar);
        hub.registerPemesanan(pemesanan);
        hub.simpanPemesananKeCSV(PEMESANAN_FILE);
        
        System.out.println("\n Pemesanan berhasil dibuat!");
        System.out.println("ID Pemesanan: " + idPemesanan);
        System.out.println("Simpan ID ini untuk tracking pemesanan Anda.");
    }
    
    private static void cekReservasiPelanggan(SistemReservasi hub, String namaPelanggan) {
        System.out.println("\n=== RESERVASI ANDA ===");
        boolean found = false;
        
        for (Pemesanan p : hub.getSemuaPemesanan().values()) {
            if (p.getNamaPenyewa().equalsIgnoreCase(namaPelanggan)) {
                found = true;
                System.out.println("\n─────────────────────────────────");
                System.out.println("ID Pemesanan: " + p.getIdPemesanan());
                System.out.println("Alat: " + (p.getAlat() != null ? p.getAlat().getNamaAlat() : "-"));
                System.out.println("Jumlah: " + p.getJumlahUnit() + " unit");
                System.out.println("Durasi: " + p.getDurasiSewa() + " hari");
                System.out.printf("Total Biaya: Rp %,.2f%n", p.getTotalBiaya());
                System.out.println("Status: " + p.getStatus());
                System.out.println("Dikembalikan: " + (p.isSudahDikembalikan() ? "Ya" : "Belum"));
                System.out.println("Metode Bayar: " + p.getMetodePembayaran().getNamaMetode());
            }
        }
        
        if (!found) {
            System.out.println(" Anda belum memiliki reservasi.");
        }
    }
    
    private static void tampilkanDestinasiHiking() {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║        DESTINASI HIKING POPULER DI ACEH              ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║ 1. Gunung Seulawah Agam (Aceh Besar)                 ║");
        System.out.println("║    - Tingkat: Menengah                               ║");
        System.out.println("║    - Waktu: 1-2 hari                                 ║");
        System.out.println("║                                                      ║");
        System.out.println("║ 2. Gunung Geureutee (Aceh Besar)                     ║");
        System.out.println("║    - Tingkat: Mudah - Menengah                       ║");
        System.out.println("║    - Waktu: 4-6 jam                                  ║");
        System.out.println("║                                                      ║");
        System.out.println("║ 3. Gunung Burni Telong (Bener Meriah)                ║");
        System.out.println("║    - Tingkat: Menengah                               ║");
        System.out.println("║    - Waktu: 8-12 jam                                 ║");
        System.out.println("║                                                      ║");
        System.out.println("║ 4. Gunung Leuser (Aceh Tenggara)                     ║");
        System.out.println("║    - Tingkat: Sulit                                  ║");
        System.out.println("║    - Waktu: 5-10 hari                                ║");
        System.out.println("║                                                      ║");
        System.out.println("║ 5. Gunung Peut Sague (Pidie)                         ║");
        System.out.println("║    - Tingkat: Sulit                                  ║");
        System.out.println("║    - Waktu: 3-4 hari                                 ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println("\nTip: Sesuaikan pemilihan alat hiking berdasarkan cuaca dan medan tempur");
    }
    
    private static void menuAdmin(Scanner sc, SistemReservasi hub, Inventory inventory, String namaAdmin) {
        Admin admin = new Admin(namaAdmin);
        hub.addGlobalObserver(new LogAdmin(namaAdmin));
        
        boolean running = true;
        while (running) {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║          MENU ADMIN                ║");
            System.out.println("╠════════════════════════════════════╣");
            System.out.println("║ MANAJEMEN INVENTORY                ║");
            System.out.println("║  1. Lihat Semua Alat               ║");
            System.out.println("║  2. Tambah Alat Baru               ║");
            System.out.println("║  3. Hapus Alat                     ║");
            System.out.println("║  4. Update Stok Alat               ║");
            System.out.println("║                                    ║");
            System.out.println("║ MANAJEMEN PEMESANAN                ║");
            System.out.println("║  5. Lihat Semua Pemesanan          ║");
            System.out.println("║  6. Konfirmasi Pembayaran          ║");
            System.out.println("║  7. Proses Pengembalian            ║");
            System.out.println("║                                    ║");
            System.out.println("║  8. Simpan & Keluar                ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.print("Pilih menu: ");
            String pilih = sc.nextLine().trim();
            switch (pilih) {
                case "1" -> inventory.tampilkanDaftar();
                case "2" -> tambahAlatBaru(sc, admin, inventory);
                case "3" -> hapusAlat(sc, admin, inventory);
                case "4" -> updateStokAlat(sc, inventory);
                case "5" -> lihatSemuaPemesanan(hub);
                case "6" -> konfirmasiPembayaran(sc, hub);
                case "7" -> prosesPengembalian(sc, hub);
                case "8" -> {
                    System.out.println(" Data akan disimpan. Sampai jumpa, " + namaAdmin + "!");
                    running = false;
                }
                default -> System.out.println(" Pilihan tidak valid!");
            }
        }
    }
    
    private static void tambahAlatBaru(Scanner sc, Admin admin, Inventory inventory) {
        System.out.println("\n=== TAMBAH ALAT BARU ===");
        System.out.print("ID Alat: ");
        String id = sc.nextLine().trim();
        
        if (inventory.cariAlatById(id) != null) {
            System.out.println(" ID Alat sudah ada!");
            return;
        }
        
        System.out.print("Nama Alat: ");
        String nama = sc.nextLine().trim();
        
        System.out.print("Harga Sewa per Hari: ");
        double harga;
        try {
            harga = Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println(" Input tidak valid!");
            return;
        }
        
        System.out.print("Jumlah Stok: ");
        int stok;
        try {
            stok = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println(" Input tidak valid!");
            return;
        }
        
        admin.tambahAlat(inventory, id, nama, harga, stok);
        inventory.simpanKeFile(INVENTORY_FILE);
    }
    
    private static void hapusAlat(Scanner sc, Admin admin, Inventory inventory) {
        System.out.println("\n=== HAPUS ALAT ===");
        inventory.tampilkanDaftar();
        System.out.print("\nMasukkan ID Alat yang akan dihapus: ");
        String id = sc.nextLine().trim();
        
        admin.hapusAlat(inventory, id);
        inventory.simpanKeFile(INVENTORY_FILE);
    }
    
    private static void updateStokAlat(Scanner sc, Inventory inventory) {
        System.out.println("\n=== UPDATE STOK ALAT ===");
        inventory.tampilkanDaftar();
        
        System.out.print("\nMasukkan ID Alat: ");
        String id = sc.nextLine().trim();
        Alat alat = inventory.cariAlatById(id);
        
        if (alat == null) {
            System.out.println(" Alat tidak ditemukan!");
            return;
        }
        
        System.out.println("Stok saat ini: " + alat.getStok());
        System.out.print("Tambah stok sebanyak: ");
        
        try {
            int jumlah = Integer.parseInt(sc.nextLine().trim());
            alat.tambahStok(jumlah);
            System.out.println(" Stok berhasil diupdate!");
            inventory.simpanKeFile(INVENTORY_FILE);
        } catch (NumberFormatException e) {
            System.out.println(" Input tidak valid!");
        }
    }
    
    private static void lihatSemuaPemesanan(SistemReservasi hub) {
        System.out.println("\n╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    DAFTAR SEMUA PEMESANAN                     ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        
        if (hub.getSemuaPemesanan().isEmpty()) {
            System.out.println(" Belum ada pemesanan.");
            return;
        }
        
        for (Pemesanan p : hub.getSemuaPemesanan().values()) {
            System.out.println("\n─────────────────────────────────────────────────");
            System.out.println("ID: " + p.getIdPemesanan());
            System.out.println("Penyewa: " + p.getNamaPenyewa());
            System.out.println("Alat: " + (p.getAlat() != null ? p.getAlat().getNamaAlat() : "-"));
            System.out.println("Jumlah: " + p.getJumlahUnit() + " unit x " + p.getDurasiSewa() + " hari");
            System.out.printf("Total: Rp %,.2f%n", p.getTotalBiaya());
            System.out.println("Status: " + p.getStatus());
            System.out.println("Dikembalikan: " + (p.isSudahDikembalikan() ? "Ya" : "Belum"));
            System.out.println("Metode Bayar: " + p.getMetodePembayaran().getNamaMetode());
        }
    }
    
    private static void konfirmasiPembayaran(Scanner sc, SistemReservasi hub) {
        System.out.println("\n=== KONFIRMASI PEMBAYARAN ===");
        System.out.print("Masukkan ID Pemesanan: ");
        String id = sc.nextLine().trim();
        
        Pemesanan p = hub.getPemesananById(id);
        if (p == null) {
            System.out.println(" Pemesanan tidak ditemukan!");
            return;
        }
        
        if (!p.getStatus().equals("MenungguBayar")) {
            System.out.println(" Pemesanan sudah dikonfirmasi atau selesai!");
            return;
        }
        
        System.out.println("\nDetail Pemesanan:");
        System.out.println("Penyewa: " + p.getNamaPenyewa());
        System.out.println("Alat: " + (p.getAlat() != null ? p.getAlat().getNamaAlat() : "-"));
        System.out.printf("Total: Rp %,.2f%n", p.getTotalBiaya());
        System.out.println("Metode: " + p.getMetodePembayaran().getNamaMetode());
        
        System.out.print("\nKonfirmasi pembayaran? (y/n): ");
        String konfirmasi = sc.nextLine().trim().toLowerCase();
        
        if (konfirmasi.equals("y")) {
            p.setStatus("Dikonfirmasi");
            hub.simpanPemesananKeCSV(PEMESANAN_FILE);
            System.out.println(" Pembayaran dikonfirmasi! Alat siap diambil.");
        } else {
            System.out.println(" Pembayaran dibatalkan.");
        }
    }
    
    private static void prosesPengembalian(Scanner sc, SistemReservasi hub) {
        System.out.println("\n=== PROSES PENGEMBALIAN ===");
        System.out.print("Masukkan ID Pemesanan: ");
        String id = sc.nextLine().trim();
        
        Pemesanan p = hub.getPemesananById(id);
        if (p == null) {
            System.out.println(" Pemesanan tidak ditemukan!");
            return;
        }
        
        if (p.isSudahDikembalikan()) {
            System.out.println(" Pemesanan sudah diproses pengembalian sebelumnya!");
            return;
        }
        
        if (!p.getStatus().equals("Dikonfirmasi")) {
            System.out.println(" Pemesanan belum dikonfirmasi atau belum valid!");
            return;
        }
        
        System.out.println("\nDetail Pemesanan:");
        System.out.println("Penyewa: " + p.getNamaPenyewa());
        System.out.println("Alat: " + (p.getAlat() != null ? p.getAlat().getNamaAlat() : "-"));
        System.out.println("Jumlah: " + p.getJumlahUnit() + " unit");
        System.out.println("Durasi: " + p.getDurasiSewa() + " hari");
        
        // Cek kondisi barang
        System.out.println("\nKondisi Barang:");
        System.out.println("1. Barang Aman (Tidak ada kerusakan)");
        System.out.println("2. Barang Rusak (Ada kerusakan)");
        System.out.print("Pilih kondisi: ");
        String kondisi = sc.nextLine().trim();
        
        double totalDenda = 0;
        
        // Cek keterlambatan
        System.out.print("\nApakah ada keterlambatan? (hari, 0 jika tidak ada): ");
        int hariTerlambat;
        try {
            hariTerlambat = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println(" Input tidak valid!");
            return;
        }
        
        if (hariTerlambat > 0) {
            DendaStrategy keterlambatan = new KeterlambatanStrategy();
            double dendaTerlambat = p.hitungDenda(keterlambatan, hariTerlambat);
            totalDenda += dendaTerlambat;
            System.out.printf("💰 Denda Keterlambatan: Rp %,.2f%n", dendaTerlambat);
        }
        
        // Cek kerusakan
        if (kondisi.equals("2")) {
            System.out.print("Masukkan persentase kerusakan (0-100): ");
            int persentaseKerusakan;
            try {
                persentaseKerusakan = Integer.parseInt(sc.nextLine().trim());
                if (persentaseKerusakan > 0 && persentaseKerusakan <= 100) {
                    DendaStrategy kerusakan = new KerusakanStrategy();
                    double dendaKerusakan = p.hitungDenda(kerusakan, persentaseKerusakan);
                    totalDenda += dendaKerusakan;
                    System.out.printf("💰 Denda Kerusakan: Rp %,.2f%n", dendaKerusakan);
                }
            } catch (NumberFormatException e) {
                System.out.println(" Input tidak valid!");
                return;
            }
        }
        
        if (totalDenda > 0) {
            System.out.printf("\n💰 TOTAL DENDA: Rp %,.2f%n", totalDenda);
        } else {
            System.out.println("\n Tidak ada denda.");
        }
        
        // Proses pengembalian
        p.prosesPengembalian();
        p.setStatus("Selesai");
        
        // Kembalikan stok
        Alat alat = p.getAlat();
        if (alat != null) {
            alat.tambahStok(p.getJumlahUnit());
            System.out.println(" Stok alat dikembalikan: " + p.getJumlahUnit() + " unit");
        }
        
        hub.simpanPemesananKeCSV(PEMESANAN_FILE);
        System.out.println("\n Pengembalian berhasil diproses!");
    }
}