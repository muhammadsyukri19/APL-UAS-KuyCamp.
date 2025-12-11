/**
 * Interface untuk Strategy Pattern - Metode Pembayaran
 */
interface MetodePembayaran {
    /**
     * Memproses pembayaran dengan metode tertentu
     * @param jumlah Total jumlah yang harus dibayar
     * @return Status pembayaran (berhasil/gagal)
     */
    boolean prosesPembayaran(double jumlah);
    
    /**
     * Mendapatkan nama metode pembayaran
     * @return Nama metode pembayaran
     */
    String getNamaMetode();
}

/**
 * Implementasi pembayaran menggunakan Cash
 */
class PembayaranCash implements MetodePembayaran {
    @Override
    public boolean prosesPembayaran(double jumlah) {
        System.out.println("\n=== PEMBAYARAN CASH ===");
        System.out.printf("Total yang harus dibayar: Rp %,.2f%n", jumlah);
        System.out.println("-> Pembayaran cash berhasil diproses.");
        System.out.println("-> Silakan bayar di kasir saat pengambilan alat.");
        return true;
    }
    
    @Override
    public String getNamaMetode() {
        return "Cash";
    }
}

/**
 * Implementasi pembayaran menggunakan Transfer Bank
 */
class PembayaranBank implements MetodePembayaran {
    private final String namaBank;
    private final String nomorRekening;
    
    public PembayaranBank(String namaBank, String nomorRekening) {
        this.namaBank = namaBank;
        this.nomorRekening = nomorRekening;
    }
    
    @Override
    public boolean prosesPembayaran(double jumlah) {
        System.out.println("\n=== PEMBAYARAN TRANSFER BANK ===");
        System.out.printf("Total yang harus dibayar: Rp %,.2f%n", jumlah);
        System.out.println("Transfer ke:");
        System.out.println("Bank: " + namaBank);
        System.out.println("Rekening: " + nomorRekening);
        System.out.println("A.n: KuyCamp Official");
        System.out.println("-> Silakan transfer dalam 24 jam.");
        System.out.println("-> Kirim bukti transfer ke admin untuk konfirmasi.");
        return true;
    }
    
    @Override
    public String getNamaMetode() {
        return "Transfer Bank (" + namaBank + ")";
    }
}

/**
 * Implementasi pembayaran menggunakan E-Wallet
 */
class PembayaranEWallet implements MetodePembayaran {
    private final String jenisEWallet;
    private final String nomorTujuan;
    
    public PembayaranEWallet(String jenisEWallet, String nomorTujuan) {
        this.jenisEWallet = jenisEWallet;
        this.nomorTujuan = nomorTujuan;
    }
    
    @Override
    public boolean prosesPembayaran(double jumlah) {
        System.out.println("\n=== PEMBAYARAN E-WALLET ===");
        System.out.printf("Total yang harus dibayar: Rp %,.2f%n", jumlah);
        System.out.println("Transfer ke " + jenisEWallet + ": " + nomorTujuan);
        System.out.println("A.n: KuyCamp Official");
        System.out.println("-> Silakan transfer dalam 24 jam.");
        System.out.println("-> Screenshot bukti transfer dan kirim ke admin.");
        return true;
    }
    
    @Override
    public String getNamaMetode() {
        return "E-Wallet (" + jenisEWallet + ")";
    }
}
