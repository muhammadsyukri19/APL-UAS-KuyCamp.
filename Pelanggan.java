class Pelanggan {
    private String namaPelanggan;

    public Pelanggan(String nama) {
        this.namaPelanggan = nama;
    }

    public Pemesanan buatPemesanan(String id, Alat alat, int durasiSewa, int jumlahUnit, MetodePembayaran metodePembayaran) {
        System.out.println("\n[Pelanggan Action] " + namaPelanggan + " membuat Pemesanan " + id);
        if (alat != null && alat.getStok() >= jumlahUnit) {
            alat.kurangiStok(jumlahUnit); // Kurangi stok sesuai jumlah yang dipesan
            Pemesanan p = new Pemesanan(id, alat, namaPelanggan, durasiSewa, jumlahUnit, metodePembayaran);
            // Proses pembayaran
            metodePembayaran.prosesPembayaran(p.getTotalBiaya());
            return p;
        } else {
            System.out.println("   > Alat tidak tersedia atau stok tidak mencukupi.");
            return new Pemesanan(id, null, namaPelanggan, durasiSewa, jumlahUnit, metodePembayaran);
        }
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }
}