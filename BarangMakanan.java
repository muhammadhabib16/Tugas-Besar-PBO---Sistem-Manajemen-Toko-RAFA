// Sub Class 1: Barang Makanan
class BarangMakanan extends Barang {
    private String tanggalExpired; // Format YYYY-MM-DD

    public BarangMakanan(String kode, String nama, double harga, int stok, String tanggalExpired) {
        super(kode, nama, harga, stok);
        this.tanggalExpired = tanggalExpired;
    }

    @Override
    public double hitungTotalAset() {
        // (Logika Matematika - Poin d)
        return harga * stok;
    }

    public String getExpired() { return tanggalExpired; }
}
