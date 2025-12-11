import java.io.*;
import java.util.ArrayList; // Added import for Collections
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner; // Added import for Scanner

/**
 * Singleton hub aplikasi: menyimpan Inventory, daftar pemesanan, dan global Observers.
 */
public final class SistemReservasi {
        // Konfigurasi global (dari KonfigurasiSistem)
        public static final double PENGALI_DENDA_KETERLAMBATAN = 1.5;
        public static final double HARGA_ALAT_DEFAULT = 500000.0; // Harga acuan untuk kerusakan

        public double getPengaliDenda() { return PENGALI_DENDA_KETERLAMBATAN; }
        public double getHargaAlatAcuan() { return HARGA_ALAT_DEFAULT; }
    private static final SistemReservasi INSTANCE = new SistemReservasi();

    private final Inventory inventory = new Inventory();
    private final List<Observer> globalObservers = new ArrayList<>();
    private final Map<String, Pemesanan> daftarPemesanan = new HashMap<>();

    private SistemReservasi() { }

    public static SistemReservasi getInstance() { return INSTANCE; }

    public Inventory getInventory() { return inventory; }

    protected void addGlobalObserver(Observer o) {
        if (o != null) globalObservers.add(o);
    }

    protected void registerPemesanan(Pemesanan p) {
        if (p == null) return;
        for (Observer o : globalObservers) p.addObserver(o);
        daftarPemesanan.put(p.getIdPemesanan(), p);
    }

    public Pemesanan getPemesananById(String id) {
        return daftarPemesanan.get(id);
    }

    public Map<String, Pemesanan> getSemuaPemesanan() {
        return Collections.unmodifiableMap(daftarPemesanan);
    }

    public void simpanPemesananKeCSV(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (Pemesanan p : daftarPemesanan.values()) {
                // Hanya simpan pemesanan yang belum selesai
                if (!p.getStatus().equals("Selesai")) {
                    writer.printf("%s,%s,%s,%s,%s,%d,%d,%s,%.2f%n",
                        p.getIdPemesanan(),
                        p.getNamaPenyewa(),
                        p.getAlat() != null ? p.getAlat().getIdAlat() : "-",
                        p.getStatus(),
                        p.isSudahDikembalikan() ? "true" : "false",
                        p.getDurasiSewa(),
                        p.getJumlahUnit(),
                        p.getMetodePembayaran().getNamaMetode(),
                        p.getTotalBiaya()
                    );
                }
            }
            System.out.println("-> Data pemesanan berhasil disimpan ke file CSV.");
        } catch (IOException e) {
            System.out.println("-> Terjadi kesalahan saat menyimpan pemesanan: " + e.getMessage());
        }
    }

    public void muatPemesananDariCSV(String filePath) {
        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split(",");
                if (data.length >= 5) {
                    String id = data[0];
                    String namaPenyewa = data[1];
                    String idAlat = data[2];
                    String status = data[3];
                    boolean sudahDikembalikan = Boolean.parseBoolean(data[4]);
                    int durasiSewa = data.length > 5 ? Integer.parseInt(data[5]) : 1;
                    int jumlahUnit = data.length > 6 ? Integer.parseInt(data[6]) : 1;
                    String namaMetode = data.length > 7 ? data[7] : "Cash";
                    
                    // Buat metode pembayaran default
                    MetodePembayaran metodeBayar = new PembayaranCash();
                    if (namaMetode.contains("Bank")) {
                        metodeBayar = new PembayaranBank("BCA", "1234567890");
                    } else if (namaMetode.contains("Wallet")) {
                        metodeBayar = new PembayaranEWallet("OVO/GoPay/Dana", "081234567890");
                    }

                    Alat alat = idAlat.equals("-") ? null : inventory.cariAlatById(idAlat);
                    Pemesanan p = new Pemesanan(id, alat, namaPenyewa, durasiSewa, jumlahUnit, metodeBayar);
                    p.setStatus(status);
                    if (sudahDikembalikan) {
                        p.prosesPengembalian();
                    }
                    daftarPemesanan.put(id, p);
                }
            }
            System.out.println("-> Data pemesanan berhasil dimuat dari file CSV.");
        } catch (FileNotFoundException e) {
            System.out.println("-> File CSV tidak ditemukan: " + filePath);
        } catch (Exception e) {
            System.out.println("-> Terjadi kesalahan saat memuat pemesanan: " + e.getMessage());
        }
    }
}
