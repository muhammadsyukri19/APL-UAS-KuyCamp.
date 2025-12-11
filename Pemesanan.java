import java.util.ArrayList;
import java.util.List;

/**
 * Kelas Pemesanan: Bertindak sebagai Subject (Publisher) dalam Observer Pattern,
 * dan sebagai Context untuk Strategy Pattern.
 */
class Pemesanan implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private String idPemesanan;
    private String status;
    private double hargaSewaHarian; // Data untuk Strategy
    private Alat alat; // referensi alat yang disewa
    private String namaPenyewa;
    private boolean sudahDikembalikan; // Status pengembalian alat
    private final int durasiSewa; // Durasi sewa dalam hari
    private final int jumlahUnit; // Jumlah unit yang disewa
    private final MetodePembayaran metodePembayaran; // Metode pembayaran
    private final double totalBiaya; // Total biaya sewa

    public Pemesanan(String id, Alat alat, String namaPenyewa, int durasiSewa, int jumlahUnit, MetodePembayaran metodePembayaran) {
        this.idPemesanan = id;
        this.status = "MenungguBayar";
        this.alat = alat;
        this.hargaSewaHarian = (alat != null) ? alat.getHargaSewaHarian() : 0.0;
        this.namaPenyewa = namaPenyewa;
        this.sudahDikembalikan = false; 
        this.durasiSewa = durasiSewa;
        this.jumlahUnit = jumlahUnit;
        this.metodePembayaran = metodePembayaran;
        this.totalBiaya = calculateTotalBiaya();
        
        System.out.println("\n[Pemesanan " + id + " Dibuat]");
        System.out.println("Alat: " + (alat != null ? alat.getNamaAlat() : "-"));
        System.out.println("Jumlah: " + jumlahUnit + " unit");
        System.out.println("Durasi: " + durasiSewa + " hari");
        System.out.printf("Total Biaya: Rp %,.2f%n", totalBiaya);
        System.out.println("Status: " + status);

        // Notifikasi observer: pemesanan/sewa baru
        notifyObservers("SEWA", "Pemesanan " + id + " dibuat oleh " + namaPenyewa + ". Status: " + status);
    }
    
    private double calculateTotalBiaya() {
        return hargaSewaHarian * durasiSewa * jumlahUnit;
    }

    // --- Implementasi Subject (Observer Pattern) ---
    @Override
    public void addObserver(Observer o) { observers.add(o); }
    @Override
    public void removeObserver(Observer o) { observers.remove(o); }
    @Override
    public void notifyObservers(String event, String data) {
        for (Observer observer : observers) {
            observer.update(event, data);
        }
    }

    // --- Metode Bisnis Utama (Perubahan Status memicu Observer) ---
    public void setStatus(String newStatus) {
        this.status = newStatus;
        System.out.println("[Subject Change] Status Pemesanan " + idPemesanan + " diubah menjadi: " + newStatus);
        notifyObservers("STATUS_CHANGE", "Pemesanan " + idPemesanan + ": " + newStatus);
        if (newStatus.equals("Dikonfirmasi")) {
            notifyObservers("KONFIRMASI", "Pembayaran untuk " + idPemesanan + " telah dikonfirmasi.");
        } else if (newStatus.equals("MenungguBayar")) {
            notifyObservers("PEMBAYARAN", "Pemesanan " + idPemesanan + " menunggu pembayaran.");
        }
    }

    // --- Metode Strategy (Context Method) ---
    public double hitungDenda(DendaStrategy strategy, int faktor) {
        double nilaiAcuan = this.hargaSewaHarian;
        // Ambil nilai acuan yang sesuai (Singleton digunakan untuk harga acuan alat)
        if (strategy instanceof KerusakanStrategy) {
            nilaiAcuan = SistemReservasi.getInstance().getHargaAlatAcuan();
        }
        
        double denda = strategy.hitungDenda(nilaiAcuan, faktor);
        
        notifyObservers("DENDA_DIBUAT", "Denda Rp " + String.format("%,.2f", denda) + " (Faktor: " + faktor + ")");
        return denda;
    }
    
    // Getter
    public String getIdPemesanan() { return idPemesanan; }
    public String getStatus() { return status; }
    public Alat getAlat() { return alat; }
    public String getNamaPenyewa() { return namaPenyewa; }
    public boolean isSudahDikembalikan() { return sudahDikembalikan; }
    public int getDurasiSewa() { return durasiSewa; }
    public int getJumlahUnit() { return jumlahUnit; }
    public MetodePembayaran getMetodePembayaran() { return metodePembayaran; }
    public double getTotalBiaya() { return totalBiaya; }

    public void prosesPengembalian() {
        if (!sudahDikembalikan) {
            this.sudahDikembalikan = true;
            System.out.println("[Pemesanan] Alat dengan ID " + idPemesanan + " telah dikembalikan.");
            notifyObservers("PENGEMBALIAN", "Pemesanan " + idPemesanan + " telah dikembalikan.");
        } else {
            System.out.println("[Pemesanan] Alat sudah dikembalikan sebelumnya.");
        }
    }
}