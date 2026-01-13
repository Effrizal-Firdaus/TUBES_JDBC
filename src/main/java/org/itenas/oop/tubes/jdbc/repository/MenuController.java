/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java 
 */
package org.itenas.oop.tubes.jdbc.repository;

import org.itenas.oop.tubes.jdbc.model.Menu;
import org.itenas.oop.tubes.jdbc.utils.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuController {

    private ConnectionManager connectionManager;

    public MenuController() {
        connectionManager = new ConnectionManager();
    }

    public List<Menu> getAllMenu() {
        List<Menu> menus = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn != null) {
                String query = "SELECT id, name, price, category FROM menu ORDER BY category, name";
                pstmt = conn.prepareStatement(query);
                rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    int price = rs.getInt("price");
                    String category = rs.getString("category");
                    
                    menus.add(new Menu(id, name, price, category));
                }
                System.out.println("Data menu berhasil diambil dari database.");
            }
        } catch (SQLException e) {
            System.err.println("Error mengambil data menu: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                System.err.println("Error menutup resources: " + e.getMessage());
            }
        }
        
        if (menus.isEmpty()) {
            System.out.println("Database kosong, menggunakan data default...");
            return getDefaultMenus();
        }
        
        return menus;
    }

    public Menu getMenuByName(String menuName) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn != null) {
                String query = "SELECT id, name, price, category FROM menu WHERE name = ?";
                pstmt = conn.prepareStatement(query);
                pstmt.setString(1, menuName);
                rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    int price = rs.getInt("price");
                    String category = rs.getString("category");
                    return new Menu(id, name, price, category);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error mencari menu: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                System.err.println("Error menutup resources: " + e.getMessage());
            }
        }
        return null;
    }

    // Method untuk menambah menu baru ke database
    public boolean addMenu(Menu menu) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            if (conn != null) {
                String query = "INSERT INTO menu (name, price, category) VALUES (?, ?, ?)";
                pstmt = conn.prepareStatement(query);
                pstmt.setString(1, menu.getName());
                pstmt.setInt(2, menu.getPrice());
                pstmt.setString(3, menu.getCategory());
                
                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error menambah menu: " + e.getMessage());
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                System.err.println("Error menutup resources: " + e.getMessage());
            }
        }
        return false;
    }

    // Data default jika database kosong
    private List<Menu> getDefaultMenus() {
        List<Menu> menus = new ArrayList<>();
        int idCounter = 1;
        
        // Menu Reguler
        menus.add(new Menu(idCounter ++,"Ayam Goreng Dada", 11000, "Reguler"));
        menus.add(new Menu(idCounter ++,"Ayam Goreng Paha Atas", 11000, "Reguler"));
        menus.add(new Menu(idCounter ++,"Ayam Goreng Paha Bawah", 9000, "Reguler"));
        menus.add(new Menu(idCounter ++,"Ayam Goreng Sayap", 9000, "Reguler"));

        // Menu Tambahan
        menus.add(new Menu(idCounter ++,"Burger Ayam", 12000, "Tambahan"));
        menus.add(new Menu(idCounter ++,"Rice Box", 12000, "Tambahan"));
        menus.add(new Menu(idCounter ++,"Kentang Goreng", 8000, "Tambahan"));
        menus.add(new Menu(idCounter ++,"Nasi Putih", 4000, "Tambahan"));
        menus.add(new Menu(idCounter ++,"Kulit Crispy", 5000, "Tambahan"));
        menus.add(new Menu(idCounter ++,"Chicken Strips", 4000, "Tambahan"));
        menus.add(new Menu(idCounter ++,"Bakso Goreng", 4000, "Tambahan"));
        menus.add(new Menu(idCounter ++,"Chicken Roll", 4000, "Tambahan"));
        menus.add(new Menu(idCounter ++,"Es Teh", 3000, "Tambahan"));

        // Menu Paket
        menus.add(new Menu(idCounter ++,"Paket 1 (Ayam Dada + Nasi + Es Teh)", 20000, "Paket"));
        menus.add(new Menu(idCounter ++,"Paket 2 (Ayam Sayap + Nasi + Es Teh)", 18000, "Paket"));
        menus.add(new Menu(idCounter ++,"Paket 3 (Ayam Sambal Geprek + Nasi + Es Teh)", 25000, "Paket"));
        menus.add(new Menu(idCounter ++,"Paket 4 (Ayam Sambal Ijo + Nasi + Es Teh)", 25000, "Paket"));

        // Menu Paket Combo
        menus.add(new Menu(idCounter ++,"Combo 1 (3 pcs Sayap / Paha Bawah)", 25000, "Paket Combo"));
        menus.add(new Menu(idCounter ++,"Combo 2 (5 pcs Sayap / Paha Bawah)", 41000, "Paket Combo"));
        menus.add(new Menu(idCounter ++,"Combo 3 (7 pcs Sayap / Paha Bawah)", 56000, "Paket Combo"));
        
        return menus;
    }
    
    public boolean updateMenu(Menu menu) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            if (conn != null) {
                String query = "UPDATE menu SET name = ?, price = ?, category = ? WHERE id = ?";
                pstmt = conn.prepareStatement(query);
                pstmt.setString(1, menu.getName());
                pstmt.setInt(2, menu.getPrice());
                pstmt.setString(3, menu.getCategory());
                pstmt.setInt(4, menu.getId());
                
                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error update menu: " + e.getMessage());
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                System.err.println("Error menutup resources: " + e.getMessage());
            }
        }
        return false;
    }
    
    // ✅ TAMBAHKAN: Method untuk delete menu
    public boolean deleteMenu(int menuId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            if (conn != null) {
                String query = "DELETE FROM menu WHERE id = ?";
                pstmt = conn.prepareStatement(query);
                pstmt.setInt(1, menuId);
                
                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error delete menu: " + e.getMessage());
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                System.err.println("Error menutup resources: " + e.getMessage());
            }
        }
        return false;
    }
    
    // ✅ TAMBAHKAN: Method untuk get menu by id
    public Menu getMenuById(int menuId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            if (conn != null) {
                String query = "SELECT id, name, price, category FROM menu WHERE id = ?";
                pstmt = conn.prepareStatement(query);
                pstmt.setInt(1, menuId);
                rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    int price = rs.getInt("price");
                    String category = rs.getString("category");
                    
                    return new Menu(id, name, price, category);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error get menu by ID: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                System.err.println("Error menutup resources: " + e.getMessage());
            }
        }
        return null;
    }
}