class LogAdmin implements Observer {
    private String namaObserver;

    public LogAdmin(String nama) {
        this.namaObserver = nama;
        System.out.println("-> LogAdmin terdaftar untuk memantau sistem.");
    }

    @Override
    public void update(String event, String data) {
        // Hanya merespons event yang relevan
        if (event.equals("STATUS_CHANGE") || event.equals("DENDA_DIBUAT")) {
            System.out.println("\n[OBSERVER LOG] Admin Log mencatat perubahan: " + event);
            System.out.println("   > Data: " + data);
        }
    }
}