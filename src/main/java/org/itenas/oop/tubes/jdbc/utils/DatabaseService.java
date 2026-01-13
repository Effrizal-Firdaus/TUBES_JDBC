/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.utils;

/**
 *
 * @author User
 */
import org.itenas.oop.tubes.jdbc.model.Order;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

public class DatabaseService {
    private ConnectionManager connectionManager;

    public DatabaseService() {
        connectionManager = new ConnectionManager();
    }

    // Simpan transaksi ke database
    public boolean saveTransaction(Order order, String paymentMethod) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            if (conn != null) {
                String query = "INSERT INTO transactions (order_id, amount, payment_method, transaction_date) VALUES (?, ?, ?, ?)";
                pstmt = conn.prepareStatement(query);
                pstmt.setInt(1, order.getId());
                pstmt.setInt(2, order.getTotal());
                pstmt.setString(3, paymentMethod);
                pstmt.setTimestamp(4, new Timestamp(new Date().getTime()));
                
                int rowsAffected = pstmt.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error menyimpan transaksi: " + e.getMessage());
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
    
    public void testDatabaseTables() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            if (conn != null) {
                System.out.println("\n=== CEK TABEL DATABASE ===");
                
                // Cek tabel orders
                String checkOrders = "SELECT COUNT(*) as count FROM orders";
                pstmt = conn.prepareStatement(checkOrders);
                var rs = pstmt.executeQuery();
                if (rs.next()) {
                    System.out.println("✅ Tabel orders: ADA (" + rs.getInt("count") + " data)");
                }
                pstmt.close();
                
                // Cek tabel menu
                String checkMenu = "SELECT COUNT(*) as count FROM menu";
                pstmt = conn.prepareStatement(checkMenu);
                rs = pstmt.executeQuery();
                if (rs.next()) {
                    System.out.println("✅ Tabel menu: ADA (" + rs.getInt("count") + " data)");
                }
                pstmt.close();
                
                // Cek tabel cartitem
                String checkCartItem = "SELECT COUNT(*) as count FROM cartitem";
                pstmt = conn.prepareStatement(checkCartItem);
                rs = pstmt.executeQuery();
                if (rs.next()) {
                    System.out.println("✅ Tabel cartitem: ADA (" + rs.getInt("count") + " data)");
                }
                pstmt.close();
                
                // Cek tabel transactions
                String checkTransactions = "SELECT COUNT(*) as count FROM transactions";
                pstmt = conn.prepareStatement(checkTransactions);
                rs = pstmt.executeQuery();
                if (rs.next()) {
                    System.out.println("✅ Tabel transactions: ADA (" + rs.getInt("count") + " data)");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error cek tabel: " + e.getMessage());
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                System.err.println("❌ Error menutup resources: " + e.getMessage());
            }
        }
    }
}
