/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java 
 */
package org.itenas.oop.tubes.jdbc.app;

import org.itenas.oop.tubes.jdbc.model.Menu;
import org.itenas.oop.tubes.jdbc.model.Order;
import org.itenas.oop.tubes.jdbc.model.CartItem;

import org.itenas.oop.tubes.jdbc.utils.KitchenService;
import org.itenas.oop.tubes.jdbc.utils.PaymentService;
import org.itenas.oop.tubes.jdbc.utils.ReceiptService;
import org.itenas.oop.tubes.jdbc.utils.MenuService;
import org.itenas.oop.tubes.jdbc.utils.CashPayment;
import org.itenas.oop.tubes.jdbc.utils.QrisPayment;
import org.itenas.oop.tubes.jdbc.utils.CartService;
import org.itenas.oop.tubes.jdbc.repository.OrderRepository;
import org.itenas.oop.tubes.jdbc.repository.MenuController;

import java.util.List;
import java.util.Scanner;

public class MainApp {
    
    private static Order currentOrder = null;
    private static CartService currentCart = null;
    private static OrderRepository orderRepo = new OrderRepository();
    
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        
        System.out.println("\n==================================================");
        System.out.println("               SELAMAT DATANG DI");
        System.out.println("             SABANA FRIED CHICKEN");
        System.out.println("===================================================");
        System.out.println("     Restoran Ayam Goreng Terlezat di Kota!");
        System.out.println();
        System.out.println("                 CARA MEMESAN:");
        System.out.println("          1. Pilih 'Mulai Pemesanan'");
        System.out.println("          2. Tentukan jenis pesanan");
        System.out.println("          3. Pilih menu favorit Anda");
        System.out.println("          4. Bayar dan tunggu pesanan");
        System.out.println();
        System.out.println("===================================================");
        System.out.println("             >>> MULAI PEMESANAN <<<");
        System.out.print("===================================================");
        input.nextLine();
    
        System.out.println("\n========================================");
        System.out.println("     SABANA FRIED CHICKEN");
        System.out.println("========================================");
        
        // Test koneksi database
        testDatabaseConnection();
        
        while (true) {
            System.out.println("\n========================================");
            System.out.println("              MENU UTAMA");
            System.out.println("========================================");
            System.out.println("1. Buat Pesanan Baru (Customer)");
            System.out.println("2. Kelola Pesanan Saya (CRUD)");
            System.out.println("3. Staff Dapur - Lihat Pesanan");
            System.out.println("4. Admin - Kelola Menu");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");
            
            int mainChoice;
            try {
                mainChoice = input.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                input.nextLine(); // clear buffer
                continue;
            }
            
            switch (mainChoice) {
                case 1 -> createNewOrder();  // CREATE
                case 2 -> customerCRUDMenu(); // READ, UPDATE, DELETE
                case 3 -> kitchenStaffMenu(); // Untuk staf dapur
                case 4 -> adminMenu(); // Untuk admin (tambah menu dll)
                case 0 -> {
                    System.out.println("Terima kasih! Sampai jumpa.");
                    input.close();
                    return;
                }
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
    }
    
    // ============================================
    // A. CREATE - BUAT PESANAN BARU
    // ============================================
    private static void createNewOrder() {
        Scanner input = new Scanner(System.in);
        MenuService menuService = new MenuService();
        CartService cartService = new CartService();

        System.out.println("\n" + "=".repeat(50));
        System.out.println("         BUAT PESANAN BARU");
        System.out.println("=".repeat(50));
        
        // STEP 1: Jenis Pesanan
        System.out.print("Jenis Pesanan (1. Dine In | 2. Take Away): ");
        int jenisPesanan;
        try {
            jenisPesanan = input.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            input.nextLine(); // clear buffer
            return;
        }
        
        while (jenisPesanan != 1 && jenisPesanan != 2) {
            System.out.print("Masukkan 1 atau 2: ");
            try {
                jenisPesanan = input.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                input.nextLine(); // clear buffer
                return;
            }
        }
        
        Order order = new Order(jenisPesanan == 1 ? "Dine In" : "Take Away");
        currentOrder = order;
        currentCart = cartService;
        
        System.out.println("Dipilih: " + order.getOrderType());

        // STEP 2: Pilih Menu
        boolean pesan = true;
        int totalItems = 0;

        while (pesan) {
            menuService.showCategories();
            System.out.print("Pilih kategori (0 untuk selesai): ");
            int kategoriPilihan;
            try {
                kategoriPilihan = input.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                input.nextLine(); // clear buffer
                continue;
            }

            if (kategoriPilihan == 0) {
                if (totalItems == 0) {
                    System.out.print("Belum ada item. Yakin keluar? (y/n): ");
                    String confirm = input.next();
                    if (!confirm.equalsIgnoreCase("y")) {
                        continue;
                    }
                }
                break;
            }

            String kategori = menuService.getCategoryByChoice(kategoriPilihan);
            if (kategori == null || kategori.isEmpty()) {
                System.out.println("Kategori tidak valid!");
                continue;
            }
            
            if (kategori.equals("Lanjut ke Keranjang")) {
                break;
            }

            List<Menu> menus = menuService.showMenuByCategory(kategori);

            if (menus.isEmpty()) {
                System.out.println("Tidak ada menu dalam kategori ini.");
                continue;
            }

            System.out.print("Pilih menu (nomor, 0 untuk kembali): ");
            int pilihMenu;
            try {
                pilihMenu = input.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                input.nextLine(); // clear buffer
                continue;
            }

            if (pilihMenu == 0) {
                continue;
            }

            if (pilihMenu < 1 || pilihMenu > menus.size()) {
                System.out.println("Menu tidak valid!");
                continue;
            }

            Menu selectedMenu = menus.get(pilihMenu - 1);
            System.out.print("Jumlah " + selectedMenu.getName() + ": ");
            int qty;
            try {
                qty = input.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                input.nextLine(); // clear buffer
                continue;
            }

            if (qty <= 0) {
                System.out.println("Jumlah harus > 0!");
                continue;
            }

            cartService.addItem(selectedMenu, qty);
            totalItems += qty;

            System.out.println(" " + selectedMenu.getName() + " x" + qty + " ditambahkan!");
            System.out.println("   Subtotal: Rp" + (selectedMenu.getPrice() * qty));
        }

        if (totalItems == 0) {
            System.out.println("Pemesanan dibatalkan.");
            currentOrder = null;
            currentCart = null;
            return;
        }

        // STEP 3: Konfirmasi
        System.out.println("\n" + "=".repeat(50));
        System.out.println("        KONFIRMASI PESANAN");
        System.out.println("=".repeat(50));
        
        cartService.displayCart();
        
        int totalBayar = cartService.calculateTotal();
        order.setTotal(totalBayar);

        System.out.print("\nLanjutkan ke pembayaran? (y/n): ");
        String lanjut = input.next();
        
        if (!lanjut.equalsIgnoreCase("y")) {
            System.out.println("Pemesanan dibatalkan.");
            currentOrder = null;
            currentCart = null;
            return;
        }

        // STEP 4: Pembayaran
        System.out.println("\n=== PEMBAYARAN ===");
        System.out.print("Metode Pembayaran (1. QRIS | 2. Tunai): ");
        int metodeBayar;
        try {
            metodeBayar = input.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            input.nextLine(); // clear buffer
            return;
        }
        
        while (metodeBayar != 1 && metodeBayar != 2) {
            System.out.print("Masukkan 1 atau 2: ");
            try {
                metodeBayar = input.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                input.nextLine(); // clear buffer
                return;
            }
        }

        PaymentService paymentService = (metodeBayar == 1) ? new QrisPayment() : new CashPayment();
        String paymentMethod = (metodeBayar == 1) ? "QRIS" : "Tunai";

        System.out.println("\nMemproses pembayaran " + paymentMethod + "...");
        
        if (paymentService.processPayment(totalBayar)) {
            // STEP 5: Simpan ke Database
            order.generateQueueNumber();
            
            boolean saved = orderRepo.saveOrder(order, cartService.getCartItems(), paymentMethod);
            
            if (saved) {
                System.out.println("\nPESANAN BERHASIL DIBUAT!");
                System.out.println("" + "-".repeat(50));
                
                // Dapatkan ID order terbaru dari database
                int lastOrderId = getLastOrderIdFromDB();
                if (lastOrderId > 0) {
                    System.out.println("ID Pesanan Anda: " + lastOrderId);
                }
                
                System.out.println("Nomor Antrian: " + order.getQueueNumber());
                
                // STEP 6: Kirim notifikasi ke Dapur
                sendToKitchen(order, cartService);
                
                // STEP 7: Cetak Struk
                ReceiptService.printReceipt(order, cartService);
                
                System.out.println("\n" + "=".repeat(50));
                System.out.println("      PESANAN BERHASIL DIPROSES!");
                System.out.println("=".repeat(50));
                System.out.println("Estimasi: 15-20 menit");
                
                if (order.getOrderType().equals("Dine In")) {
                    System.out.println("Silakan tunggu di area makan");
                } else {
                    System.out.println("Silakan tunggu di counter take away");
                }
                
            } else {
                System.out.println("\nGAGAL menyimpan pesanan ke database!");
                System.out.println("Periksa koneksi database dan pastikan semua tabel ada.");
            }
            
        } else {
            System.out.println("\nPEMBAYARAN GAGAL!");
            System.out.println("Silakan coba lagi atau hubungi staff.");
        }
        
        // Reset
        currentOrder = null;
        currentCart = null;
    }
    
    // ============================================
    // A.2 READ - LIHAT PESANAN
    // ============================================
    private static void viewAllOrders() {
        System.out.println("\n=== SEMUA PESANAN SAYA ===");
        List<Order> orders = orderRepo.getAllOrders();
        
        if (orders.isEmpty()) {
            System.out.println("Belum ada pesanan.");
            return;
        }
        
        System.out.println("=".repeat(70));
        System.out.printf("| %-4s | %-12s | %-12s | %-15s | %-12s |\n", 
            "ID", "Antrian", "Tipe", "Total", "Status");
        System.out.println("=".repeat(70));
        
        for (Order order : orders) {
            String status = orderRepo.getOrderStatus(order.getId());
            System.out.printf("| %-4d | %-12d | %-12s | Rp%-13d | %-12s |\n",
                order.getId(),
                order.getQueueNumber(),
                order.getOrderType(),
                order.getTotal(),
                status != null ? status : "Pending"
            );
        }
        System.out.println("-".repeat(70));
        System.out.println("Total: " + orders.size() + " pesanan");
    }
    
    private static void viewOrderDetails() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("\nMasukkan ID Pesanan: ");
        int orderId;
        try {
            orderId = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (!orderRepo.orderExists(orderId)) {
            System.out.println("Pesanan dengan ID " + orderId + " tidak ditemukan.");
            return;
        }
        
        // Tampilkan detail order
        System.out.println("\n=== DETAIL PESANAN #" + orderId + " ===");
        
        // Ambil info order
        Order order = orderRepo.getOrderById(orderId);
        if (order != null) {
            System.out.println("Nomor Antrian: " + order.getQueueNumber());
            System.out.println("Tipe Pesanan : " + order.getOrderType());
            System.out.println("Total Bayar  : Rp" + order.getTotal());
            System.out.println("Status       : " + order.getStatus());
        }
        
        // Tampilkan items
        System.out.println("\n--- ITEMS PESANAN ---");
        List<String[]> items = orderRepo.getOrderItems(orderId);
        if (items.isEmpty()) {
            System.out.println("Tidak ada items.");
        } else {
            int itemNo = 1;
            int totalItems = 0;
            int totalPrice = 0;
            for (String[] item : items) {
                String menuName = item[0];
                int quantity = Integer.parseInt(item[1]);
                int price = Integer.parseInt(item[2]);
                int subtotal = quantity * price;
                
                System.out.printf("%2d. %-35s x%-3d @Rp%-7d = Rp%-8d\n",
                    itemNo++, menuName, quantity, price, subtotal);
                totalItems += quantity;
                totalPrice += subtotal;
            }
            System.out.println("Total items: " + totalItems + " pcs");
            System.out.println("Total harga: Rp" + totalPrice);
        }
        
        // Tampilkan pembayaran
        System.out.println("\n--- PEMBAYARAN ---");
        String[] payment = orderRepo.getPaymentInfo(orderId);
        if (payment != null) {
            System.out.println("Metode Bayar : " + payment[0]);
            System.out.println("Jumlah Bayar : Rp" + payment[1]);
            if (payment.length > 2 && payment[2] != null && !payment[2].isEmpty()) {
                System.out.println("Waktu Bayar  : " + payment[2]);
            }
        } else {
            System.out.println("Data pembayaran tidak ditemukan.");
        }
    }
    
    // ============================================
    // A.3 UPDATE - UPDATE PESANAN
    // ============================================
    private static void updateItemQuantity() {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("\n=== UPDATE JUMLAH ITEM ===");
        System.out.print("Masukkan ID Pesanan: ");
        int orderId;
        try {
            orderId = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (!orderRepo.orderExists(orderId)) {
            System.out.println("Pesanan tidak ditemukan!");
            return;
        }
        
        // Tampilkan items dulu
        System.out.println("\nItems dalam pesanan #" + orderId + ":");
        List<String[]> items = orderRepo.getOrderItems(orderId);
        if (items.isEmpty()) {
            System.out.println("Tidak ada items dalam pesanan ini.");
            return;
        }
        
        for (int i = 0; i < items.size(); i++) {
            String[] item = items.get(i);
            System.out.printf("%d. %s (x%d)\n", i+1, item[0], Integer.parseInt(item[1]));
        }
        
        System.out.print("\nPilih nomor item yang akan diupdate: ");
        int itemChoice;
        try {
            itemChoice = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        scanner.nextLine(); // clear buffer
        
        if (itemChoice < 1 || itemChoice > items.size()) {
            System.out.println("Pilihan item tidak valid!");
            return;
        }
        
        String menuName = items.get(itemChoice - 1)[0];
        
        System.out.print("Masukkan jumlah baru untuk '" + menuName + "': ");
        int newQuantity;
        try {
            newQuantity = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (newQuantity < 0) {
            System.out.println("Jumlah tidak boleh negatif!");
            return;
        }
        
        if (newQuantity == 0) {
            System.out.print("Yakin hapus item ini dari pesanan? (y/n): ");
            String confirm = scanner.next();
            if (confirm.equalsIgnoreCase("y")) {
                if (orderRepo.updateItemQuantity(orderId, menuName, 0)) {
                    System.out.println("Item berhasil dihapus dari pesanan!");
                } else {
                    System.out.println("Gagal menghapus item.");
                }
            }
            return;
        }
        
        if (orderRepo.updateItemQuantity(orderId, menuName, newQuantity)) {
            System.out.println("Jumlah '" + menuName + "' berhasil diupdate menjadi " + newQuantity);
        } else {
            System.out.println("Gagal update jumlah.");
        }
    }
    
    private static void updatePaymentMethod() {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("\n=== UPDATE METODE PEMBAYARAN ===");
        System.out.print("Masukkan ID Pesanan: ");
        int orderId;
        try {
            orderId = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (!orderRepo.orderExists(orderId)) {
            System.out.println("Pesanan tidak ditemukan!");
            return;
        }
        
        System.out.println("\nPilih metode pembayaran baru:");
        System.out.println("1. QRIS");
        System.out.println("2. Tunai");
        System.out.print("Pilihan (1-2): ");
        int choice;
        try {
            choice = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        String newMethod;
        if (choice == 1) {
            newMethod = "QRIS";
        } else if (choice == 2) {
            newMethod = "Tunai";
        } else {
            System.out.println("Pilihan tidak valid!");
            return;
        }
        
        if (orderRepo.updatePaymentMethod(orderId, newMethod)) {
            System.out.println("Metode pembayaran berhasil diupdate ke: " + newMethod);
        } else {
            System.out.println("Gagal update metode pembayaran.");
        }
    }
    
    private static void updateOrderType() {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("\n=== UPDATE JENIS PESANAN ===");
        System.out.print("Masukkan ID Pesanan: ");
        int orderId;
        try {
            orderId = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (!orderRepo.orderExists(orderId)) {
            System.out.println("Pesanan tidak ditemukan!");
            return;
        }
        
        System.out.println("\nPilih jenis pesanan baru:");
        System.out.println("1. Dine In (Makan di Tempat)");
        System.out.println("2. Take Away (Bawa Pulang)");
        System.out.print("Pilihan: ");
        int choice;
        try {
            choice = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        String newType = (choice == 1) ? "Dine In" : "Take Away";
        
        if (orderRepo.updateOrderType(orderId, newType)) {
            System.out.println("Jenis pesanan berhasil diupdate ke: " + newType);
            
            // Kirim notifikasi ke dapur
            Order order = getOrderById(orderId);
            if (order != null) {
                order.setOrderType(newType);
                KitchenService.sendToKitchen(order);
            }
        } else {
            System.out.println("Gagal update jenis pesanan.");
        }
    }
    
    // ============================================
    // A.4 DELETE - HAPUS/BATALKAN PESANAN
    // ============================================
    private static void deleteItem() {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("\n=== HAPUS ITEM DARI PESANAN ===");
        System.out.print("Masukkan ID Pesanan: ");
        int orderId;
        try {
            orderId = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (!orderRepo.orderExists(orderId)) {
            System.out.println("Pesanan tidak ditemukan!");
            return;
        }
        
        // Tampilkan items
        System.out.println("\nItems dalam pesanan:");
        List<String[]> items = orderRepo.getOrderItems(orderId);
        if (items.isEmpty()) {
            System.out.println("Tidak ada items dalam pesanan ini.");
            return;
        }
        
        for (int i = 0; i < items.size(); i++) {
            String[] item = items.get(i);
            System.out.printf("%d. %s\n", i+1, item[0]);
        }
        
        System.out.print("\nPilih nomor item yang akan dihapus: ");
        int itemChoice;
        try {
            itemChoice = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        scanner.nextLine(); // clear buffer
        
        if (itemChoice < 1 || itemChoice > items.size()) {
            System.out.println("Pilihan item tidak valid!");
            return;
        }
        
        String menuName = items.get(itemChoice - 1)[0];
        
        System.out.print("Yakin hapus '" + menuName + "' dari pesanan? (y/n): ");
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("y")) {
            if (orderRepo.updateItemQuantity(orderId, menuName, 0)) {
                System.out.println("Item berhasil dihapus!");
            } else {
                System.out.println("Gagal menghapus item.");
            }
        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }
    
    private static void cancelOrder() {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("\n=== BATALKAN PESANAN ===");
        System.out.print("Masukkan ID Pesanan yang akan dibatalkan: ");
        int orderId;
        try {
            orderId = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (!orderRepo.orderExists(orderId)) {
            System.out.println("Pesanan tidak ditemukan!");
            return;
        }
        
        // Tampilkan detail dulu
        viewOrderDetailsById(orderId);
        
        System.out.println("\nPERHATIAN: Pesanan yang sudah dibayar tidak bisa dibatalkan!");
        System.out.print("Yakin batalkan pesanan #" + orderId + "? (y/n): ");
        scanner.nextLine(); // clear buffer
        String confirm = scanner.nextLine();
        
        if (confirm.equalsIgnoreCase("y")) {
            if (orderRepo.deleteOrder(orderId)) {
                System.out.println("Pesanan berhasil dibatalkan!");
            } else {
                System.out.println("Gagal membatalkan pesanan. Mungkin sudah diproses.");
            }
        } else {
            System.out.println("Pembatalan dibatalkan.");
        }
    }
    
    // ============================================
    // B. STAFF DAPUR - NOTIFIKASI PESANAN
    // ============================================
    private static void kitchenStaffMenu() {
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n=== MENU STAFF DAPUR ===");
            System.out.println("1. Lihat Pesanan Baru");
            System.out.println("2. Lihat Detail Pesanan");
            System.out.println("3. Tandai Pesanan Selesai");
            System.out.println("4. Lihat Semua Pesanan Aktif");
            System.out.println("0. Kembali");
            System.out.print("Pilih menu: ");
            
            int choice;
            try {
                choice = scanner.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                scanner.nextLine(); // clear buffer
                continue;
            }
            
            switch (choice) {
                case 1 -> viewNewOrders();
                case 2 -> viewKitchenOrderDetails();
                case 3 -> markOrderAsDone();
                case 4 -> viewAllActiveOrders();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
    }
    
    private static void viewNewOrders() {
        System.out.println("\n=== PESANAN BARU MASUK ===");
        List<Order> orders = orderRepo.getAllOrders();
        
        if (orders.isEmpty()) {
            System.out.println("Belum ada pesanan.");
            return;
        }
        
        // Tampilkan 5 pesanan terbaru
        int count = Math.min(5, orders.size());
        System.out.println("Menampilkan " + count + " pesanan terbaru:");
        System.out.println("=".repeat(60));
        
        for (int i = 0; i < count; i++) {
            Order order = orders.get(i);
            System.out.println("   PESANAN #" + order.getId());
            System.out.println("   Antrian   : " + order.getQueueNumber());
            System.out.println("   Tipe      : " + order.getOrderType());
            System.out.println("   Total     : Rp" + order.getTotal());
            System.out.println("   Items     : " + orderRepo.getTotalItems(order.getId()) + " pcs");
            System.out.println("   Status    : " + orderRepo.getOrderStatus(order.getId()));
            System.out.println("-".repeat(60));
        }
    }
    
    private static void viewKitchenOrderDetails() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("\nMasukkan ID Pesanan: ");
        int orderId;
        try {
            orderId = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (!orderRepo.orderExists(orderId)) {
            System.out.println("Pesanan tidak ditemukan!");
            return;
        }
        
        // Format khusus untuk dapur
        System.out.println("\n" + "=".repeat(50));
        System.out.println("       NOTIFIKASI DAPUR");
        System.out.println("=".repeat(50));
        
        Order order = getOrderById(orderId);
        if (order != null) {
            System.out.println("Kode Booking : " + order.getQueueNumber());
            System.out.println("Tipe Pesanan : " + order.getOrderType());
            System.out.println("Waktu        : " + new java.util.Date());
        }
        
        System.out.println("\n--- ITEMS YANG HARUS DIBUAT ---");
        List<String[]> items = orderRepo.getOrderItems(orderId);
        if (items.isEmpty()) {
            System.out.println("Tidak ada items.");
        } else {
            for (String[] item : items) {
                String menuName = item[0];
                int quantity = Integer.parseInt(item[1]);
                System.out.println("  - " + menuName + " x" + quantity);
            }
        }
        
        System.out.println("=".repeat(50));
        
        // Contoh notifikasi spesifik:
        System.out.println("\nNOTIFIKASI UNTUK DAPUR:");
        for (String[] item : items) {
            String menuName = item[0];
            int quantity = Integer.parseInt(item[1]);
            
            if (menuName.toLowerCase().contains("ayam")) {
                System.out.println("Siapkan " + quantity + " porsi " + menuName);
            } else if (menuName.toLowerCase().contains("nasi")) {
                System.out.println("Siapkan " + quantity + " porsi nasi");
            } else if (menuName.toLowerCase().contains("es teh")) {
                System.out.println("Siapkan " + quantity + " gelas es teh");
            }
        }
    }
    
    private static void markOrderAsDone() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("\nMasukkan ID Pesanan yang sudah selesai: ");
        int orderId;
        try {
            orderId = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        
        if (!orderRepo.orderExists(orderId)) {
            System.out.println("Pesanan tidak ditemukan!");
            return;
        }
        
        System.out.print("Konfirmasi pesanan #" + orderId + " sudah selesai? (y/n): ");
        String confirm = scanner.next();
        
        if (confirm.equalsIgnoreCase("y")) {
            if (orderRepo.markOrderAsDone(orderId)) {
                System.out.println("Pesanan #" + orderId + " ditandai SELESAI!");
                
                // Tampilkan nomor antrian untuk dipanggil
                int queueNumber = orderRepo.getQueueNumberByOrderId(orderId);
                if (queueNumber > 0) {
                    System.out.println("HARAP PANGGIL NOMOR ANTRIAN: " + queueNumber);
                }
            } else {
                System.out.println("Gagal menandai pesanan selesai.");
            }
        }
    }
    
    private static void viewAllActiveOrders() {
        System.out.println("\n=== SEMUA PESANAN AKTIF ===");
        List<Order> orders = orderRepo.getAllOrders();
        
        if (orders.isEmpty()) {
            System.out.println("Belum ada pesanan.");
            return;
        }
        
        int activeCount = 0;
        System.out.println("=".repeat(70));
        
        for (Order order : orders) {
            String status = orderRepo.getOrderStatus(order.getId());
            if (!"SELESAI".equals(status)) {
                activeCount++;
                System.out.println("   Pesanan # " + order.getId());
                System.out.println("   Antrian: " + order.getQueueNumber());
                System.out.println("   Tipe   : " + order.getOrderType());
                System.out.println("   Total  : Rp" + order.getTotal());
                System.out.println("   Status : " + (status != null ? status : "DIPROSES"));
                System.out.println("-".repeat(70));
            }
        }
        
        if (activeCount == 0) {
            System.out.println("Tidak ada pesanan aktif.");
        } else {
            System.out.println("Total pesanan aktif: " + activeCount);
        }
    }
    
    // ============================================
    // MENU UTAMA CRUD CUSTOMER
    // ============================================
    private static void customerCRUDMenu() {
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n=== KELOLA PESANAN SAYA ===");
            System.out.println("1. Lihat Semua Pesanan Saya");
            System.out.println("2. Lihat Detail Pesanan");
            System.out.println("3. Update Jumlah Item");
            System.out.println("4. Update Metode Bayar");
            System.out.println("5. Update Tempat Makan");
            System.out.println("6. Hapus Item dari Pesanan");
            System.out.println("7. Batalkan Pesanan");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.print("Pilih menu: ");
            
            int choice;
            try {
                choice = scanner.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                scanner.nextLine(); // clear buffer
                continue;
            }
            
            switch (choice) {
                case 1 -> // READ: Lihat semua
                    viewAllOrders();
                case 2 -> // READ: Lihat detail
                    viewOrderDetails();
                case 3 -> // UPDATE: Jumlah item
                    updateItemQuantity();
                case 4 -> // UPDATE: Metode bayar
                    updatePaymentMethod();
                case 5 -> // UPDATE: Tempat makan
                    updateOrderType();
                case 6 -> // DELETE: Hapus item
                    deleteItem();
                case 7 -> // DELETE: Batalkan order
                    cancelOrder();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
    }
    
    // ============================================
    // ADMIN MENU (OPSIONAL)
    // ============================================
    private static void adminMenu() {
        Scanner scanner = new Scanner(System.in);
        MenuController menuController = new MenuController();
        
        while (true) {
            System.out.println("\n=== MENU ADMIN ===");
            System.out.println("1. Lihat Semua Menu");
            System.out.println("2. Tambah Menu Baru");
            System.out.println("3. Laporan Penjualan");
            System.out.println("0. Kembali");
            System.out.print("Pilih menu: ");
            
            int choice;
            try {
                choice = scanner.nextInt();
            } catch (Exception e) {
                System.out.println("Input harus angka!");
                scanner.nextLine(); // clear buffer
                continue;
            }
            scanner.nextLine(); // clear buffer
            
            switch (choice) {
                case 1 -> displayAllMenu(menuController);
                case 2 -> addNewMenu(menuController, scanner);
                case 3 -> showSalesReport();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
    }
    
    // ============================================
    // HELPER METHODS
    // ============================================
    private static void testDatabaseConnection() {
        System.out.println("Memeriksa koneksi database...");
        try {
            MenuService menuService = new MenuService();
            menuService.testDatabaseConnection();
        } catch (Exception e) {
            System.out.println("Peringatan: Masalah dengan database");
            System.out.println("   Error: " + e.getMessage());
        }
    }
    
    private static int getLastOrderIdFromDB() {
        List<Order> orders = orderRepo.getAllOrders();
        if (!orders.isEmpty()) {
            // Return ID terbesar (terbaru)
            int maxId = 0;
            for (Order order : orders) {
                if (order.getId() > maxId) {
                    maxId = order.getId();
                }
            }
            return maxId;
        }
        return 0;
    }
    
    private static Order getOrderById(int orderId) {
        return orderRepo.getOrderById(orderId);
    }
    
    private static void viewOrderDetailsById(int orderId) {
        System.out.println("\nDetail Pesanan #" + orderId);
        System.out.println("-".repeat(40));
        
        Order order = getOrderById(orderId);
        if (order != null) {
            System.out.println("Antrian   : " + order.getQueueNumber());
            System.out.println("Tipe      : " + order.getOrderType());
            System.out.println("Total     : Rp" + order.getTotal());
            System.out.println("Status    : " + order.getStatus());
        } else {
            System.out.println("Pesanan tidak ditemukan.");
        }
    }
    
    private static void sendToKitchen(Order order, CartService cartService) {
        // Buat detail untuk dapur
        StringBuilder details = new StringBuilder();
        details.append("Kode: ").append(order.getQueueNumber()).append("\n");
        details.append("Tipe: ").append(order.getOrderType()).append("\n");
        details.append("Items:\n");
        
        for (var item : cartService.getCartItems()) {
            details.append("  - ").append(item.getMenu().getName())
                    .append(" x").append(item.getQuantity())
                    .append("\n");
        }
        
        // Kirim ke kitchen service
        KitchenService.sendToKitchenWithDetails(order, details.toString());
        
        System.out.println("\nNotifikasi dikirim ke dapur!");
    }
    
    private static void displayAllMenu(MenuController menuController) {
        List<Menu> menus = menuController.getAllMenu();
        
        System.out.println("\n=== SEMUA MENU ===");
        System.out.println("Total menu: " + menus.size());
        System.out.println("=".repeat(60));
        
        String currentCategory = "";
        for (Menu menu : menus) {
            if (!menu.getCategory().equals(currentCategory)) {
                System.out.println("\n" + menu.getCategory().toUpperCase() + ":");
                System.out.println("-".repeat(60));
                currentCategory = menu.getCategory();
            }
            
            System.out.printf("  %-40s Rp%-8d\n", menu.getName(), menu.getPrice());
        }
    }
    
    private static void addNewMenu(MenuController menuController, Scanner scanner) {
        System.out.println("\n=== TAMBAH MENU BARU ===");
        
        System.out.print("Nama Menu: ");
        String name = scanner.nextLine();
        
        System.out.print("Harga: ");
        int price;
        try {
            price = scanner.nextInt();
        } catch (Exception e) {
            System.out.println("Input harus angka!");
            scanner.nextLine(); // clear buffer
            return;
        }
        scanner.nextLine(); // clear buffer
        
        System.out.print("Kategori (Reguler/Tambahan/Paket/Paket Combo): ");
        String category = scanner.nextLine();
        
        Menu newMenu = new Menu(name, price, category);
        
        if (menuController.addMenu(newMenu)) {
            System.out.println("Menu berhasil ditambahkan!");
        } else {
            System.out.println("Gagal menambahkan menu.");
        }
    }
    
    private static void showSalesReport() {
        System.out.println("\n=== LAPORAN PENJUALAN ===");
        
        int totalOrders = orderRepo.getTotalOrdersCount();
        int totalRevenue = orderRepo.getTotalRevenue();
        
        System.out.println("Periode: Semua Waktu");
        System.out.println("=".repeat(40));
        System.out.printf("Total Pesanan   : %d pesanan\n", totalOrders);
        System.out.printf("Total Pendapatan: Rp%,d\n", totalRevenue);
        
        if (totalOrders > 0) {
            double avgPerOrder = (double) totalRevenue / totalOrders;
            System.out.printf("Rata-rata/Order : Rp%,.0f\n", avgPerOrder);
        }
        
        System.out.println("=".repeat(40));
    }
}