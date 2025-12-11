public interface Observer {
    /**
     * Dipanggil oleh Subject ketika terjadi perubahan status.
     * @param event Jenis kejadian (misalnya, STATUS_CHANGE, DENDA_DIBUAT).
     * @param data Detail informasi terkait kejadian.
     */
    void update(String event, String data);
}