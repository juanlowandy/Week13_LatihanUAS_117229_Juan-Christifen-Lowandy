package LatihanUAS_juan_117229;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {

 private static final String ITEMS_FILE = "Items.txt";
 private static final String REPORT_FILE = "Report.txt";

 private Scanner scanner;
 private List<Item> items;
 private List<Invoice> invoices;
 private Random random;

 private Set<String> flashSaleDates;

 public Main() {
     scanner = new Scanner(System.in);
     items = new ArrayList<>();
     invoices = new ArrayList<>();
     random = new Random();

     flashSaleDates = new HashSet<>();
     flashSaleDates.add("5-5");   
     flashSaleDates.add("11-11"); 

     loadItemsFromFile();
     if (items.isEmpty()) seedItems();
 }

 public static void main(String[] args) {
     Main app = new Main();
     app.runMenu();
 }

 private void runMenu() {
     while (true) {
         printMenu();
         int pilihan = readIntSafe("Pilih menu: ");
         try {
             switch (pilihan) {
                 case 1: printAllItems(); break;
                 case 2: addItem(); break;
                 case 3: editItem(); break;
                 case 4: deleteItem(); break;
                 case 5: searchItemMenu(); break;
                 case 6: buyItem(); break;
                 case 7: printInvoices(); break;
                 case 8: saveItemsToFile(); break;
                 case 9: saveReportToFile(); break;
                 case 0:
                     System.out.println("Keluar. Menyimpan perubahan...");
                     saveItemsToFile();
                     saveReportToFile();
                     return;
                 default:
                     System.out.println("Pilihan tidak dikenal.");
             }
         } catch (Exception ex) {
             System.out.println("Terjadi error: " + ex.getMessage());
         }
         System.out.println("\nTekan Enter untuk melanjutkan...");
         scanner.nextLine();
     }
 }

 private void printMenu() {
     System.out.println("=== Program Kasir Festival Drama ===");
     System.out.println("1. Lihat semua barang");
     System.out.println("2. Tambah barang");
     System.out.println("3. Edit barang");
     System.out.println("4. Hapus barang");
     System.out.println("5. Pencarian barang");
     System.out.println("6. Transaksi pembelian");
     System.out.println("7. Lihat faktur / invoice");
     System.out.println("8. Simpan Items ke file (Items.txt)");
     System.out.println("9. Simpan Report penjualan (Report.txt)");
     System.out.println("0. Keluar");
 }

 private void printAllItems() {
     if (items.isEmpty()) {
         System.out.println("Belum ada barang terdaftar.");
         return;
     }
     System.out.println("Daftar Barang:");
     for (Item it : items) {
         System.out.println(it.printDetails());
     }
 }

 private void addItem() {
     System.out.println("Tambah Barang:");
     System.out.println("Pilih kategori: 1) Merchandise  2) Recording  3) Ticket");
     int k = readIntSafe("Kategori: ");
     int id = nextId();
     String name = readLine("Nama barang: ");
     double price = readDoubleSafe("Harga (numeric): ");
     int stock = readIntSafe("Stok awal: ");

     if (k == 1) {
         String type = readLine("Type merchandise (contoh: Kaos, Poster): ");
         Merchandise m = new Merchandise(id, name, price, stock, type);
         items.add(m);
     } else if (k == 2) {
         int dur = readIntSafe("Durasi (menit): ");
         Recording r = new Recording(id, name, price, stock, dur);
         items.add(r);
     } else if (k == 3) {
         String sdate = readLine("Valid until (YYYY-MM-DD): ");
         LocalDate d;
         try { d = LocalDate.parse(sdate); }
         catch (Exception ex) { System.out.println("Format tanggal salah, gunakan sekarang sebagai default."); d = LocalDate.now(); }
         Ticket t = new Ticket(id, name, price, stock, d);
         items.add(t);
     } else {
         System.out.println("Kategori tidak valid.");
         return;
     }
     System.out.println("Barang berhasil ditambahkan dengan ID " + id);
 }

 private void editItem() {
     int id = readIntSafe("Masukkan ID barang yang ingin diedit: ");
     Item it = findItemById(id);
     if (it == null) { System.out.println("Barang tidak ditemukan."); return; }

     System.out.println("Edit " + it.printDetails());
     String newName = readLine("Nama baru (kosongkan untuk tidak merubah): ");
     if (!newName.isBlank()) it.setName(newName);
     String sp = readLine("Harga baru (kosongkan untuk tidak merubah): ");
     if (!sp.isBlank()) {
         try { it.setPrice(Double.parseDouble(sp)); } catch (NumberFormatException e) { System.out.println("Harga tidak valid."); }
     }
     String ss = readLine("Stok baru (kosongkan untuk tidak merubah): ");
     if (!ss.isBlank()) {
         try { it.setStock(Integer.parseInt(ss)); } catch (NumberFormatException e) { System.out.println("Stok tidak valid."); }
     }
     String sc = readLine("Kategori baru (kosongkan untuk tidak merubah): ");
     if (!sc.isBlank()) it.setCategory(sc);

     if (it instanceof Merchandise) {
         Merchandise m = (Merchandise) it;
         String t = readLine("Type merchandise (kosongkan untuk tidak merubah): ");
         if (!t.isBlank()) m.setType(t);
     } else if (it instanceof Recording) {
         Recording r = (Recording) it;
         String dstr = readLine("Durasi menit (kosongkan untuk tidak merubah): ");
         if (!dstr.isBlank()) {
             try { r.setDurationInMinutes(Integer.parseInt(dstr)); } catch (NumberFormatException e) { System.out.println("Durasi tidak valid."); }
         }
     } else if (it instanceof Ticket) {
         Ticket tt = (Ticket) it;
         String ds = readLine("Valid until (YYYY-MM-DD) (kosongkan tdk merubah): ");
         if (!ds.isBlank()) {
             try { tt.setValidUntil(LocalDate.parse(ds)); } catch (Exception e) { System.out.println("Format tanggal salah."); }
         }
     }

     System.out.println("Edit selesai. Data sekarang: " + it.printDetails());
 }

 private void deleteItem() {
     int id = readIntSafe("Masukkan ID barang yang ingin dihapus: ");
     Item it = findItemById(id);
     if (it == null) { System.out.println("Barang tidak ditemukan."); return; }
     items.remove(it);
     System.out.println("Barang ID " + id + " berhasil dihapus.");
 }

 private void searchItemMenu() {
     System.out.println("Pencarian: 1) Nama  2) Kategori");
     int s = readIntSafe("Pilih: ");
     if (s == 1) {
         String kw = readLine("Masukkan kata kunci nama: ").toLowerCase();
         List<Item> res = searchByName(kw);
         if (res.isEmpty()) System.out.println("Tidak ditemukan.");
         else res.forEach(i -> System.out.println(i.printDetails()));
     } else if (s == 2) {
         String cat = readLine("Masukkan kategori: ").toLowerCase();
         List<Item> res = searchByCategory(cat);
         if (res.isEmpty()) System.out.println("Tidak ditemukan.");
         else res.forEach(i -> System.out.println(i.printDetails()));
     } else System.out.println("Pilihan tidak valid.");
 }

 private void buyItem() {
     if (items.isEmpty()) { System.out.println("Tidak ada barang."); return; }

     System.out.println("Transaksi Pembelian (ketik 0 untuk selesai memilih)");
     Map<Integer, Integer> cart = new LinkedHashMap<>(); // id -> qty
     while (true) {
         printAllItems();
         int id = readIntSafe("Masukkan ID barang (0 selesai): ");
         if (id == 0) break;
         Item it = findItemById(id);
         if (it == null) { System.out.println("ID tidak ditemukan."); continue; }
         int qty = readIntSafe("Jumlah: ");
         if (qty <= 0) { System.out.println("Jumlah harus > 0"); continue; }
         if (qty > it.getStock()) { System.out.println("Stok tidak mencukupi. Tersedia: " + it.getStock()); continue; }

         cart.put(id, cart.getOrDefault(id, 0) + qty);
         System.out.println("Ditambahkan ke keranjang: " + it.getName() + " x" + qty);
     }

     if (cart.isEmpty()) { System.out.println("Tidak ada pembelian."); return; }

     double flashPercent = getTodayFlashSalePercent();
     if (flashPercent > 0) {
         System.out.printf("FLASH SALE! Diskon tambahan %.2f%% berlaku hari ini!\n", flashPercent * 100.0);
     }

     double grandTotal = 0;
     List<Invoice> created = new ArrayList<>();
     for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
         Item it = findItemById(e.getKey());
         int qty = e.getValue();

         double base = it.getPrice() * qty;
         double itemDiscountRate = it.countDiscount(qty); 
         double afterItemDiscount = base * (1.0 - itemDiscountRate);
         double afterFlash = afterItemDiscount * (1.0 - flashPercent);
         double finalAmount = round2(afterFlash);

         it.minusStock(qty);

         Invoice inv = new Invoice(it, qty, finalAmount);
         invoices.add(inv);
         created.add(inv);
         grandTotal += finalAmount;
     }
     grandTotal = round2(grandTotal);

     System.out.println("Transaksi selesai. Rincian:");
     created.forEach(i -> System.out.println(i.printDetails()));
     System.out.printf("Total dibayar: Rp %.2f\n", grandTotal);
 }

 private void saveItemsToFile() {
     try (PrintWriter pw = new PrintWriter(new FileWriter(ITEMS_FILE))) {
         for (Item it : items) {
             String cls = it.getClass().getSimpleName();
             String extra = "";
             if (it instanceof Merchandise) extra = ((Merchandise) it).getType();
             else if (it instanceof Recording) extra = String.valueOf(((Recording) it).getDurationInMinutes());
             else if (it instanceof Ticket) extra = ((Ticket) it).getValidUntil().toString();
             String line = String.join("|",
                     cls,
                     String.valueOf(it.getId()),
                     escape(it.getName()),
                     String.valueOf(it.getPrice()),
                     String.valueOf(it.getStock()),
                     escape(it.getCategory()),
                     escape(extra)
             );
             pw.println(line);
         }
         System.out.println("Items berhasil disimpan ke " + ITEMS_FILE);
     } catch (IOException e) {
         System.out.println("Gagal menyimpan items: " + e.getMessage());
     }
 }

 private void loadItemsFromFile() {
     items.clear();
     File f = new File(ITEMS_FILE);
     if (!f.exists()) return;
     try (BufferedReader br = new BufferedReader(new FileReader(f))) {
         String line;
         while ((line = br.readLine()) != null) {
             if (line.isBlank()) continue;
             String[] part = splitPreserve(line, '|', 7);
             String cls = part[0];
             int id = Integer.parseInt(part[1]);
             String name = unescape(part[2]);
             double price = Double.parseDouble(part[3]);
             int stock = Integer.parseInt(part[4]);
             String category = unescape(part[5]);
             String extra = unescape(part[6]);

             if (cls.equals("Merchandise")) {
                 Merchandise m = new Merchandise(id, name, price, stock, extra);
                 items.add(m);
             } else if (cls.equals("Recording")) {
                 int dur = 0;
                 try { dur = Integer.parseInt(extra); } catch (Exception ex) {}
                 Recording r = new Recording(id, name, price, stock, dur);
                 items.add(r);
             } else if (cls.equals("Ticket")) {
                 LocalDate d = LocalDate.now();
                 try { d = LocalDate.parse(extra); } catch (Exception ex) {}
                 Ticket t = new Ticket(id, name, price, stock, d);
                 items.add(t);
             } else {
                 Merchandise m = new Merchandise(id, name, price, stock, "");
                 items.add(m);
             }
         }
         System.out.println("Items berhasil diload dari " + ITEMS_FILE);
     } catch (Exception e) {
         System.out.println("Gagal load items: " + e.getMessage());
     }
 }

 private void saveReportToFile() {
     try (PrintWriter pw = new PrintWriter(new FileWriter(REPORT_FILE))) {
         pw.println("Laporan Penjualan - " + LocalDate.now());
         pw.println("========================================");
         if (invoices.isEmpty()) {
             pw.println("Belum ada transaksi.");
         } else {
             double totalRevenue = 0;
             Map<String, Integer> qtyPerCategory = new HashMap<>();
             Map<String, Double> revenuePerCategory = new HashMap<>();

             for (Invoice inv : invoices) {
                 pw.println(inv.printDetails());
                 totalRevenue += inv.getTotalAmount();

                 String cat = inv.getItem().getCategory();
                 qtyPerCategory.put(cat, qtyPerCategory.getOrDefault(cat, 0) + inv.getQuantity());
                 revenuePerCategory.put(cat,
                         revenuePerCategory.getOrDefault(cat, 0.0) + inv.getTotalAmount());
             }

             pw.println("----------------------------------------");
             pw.printf("Total Pendapatan: Rp %.2f\n", round2(totalRevenue));
             pw.println("Jumlah barang terjual per kategori:");
             for (String cat : qtyPerCategory.keySet()) {
                 pw.printf(" - %s : %d item, Pendapatan: Rp %.2f\n",
                         cat,
                         qtyPerCategory.get(cat),
                         round2(revenuePerCategory.getOrDefault(cat, 0.0)));
             }
         }
         System.out.println("Report berhasil disimpan ke " + REPORT_FILE);
     } catch (IOException e) {
         System.out.println("Gagal menyimpan report: " + e.getMessage());
     }
 }

 private int nextId() {
     int max = 0;
     for (Item it : items) if (it.getId() > max) max = it.getId();
     return max + 1;
 }

 private Item findItemById(int id) {
     for (Item it : items) if (it.getId() == id) return it;
     return null;
 }

 private List<Item> searchByName(String keyword) {
     List<Item> res = new ArrayList<>();
     for (Item it : items) if (it.getName().toLowerCase().contains(keyword.toLowerCase())) res.add(it);
     return res;
 }

 private List<Item> searchByCategory(String category) {
     List<Item> res = new ArrayList<>();
     for (Item it : items) if (it.getCategory().toLowerCase().contains(category.toLowerCase())) res.add(it);
     return res;
 }

 private double getTodayFlashSalePercent() {
     LocalDate now = LocalDate.now();
     String key = now.getDayOfMonth() + "-" + now.getMonthValue();
     if (flashSaleDates.contains(key)) {
         int pct = 5 + random.nextInt(26); // 5..30
         return pct / 100.0;
     }
     return 0.0;
 }

 private void seedItems() {
     items.add(new Merchandise(1, "Kaos Festival", 120000, 30, "Kaos"));
     items.add(new Merchandise(2, "Poster Drama", 25000, 50, "Poster"));
     items.add(new Recording(3, "Rekaman Pertunjukan - Act I", 50000, 10, 90));
     items.add(new Ticket(4, "Tiket VIP Malam Pertunjukan", 350000, 20, LocalDate.now().plusMonths(3)));
     items.add(new Ticket(5, "Tiket Reguler", 80000, 100, LocalDate.now().plusMonths(3)));
 }

 private void printInvoices() {
     if (invoices.isEmpty()) {
         System.out.println("Belum ada invoice.");
         return;
     }
     System.out.println("Daftar Invoice:");
     for (Invoice inv : invoices) {
         System.out.println(inv.printDetails());
     }
 }

 private String readLine(String prompt) {
     System.out.print(prompt);
     return scanner.nextLine().trim();
 }

 private int readIntSafe(String prompt) {
     while (true) {
         System.out.print(prompt);
         String s = scanner.nextLine().trim();
         try {
             return Integer.parseInt(s);
         } catch (NumberFormatException e) {
             System.out.println("Masukkan angka yang valid.");
         }
     }
 }

 private double readDoubleSafe(String prompt) {
     while (true) {
         System.out.print(prompt);
         String s = scanner.nextLine().trim();
         try {
             return Double.parseDouble(s);
         } catch (NumberFormatException e) {
             System.out.println("Masukkan angka yang valid.");
         }
     }
 }

 private static double round2(double x) {
     return Math.round(x * 100.0) / 100.0;
 }

 private static String escape(String s) {
     return s.replace("|", "/PIPE/").replace("\n", " ");
 }

 private static String unescape(String s) {
     return s.replace("/PIPE/", "|");
 }

 private static String[] splitPreserve(String s, char sep, int expectedParts) {
     String[] out = new String[expectedParts];
     Arrays.fill(out, "");
     int idx = 0;
     StringBuilder cur = new StringBuilder();
     for (int i = 0; i < s.length(); i++) {
         char c = s.charAt(i);
         if (c == sep && idx < expectedParts - 1) {
             out[idx++] = cur.toString();
             cur.setLength(0);
         } else {
             cur.append(c);
         }
     }
     if (idx < expectedParts) out[idx++] = cur.toString();
     for (int j = idx; j < expectedParts; j++) out[j] = "";
     return out;
 }
}
