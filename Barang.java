// Super Class / Parent (Poin c: Inheritance, Poin a: Class & Constructor)
abstract class Barang {
    protected String kode;
    protected String nama;
    protected double harga;
    protected int stok;

    public Barang(String kode, String nama, double harga, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    // Method abstract untuk perhitungan (Poin d: Perhitungan Matematika)
    // Menghitung total nilai aset (Harga x Stok)
    public abstract double hitungTotalAset();

    // String Manipulation (Poin e)
    public String getInfo() {
        return "KODE: " + kode.toUpperCase() + " | " + nama;
    }
}