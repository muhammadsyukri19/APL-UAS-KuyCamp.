class KeterlambatanStrategy implements DendaStrategy {
    
    private final double PENGALI;

    public KeterlambatanStrategy() {
        // Mengambil nilai pengali dari Singleton SistemReservasi
        this.PENGALI = SistemReservasi.getInstance().getPengaliDenda();
    }

    @Override
    public double hitungDenda(double hargaSewaHarian, int hariTerlambat) {
        if (hariTerlambat <= 0) {
            return 0.0;
        }
        // Formula: Harga Sewa Harian * Hari Terlambat * Pengali (dari Singleton)
        double totalDenda = hargaSewaHarian * hariTerlambat * PENGALI;
        return totalDenda;
    }
}