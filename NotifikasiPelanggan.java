class NotifikasiPelanggan implements Observer {
    private String namaPelanggan;

    public NotifikasiPelanggan(String nama) {
        this.namaPelanggan = nama;
        System.out.println("-> Notifikasi Pelanggan terdaftar atas nama " + nama + ".");
    }

    @Override
    public void update(String event, String data) {
        System.out.println("\n[OBSERVER NOTIFIKASI] Kepada Yth. " + namaPelanggan);
        switch (event) {
            case "STATUS_CHANGE" -> {
                System.out.println("   > Status reservasi Anda diperbarui: " + data);
            }
            case "SEWA" -> {
                System.out.println("   > Anda telah melakukan pemesanan. " + data);
            }
            case "PEMBAYARAN" -> {
                System.out.println("   > Status pembayaran: " + data);
            }
            case "KONFIRMASI" -> {
                System.out.println("   > Pembayaran Anda telah dikonfirmasi. " + data);
            }
            case "PENGEMBALIAN" -> {
                System.out.println("   > Pengembalian alat berhasil. " + data);
            }
            default -> {
                // event lain bisa diabaikan atau ditambah sesuai kebutuhan
            }
        }
        System.out.println("   > (Notifikasi dikirim via Email/Aplikasi)");
    }
    
    // Getter untuk demo
    public String getNamaPelanggan() {
        return namaPelanggan;
    }
}