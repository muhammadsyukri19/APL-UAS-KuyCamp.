public class Alat {
    private String idAlat;
    private String namaAlat;
    private double hargaSewaHarian;
    private boolean tersedia;
    private int stok; // Jumlah stok barang

    public Alat(String id, String nama, double harga, int stok) {
        this.idAlat = id;
        this.namaAlat = nama;
        this.hargaSewaHarian = harga;
        this.stok = stok;
        this.tersedia = stok > 0;
    }

    public String getIdAlat() { return idAlat; }
    public String getNamaAlat() { return namaAlat; }
    public double getHargaSewaHarian() { return hargaSewaHarian; }
    public boolean isTersedia() { return tersedia; }
    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
        this.tersedia = stok > 0;
    }

    public void kurangiStok(int jumlah) {
        if (stok >= jumlah) {
            stok -= jumlah;
            this.tersedia = stok > 0;
        }
    }

    public void tambahStok(int jumlah) {
        stok += jumlah;
        this.tersedia = stok > 0;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - Rp %,.2f - Stok: %d - %s", idAlat, namaAlat, hargaSewaHarian, stok,
                (tersedia ? "Tersedia" : "Tidak Tersedia"));
    }
}
