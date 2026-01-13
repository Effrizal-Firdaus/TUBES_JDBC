/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.utils;

/**
 *
 * @author User
 */
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TestConnectionDb {
    public static void main(String[] args) {
        System.out.println("=== Testing Koneksi Database ===");
        
        ConnectionManager connMan = new ConnectionManager();
        Connection conn = connMan.connect();
        
        if (conn != null) {
            System.out.println("Koneksi database BERHASIL!");
            
            try {
                // Cek struktur database
                DatabaseMetaData meta = conn.getMetaData();
                
                // Cek tabel-tabel
                System.out.println("\n=== CEK TABEL ===");
                String[] tableTypes = {"TABLE"};
                boolean foundOrders;
                boolean foundMenu;
                boolean foundCartItem;
                boolean foundTransactions;
                
                try (ResultSet tables = meta.getTables(null, null, "%", tableTypes)) {
                    foundOrders = false;
                    foundMenu = false;
                    foundCartItem = false;
                    foundTransactions = false;
                    while (tables.next()) {
                        String tableName = tables.getString("TABLE_NAME");
                        System.out.println("Tabel ditemukan: " + tableName);
                        
                        if (tableName.equalsIgnoreCase("orders")) foundOrders = true;
                        if (tableName.equalsIgnoreCase("menu")) foundMenu = true;
                        if (tableName.equalsIgnoreCase("cartitem")) foundCartItem = true;
                        if (tableName.equalsIgnoreCase("transactions")) foundTransactions = true;
                    }
                }
                
                System.out.println("\n=== STATUS TABEL ===");
                System.out.println("Tabel orders: " + (foundOrders ? "ADA" : "TIDAK ADA"));
                System.out.println("Tabel menu: " + (foundMenu ? "ADA" : "TIDAK ADA"));
                System.out.println("Tabel cartitem: " + (foundCartItem ? "ADA" : "TIDAK ADA"));
                System.out.println("Tabel transactions: " + (foundTransactions ? "ADA" : "TIDAK ADA"));
                
                connMan.disconnect();
                
            } catch (SQLException e) {
                System.err.println("Error cek struktur database: " + e.getMessage());
            }
            
        } else {
            System.out.println("Koneksi database GAGAL!");
            System.out.println("\nSOLUSI:");
            System.out.println("1. Pastikan MySQL server running");
            System.out.println("2. Pastikan database 'sabana_fried_chicken' ada");
            System.out.println("3. Cek username/password di ConnectionManager.java");
            System.out.println("4. Pastikan driver MySQL ada di classpath");
        }
    }
}
