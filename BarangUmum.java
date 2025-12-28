// Sub Class 2: Barang Umum (Sabun, Sapu, dll)
class BarangUmum extends Barang {
    private String merk;

    public BarangUmum(String kode, String nama, double harga, int stok, String merk) {
        super(kode, nama, harga, stok);
        this.merk = merk;
    }

    @Override
    public double hitungTotalAset() {
        return harga * stok;
    }
    
    public String getMerk() { return merk; }
}