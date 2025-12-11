
interface DendaStrategy {
    
    /**
     * Menghitung total biaya tambahan yang harus dibayar.
     * @param nilaiDasar Harga acuan (misal: harga sewa harian atau harga alat baru).
     * @param faktorMasalah Durasi (hari terlambat) atau tingkat (persentase kerusakan).
     * @return Total biaya.
     */
    double hitungDenda(double nilaiDasar, int faktorMasalah);
}