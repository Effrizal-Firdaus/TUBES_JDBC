/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.utils;

import org.itenas.oop.tubes.jdbc.model.Menu;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuService {
    // Database configuration - GUNAKAN ConnectionManager
    private final ConnectionManager connectionManager;
    
    private static final boolean DEBUG_MODE = false; // Set false untuk production

    public MenuService() {
        connectionManager = new ConnectionManager();
    }

    // =========================
    // CEK STRUKTUR TABEL MENU
    // =========================
    public void checkMenuTable() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) {
                System.out.println("✗ Koneksi database gagal!");
                return;
            }
            
            // Cek apakah tabel menu ada
            DatabaseMetaData meta = conn.getMetaData();
            rs = meta.getTables(null, null, "menu", new String[]{"TABLE"});
            
            if (rs.next()) {
                System.out.println("✓ Tabel 'menu' ditemukan");
                
                // Cek kolom-kolom
                rs = meta.getColumns(null, null, "menu", null);
                System.out.println("Kolom dalam tabel menu:");
                while (rs.next()) {
                    System.out.println("  - " + rs.getString("COLUMN_NAME") + " (" + 
                                     rs.getString("TYPE_NAME") + ")");
                }
                
                // Cek jumlah data
                String sql = "SELECT COUNT(*) as total FROM menu";
                pstmt = conn.prepareStatement(sql);
                ResultSet countRs = pstmt.executeQuery();
                if (countRs.next()) {
                    System.out.println("✓ Jumlah data menu: " + countRs.getInt("total"));
                }
                pstmt.close();
                
                // Tampilkan contoh data
                sql = "SELECT id, name, price, category FROM menu LIMIT 5";
                pstmt = conn.prepareStatement(sql);
                ResultSet dataRs = pstmt.executeQuery();
                System.out.println("\nContoh data menu (5 pertama):");
                System.out.println("ID\tNama\t\t\tHarga\tKategori");
                System.out.println("----------------------------------------------------------");
                while (dataRs.next()) {
                    System.out.printf("%-3d\t%-25s\t%-7d\t%s\n",
                        dataRs.getInt("id"),
                        dataRs.getString("name"),
                        dataRs.getInt("price"),
                        dataRs.getString("category"));
                }
                
            } else {
                System.out.println("✗ Tabel 'menu' tidak ditemukan!");
            }
            
        } catch (SQLException e) {
            System.err.println("Error cek tabel: " + e.getMessage());
            if (DEBUG_MODE) e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
    }

    // =========================
    // TAMPILKAN KATEGORI MENU
    // =========================
    public void showCategories() {
        System.out.println("\n===============================================");
        System.out.println("                KATEGORI MENU");
        System.out.println("===============================================");
        
        // Ambil kategori dari database
        List<String> categoriesFromDB = getCategoriesFromDatabase();
        
        if (!categoriesFromDB.isEmpty()) {
            // Tampilkan kategori dari database
            System.out.println("PILIH KATEGORI:");
            for (int i = 0; i < categoriesFromDB.size(); i++) {
                System.out.println((i + 1) + ". " + mapToIndonesianCategory(categoriesFromDB.get(i)));
            }
        } else {
            // Fallback ke kategori default
            System.out.println("PILIH KATEGORI (Default):");
            System.out.println("1. Menu Reguler");
            System.out.println("2. Menu Tambahan");
            System.out.println("3. Menu Paket");
            System.out.println("4. Menu Paket Combo");
        }
        
        System.out.println("5. Lanjut ke Keranjang");
        System.out.println("0. Batalkan Pesanan");
        System.out.println("===============================================");
    }

    // =========================
    // AMBIL KATEGORI DARI DATABASE
    // =========================
    private List<String> getCategoriesFromDatabase() {
        List<String> categories = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) {
                if (DEBUG_MODE) System.out.println("Debug: Koneksi null");
                return categories;
            }
            
            String sql = "SELECT DISTINCT category FROM menu ORDER BY category";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String category = rs.getString("category");
                if (category != null && !category.trim().isEmpty()) {
                    categories.add(category.trim());
                }
            }
            
            if (DEBUG_MODE) {
                System.out.println("Debug: Ditemukan " + categories.size() + " kategori dari database");
                System.out.println("Debug: Kategori: " + categories);
            }
            
        } catch (SQLException e) {
            if (DEBUG_MODE) {
                System.err.println("Error mengambil kategori dari database: " + e.getMessage());
                System.err.println("SQL State: " + e.getSQLState());
                System.err.println("Error Code: " + e.getErrorCode());
            } else {
                System.err.println("Error mengambil kategori dari database");
            }
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        
        return categories;
    }

    // =========================
    // MAPPING KATEGORI KE BAHASA INDONESIA
    // =========================
    private String mapToIndonesianCategory(String dbCategory) {
        if (dbCategory == null) return "";
        
        if (dbCategory.equalsIgnoreCase("regular")) {
            return "Menu Reguler";
        } else if (dbCategory.equalsIgnoreCase("tambahan")) {
            return "Menu Tambahan";
        } else if (dbCategory.equalsIgnoreCase("paket")) {
            return "Menu Paket";
        } else if (dbCategory.equalsIgnoreCase("paket combo")) {
            return "Menu Paket Combo";
        } else {
            return dbCategory;
        }
    }
    
    // =========================
    // MAPPING PILIHAN KE KATEGORI DATABASE
    // =========================
    public String getCategoryByChoice(int choice) {
        // Ambil kategori dari database
        List<String> categories = getCategoriesFromDatabase();
        
        if (!categories.isEmpty() && choice > 0 && choice <= categories.size()) {
            return categories.get(choice - 1);
        } else {
            // Fallback ke mapping default
            if (choice == 1) {
                return "Reguler";
            } else if (choice == 2) {
                return "Tambahan";
            } else if (choice == 3) {
                return "Paket";
            } else if (choice == 4) {
                return "Paket Combo";
            } else if (choice == 5) {
                return "Lanjut ke Keranjang";
            } else {
                return "";
            }
        }
    }

    // =========================
    // TAMPILKAN MENU PER KATEGORI
    // =========================
    public List<Menu> showMenuByCategory(String categoryName) {
        List<Menu> menus = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        if (DEBUG_MODE) {
            System.out.println("\nDebug: Mencari menu untuk kategori: '" + categoryName + "'");
        }
        
        try {
            conn = connectionManager.connect();
            if (conn == null) {
                System.out.println("Gagal terkoneksi ke database");
                return menus;
            }
            
            String sql = "SELECT id, name, price, category FROM menu WHERE category = ? ORDER BY name";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, categoryName);
            rs = pstmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                count++;
                Menu menu = new Menu();
                menu.setId(rs.getInt("id"));
                menu.setName(rs.getString("name"));
                menu.setPrice(rs.getInt("price"));
                menu.setCategory(rs.getString("category"));
                menus.add(menu);
                
                if (count == 1) {
                    // Tampilkan header hanya sekali
                    System.out.println("\n" + "=".repeat(60));
                    System.out.printf("%-3s %-35s %-10s\n", "No", "Nama Menu", "Harga");
                    System.out.println("=".repeat(60));
                }
                
                // Tampilkan menu
                System.out.printf("%-3d %-35s Rp%-8d\n", 
                    count, menu.getName(), menu.getPrice());
            }
            
            if (count == 0) {
                System.out.println("Tidak ada menu untuk kategori: " + mapToIndonesianCategory(categoryName));
            } else {
                System.out.println("-".repeat(60));
                System.out.println("Total: " + count + " menu ditemukan");
            }
            
        } catch (SQLException e) {
            if (DEBUG_MODE) {
                System.err.println("Error mengambil menu: " + e.getMessage());
            } else {
                System.out.println("Error mengambil menu dari database");
            }
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        
        return menus;
    }

    // =========================
    // CARI MENU BERDASARKAN NAMA
    // =========================
    public Menu findMenuByName(String menuName) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) return null;
            
            String sql = "SELECT id, name, price, category FROM menu WHERE name = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, menuName);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Menu menu = new Menu();
                menu.setId(rs.getInt("id"));
                menu.setName(rs.getString("name"));
                menu.setPrice(rs.getInt("price"));
                menu.setCategory(rs.getString("category"));
                return menu;
            }
            
        } catch (SQLException e) {
            if (DEBUG_MODE) {
                System.err.println("Error mencari menu: " + e.getMessage());
            }
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        
        return null;
    }

    // =========================
    // TAMPILKAN SEMUA MENU
    // =========================
    public void displayAllMenu() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) {
                System.out.println("Tidak dapat menampilkan menu. Database tidak tersedia.");
                return;
            }
            
            String sql = "SELECT id, category, name, price FROM menu ORDER BY category, name";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            String currentCategory = "";
            System.out.println("\n" + "=".repeat(60));
            System.out.println("          MENU SABANA FRIED CHICKEN");
            System.out.println("=".repeat(60));
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                int id = rs.getInt("id");
                String category = rs.getString("category");
                String name = rs.getString("name");
                int price = rs.getInt("price");
                
                if (!category.equals(currentCategory)) {
                    System.out.println("\n" + mapToIndonesianCategory(category).toUpperCase() + ":");
                    System.out.println("-".repeat(60));
                    currentCategory = category;
                }
                
                System.out.printf("  [ID:%2d] %-35s Rp%-8d\n", id, name, price);
            }
            
            if (!hasData) {
                System.out.println("Belum ada data menu.");
            }
            
            System.out.println("\n" + "=".repeat(60));
            
        } catch (SQLException e) {
            System.err.println("Error mengambil semua menu: " + e.getMessage());
            System.out.println("\nTidak dapat menampilkan menu. Periksa koneksi database.");
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
    }

    // =========================
    // GET MENU BY ID
    // =========================
    public Menu getMenuById(int menuId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) return null;
            
            String sql = "SELECT id, name, price, category FROM menu WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, menuId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Menu menu = new Menu();
                menu.setId(rs.getInt("id"));
                menu.setName(rs.getString("name"));
                menu.setPrice(rs.getInt("price"));
                menu.setCategory(rs.getString("category"));
                return menu;
            }
            
        } catch (SQLException e) {
            if (DEBUG_MODE) {
                System.err.println("Error mengambil menu by ID: " + e.getMessage());
            }
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        
        return null;
    }

    // =========================
    // TEST METHOD UNTUK DEBUGGING
    // =========================
    public void testDatabaseConnection() {
        System.out.println("\n=== TEST DATABASE CONNECTION ===");
        
        Connection conn = connectionManager.connect();
        if (conn != null) {
            System.out.println("Database terhubung dengan sukses!");
            checkMenuTable();
            connectionManager.disconnect();
        } else {
            System.out.println("Gagal terhubung ke database!");
            System.out.println("Pastikan:");
            System.out.println("1. MySQL server sedang berjalan");
            System.out.println("2. Database 'sabana_fried_chicken' ada");
            System.out.println("3. Username dan password benar");
            System.out.println("4. Driver MySQL ada di classpath");
        }
    }
    
    // =========================
    // GET ALL MENU
    // =========================
    public List<Menu> getAllMenu() {
        List<Menu> menus = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) return menus;
            
            String sql = "SELECT id, name, price, category FROM menu ORDER BY category, name";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Menu menu = new Menu();
                menu.setId(rs.getInt("id"));
                menu.setName(rs.getString("name"));
                menu.setPrice(rs.getInt("price"));
                menu.setCategory(rs.getString("category"));
                menus.add(menu);
            }
            
        } catch (SQLException e) {
            if (DEBUG_MODE) {
                System.err.println("Error mengambil semua menu: " + e.getMessage());
            }
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        
        return menus;
    }
    
    // =========================
    // TAMBAHKAN MENU KE DATABASE
    // =========================
    public boolean addMenuToDatabase(Menu menu) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) return false;
            
            String sql = "INSERT INTO menu (name, price, category) VALUES (?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, menu.getName());
            pstmt.setInt(2, menu.getPrice());
            pstmt.setString(3, menu.getCategory());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error menambah menu ke database: " + e.getMessage());
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
    }
    
    // =========================
    // UPDATE MENU DI DATABASE
    // =========================
    public boolean updateMenuInDatabase(Menu menu) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) return false;
            
            String sql = "UPDATE menu SET name = ?, price = ?, category = ? WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, menu.getName());
            pstmt.setInt(2, menu.getPrice());
            pstmt.setString(3, menu.getCategory());
            pstmt.setInt(4, menu.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error update menu di database: " + e.getMessage());
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
    }
    
    // =========================
    // DELETE MENU DARI DATABASE
    // =========================
    public boolean deleteMenuFromDatabase(int menuId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) return false;
            
            String sql = "DELETE FROM menu WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, menuId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error delete menu dari database: " + e.getMessage());
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
    }
}