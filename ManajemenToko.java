import java.sql.*;
import java.util.ArrayList; // (Poin g: Collection Framework)
import java.util.Scanner;
import java.util.Date;
import java.text.SimpleDateFormat;

public class ManajemenToko implements AksesData {

    // Konfigurasi JDBC (Poin h: JDBC)
    static final String URL = "jdbc:mysql://localhost/db_toko_uas";
    static final String USER = "root";
    static final String PASS = ""; 

    static Connection conn;
    static Scanner input = new Scanner(System.in);
    
    // Collection untuk menampung riwayat pesan sementara (Poin g: Collection)
    static ArrayList<String> pesanLog = new ArrayList<>();

    public static void main(String[] args) {
        ManajemenToko app = new ManajemenToko();
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
            
            // Perulangan Menu (Poin d: Perulangan)
            while (true) {
                System.out.println("\n=== SISTEM TOKO RAFA ===");
                // Menampilkan Tanggal Hari ini (Poin e: Date Manipulation)
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy");
                System.out.println("Tanggal: " + sdf.format(new Date()));
                System.out.println("1. Tambah Barang (Create)");
                System.out.println("2. Lihat Stok & Aset (Read)");
                System.out.println("3. Update Stok (Update)");
                System.out.println("4. Hapus Barang (Delete)");
                System.out.println("5. Keluar");
                System.out.print("Pilih: ");
                
                String pilihan = input.nextLine();

                // Percabangan (Poin d: Percabangan)
                switch (pilihan) {
                    case "1": app.tambahBarang(); break;
                    case "2": app.tampilkanBarang(); break;
                    case "3": app.updateStok(); break;
                    case "4": app.hapusBarang(); break;
                    case "5": 
                        System.out.println("Terima kasih, Bos!");
                        conn.close();
                        System.exit(0);
                    default: System.out.println("Menu tidak ada!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error Koneksi: " + e.getMessage());
        }
    }

    // CREATE (Poin h: CRUD)
    @Override
    public void tambahBarang() {
        try {
            System.out.print("Kode Barang: ");
            String kode = input.nextLine();
            System.out.print("Nama Barang: ");
            String nama = input.nextLine();
            System.out.print("Tipe (1: Makanan, 2: Umum): ");
            int tipe = Integer.parseInt(input.nextLine());
            System.out.print("Harga: ");
            double harga = Double.parseDouble(input.nextLine());
            System.out.print("Stok Awal: ");
            int stok = Integer.parseInt(input.nextLine());

            String jenis = (tipe == 1) ? "Makanan" : "Umum";
            String info = "";

            if (tipe == 1) {
                System.out.print("Tgl Expired (YYYY-MM-DD): ");
                info = input.nextLine();
            } else {
                System.out.print("Merk: ");
                info = input.nextLine();
            }

            String sql = "INSERT INTO produk (kode_barang, nama_barang, jenis, harga, stok, info_tambahan) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setString(3, jenis);
            ps.setDouble(4, harga);
            ps.setInt(5, stok);
            ps.setString(6, info);

            ps.executeUpdate();
            System.out.println("Barang berhasil ditambahkan!");
            pesanLog.add("Menambah barang: " + nama); // Add to Collection

        } catch (Exception e) { // (Poin f: Exception Handling)
            System.out.println("Gagal Input: " + e.getMessage());
        }
    }

    // READ (Poin h: CRUD)
    @Override
    public void tampilkanBarang() {
        try {
            String sql = "SELECT * FROM produk";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n| KODE | NAMA | JENIS | STOK | NILAI ASET | INFO |");
            System.out.println("-------------------------------------------------------");

            while (rs.next()) {
                String kode = rs.getString("kode_barang");
                String nama = rs.getString("nama_barang");
                String jenis = rs.getString("jenis");
                double harga = rs.getDouble("harga");
                int stok = rs.getInt("stok");
                String info = rs.getString("info_tambahan");

                // Penerapan Polymorphism
                Barang barang;
                if (jenis.equalsIgnoreCase("Makanan")) {
                    barang = new BarangMakanan(kode, nama, harga, stok, info);
                } else {
                    barang = new BarangUmum(kode, nama, harga, stok, info);
                }

                // Output dengan String format (Poin e)
                System.out.printf("| %-4s | %-10s | %-7s | %-4d | Rp.%-9.0f | %-10s |\n", 
                    kode, 
                    nama, 
                    jenis, 
                    stok, 
                    barang.hitungTotalAset(), // Memanggil method abstract
                    info
                );
            }
            System.out.println("-------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("Gagal Baca Data: " + e.getMessage());
        }
    }

    // UPDATE (Poin h: CRUD)
    @Override
    public void updateStok() {
        try {
            System.out.print("Masukkan Kode Barang: ");
            String kode = input.nextLine();
            System.out.print("Masukkan Stok Baru: ");
            int stokBaru = Integer.parseInt(input.nextLine());

            String sql = "UPDATE produk SET stok = ? WHERE kode_barang = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, stokBaru);
            ps.setString(2, kode);

            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Stok berhasil diupdate!");
            else System.out.println("Kode barang tidak ditemukan.");

        } catch (Exception e) {
            System.out.println("Error Update: " + e.getMessage());
        }
    }

    // DELETE (Poin h: CRUD)
    @Override
    public void hapusBarang() {
        try {
            System.out.print("Masukkan Kode Barang yang akan dihapus: ");
            String kode = input.nextLine();

            String sql = "DELETE FROM produk WHERE kode_barang = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kode);

            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Barang berhasil dihapus!");
            else System.out.println("Kode barang tidak ditemukan.");

        } catch (Exception e) {
            System.out.println("Error Delete: " + e.getMessage());
        }
    }
}