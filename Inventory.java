import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Inventory {
    private List<Alat> daftarAlat = new ArrayList<>();

    public void tambahAlat(Alat a) {
        daftarAlat.add(a);
    }

    public boolean hapusAlat(String id) {
        for (Alat a : new ArrayList<>(daftarAlat)) {
            if (a.getIdAlat().equals(id)) {
                daftarAlat.remove(a);
                System.out.println("-> Alat dihapus: " + a.getNamaAlat());
                return true;
            }
        }
        return false;
    }

    public Alat cariAlatById(String id) {
        for (Alat a : daftarAlat) {
            if (a.getIdAlat().equals(id)) return a;
        }
        return null;
    }

    public List<Alat> getSemuaAlat() {
        return daftarAlat;
    }

    public void tampilkanDaftar() {
        System.out.println("\n== Daftar Alat di Inventory ==");
        if (daftarAlat.isEmpty()) {
            System.out.println("(Belum ada alat)");
            return;
        }
        for (Alat a : daftarAlat) {
            System.out.println(a.toString());
        }
    }

    public void muatDariFile(String filePath) {
        try (Scanner scanner = new Scanner(new File(filePath))) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split(",");
                if (data.length == 4) {
                    String id = data[0];
                    String nama = data[1];
                    double harga = Double.parseDouble(data[2]);
                    int stok = Integer.parseInt(data[3]);
                    tambahAlat(new Alat(id, nama, harga, stok));
                }
            }
            System.out.println("-> Data inventory berhasil dimuat dari file.");
        } catch (FileNotFoundException e) {
            System.out.println("-> File tidak ditemukan: " + filePath);
        } catch (Exception e) {
            System.out.println("-> Terjadi kesalahan saat memuat file: " + e.getMessage());
        }
    }

    public void simpanKeFile(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (Alat alat : daftarAlat) {
                writer.printf("%s,%s,%.2f,%d%n", alat.getIdAlat(), alat.getNamaAlat(), alat.getHargaSewaHarian(), alat.getStok());
            }
            System.out.println("-> Data inventory berhasil disimpan ke file.");
        } catch (IOException e) {
            System.out.println("-> Terjadi kesalahan saat menyimpan file: " + e.getMessage());
        }
    }
}
