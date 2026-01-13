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
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {
    private Connection con;
    private String url = "jdbc:mysql://localhost:3306/sabana_fried_chicken";
    private String driver = "com.mysql.cj.jdbc.Driver";
    private String username = "root";
    private String password = "basdat2025";
    
    public ConnectionManager() {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            System.err.println("Error memuat driver: " + e.getMessage());
        }
    }
    
    public Connection connect() {
        try {
            if (con == null || con.isClosed()) {
                con = DriverManager.getConnection(url, username, password);
            }
        } catch (SQLException e) {
            System.err.println("Error koneksi database: " + e.getMessage());
            return null;
        }
        return con;
    }

    public void disconnect() {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.err.println("Error menutup koneksi: " + e.getMessage());
            }
        }
    }
     // ✅ TAMBAHKAN: Method untuk test koneksi
    public boolean testConnection() {
        Connection testConn = connect();
        if (testConn != null) {
            disconnect();
            return true;
        }
        return false;
    }
}