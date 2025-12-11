class Admin {
    private final String namaAdmin; // Made final as it does not change after initialization

    public Admin(String nama) {
        this.namaAdmin = nama;
        System.out.println("\n[Admin Login] Admin " + namaAdmin + " siap mengelola sistem.");
    }

    // R06: Mengubah status Pemesanan (memicu Observer)
    public void konfirmasiPembayaran(Pemesanan p) {
        System.out.println("\n--- ADMIN ACTION: Konfirmasi Pembayaran ---");
        p.setStatus("Dikonfirmasi");
    }

    // R05: Mencatat pengembalian dan menghitung denda (menggunakan Strategy)
    public double prosesPengembalian(Pemesanan p, int hariTerlambat, int persentaseKerusakan) {
        System.out.println("\n--- ADMIN ACTION: Proses Pengembalian Alat ---");
        
        // 1. Tentukan Strategi Keterlambatan (Strategy)
        DendaStrategy keterlambatan = new KeterlambatanStrategy();
        double dendaTerlambat = p.hitungDenda(keterlambatan, hariTerlambat);
        System.out.printf("   > Denda Keterlambatan: Rp %,.2f%n", dendaTerlambat);

        // 2. Tentukan Strategi Kerusakan (Strategy)
        DendaStrategy kerusakan = new KerusakanStrategy();
        double dendaKerusakan = p.hitungDenda(kerusakan, persentaseKerusakan);
        System.out.printf("   > Denda Kerusakan: Rp %,.2f%n", dendaKerusakan);

        // 3. Update status pemesanan
        p.setStatus("Selesai");

        // Jika ada alat terkait, kembalikan ketersediaannya
        Alat alat = p.getAlat();
        if (alat != null) {
            if (alat.getStok() > 0) {
                alat.kurangiStok(1);
            }
        }

        return dendaTerlambat + dendaKerusakan;
    }

    // R04: Proses pengembalian pemesanan
    public void prosesPengembalian(Pemesanan p) {
        System.out.println("\n--- ADMIN ACTION: Proses Pengembalian ---");
        if (!p.isSudahDikembalikan()) {
            p.prosesPengembalian();
            Alat alat = p.getAlat();
            if (alat != null) {
                alat.tambahStok(1); // Kembalikan stok alat
                System.out.println("-> Stok alat " + alat.getNamaAlat() + " telah diperbarui.");
            }
        } else {
            System.out.println("-> Pemesanan sudah diproses sebelumnya.");
        }
    }

    // --- Management Inventory Simple ---
    public void tambahAlat(Inventory inv, String id, String nama, double harga, int stok) {
        Alat a = new Alat(id, nama, harga, stok);
        inv.tambahAlat(a);
    }

    public void hapusAlat(Inventory inv, String id) {
        boolean ok = inv.hapusAlat(id);
        if (!ok) System.out.println("-> Hapus gagal: Alat tidak ditemukan.");
    }

    public void listAlat(Inventory inv) {
        inv.tampilkanDaftar();
    }
}