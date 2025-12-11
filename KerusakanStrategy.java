class KerusakanStrategy implements DendaStrategy {

    @Override
    public double hitungDenda(double hargaAlatAcuan, int persentaseKerusakan) {
        if (persentaseKerusakan <= 0 || persentaseKerusakan > 100) {
            return 0.0;
        }
        // Formula: Harga Acuan * Persentase Kerusakan / 100
        double denda = hargaAlatAcuan * (persentaseKerusakan / 100.0);
        return denda;
    }
}