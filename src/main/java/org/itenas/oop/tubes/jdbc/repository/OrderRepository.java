/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.repository;

import org.itenas.oop.tubes.jdbc.model.Order;
import org.itenas.oop.tubes.jdbc.model.CartItem;
import org.itenas.oop.tubes.jdbc.utils.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {
    private final ConnectionManager connectionManager;
    private static final boolean DEBUG_MODE = true;

    public OrderRepository() {
        connectionManager = new ConnectionManager();
    }

    // ============================================
    // METHOD UTILITY: CEK DAN BUAT KOLOM STATUS
    // ============================================
    private boolean checkAndCreateStatusColumn(Connection conn) throws SQLException {
        try {
            // Cek apakah kolom status sudah ada
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet columns = meta.getColumns(null, null, "orders", "status");
            boolean statusExists = columns.next();
            columns.close();
            
            if (!statusExists) {
                System.out.println("Kolom 'status' belum ada, membuat kolom...");
                
                // Buat kolom status
                String alterQuery = "ALTER TABLE orders ADD COLUMN status VARCHAR(20) DEFAULT 'PENDING'";
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate(alterQuery);
                    
                    // Update semua order yang ada menjadi PENDING
                    String updateQuery = "UPDATE orders SET status = 'PENDING' WHERE status IS NULL";
                    stmt.executeUpdate(updateQuery);
                    
                    System.out.println("Kolom 'status' berhasil dibuat dan diinisialisasi!");
                }
                return true;
            }
            return true; // Kolom sudah ada
        } catch (SQLException e) {
            System.err.println("Error cek/buat kolom status: " + e.getMessage());
            return false;
        }
    }

    // ============================================
    // CREATE OPERATIONS
    // ============================================
    public boolean saveOrder(Order order, List<CartItem> cartItems, String paymentMethod) {
        Connection conn = null;
        PreparedStatement pstmtOrder = null;
        PreparedStatement pstmtItems = null;
        PreparedStatement pstmtTrans = null;
        
        try {
            conn = connectionManager.connect();
            if (conn == null) {
                System.err.println("ERROR: Koneksi database NULL!");
                return false;
            }
            
            // Pastikan kolom status ada
            checkAndCreateStatusColumn(conn);
            
            conn.setAutoCommit(false);
            
            java.util.Date date = new java.util.Date();
            java.sql.Timestamp sqlTimestamp = new java.sql.Timestamp(date.getTime());
            
            // 1. INSERT KE ORDERS (dengan status default)
            String orderQuery = "INSERT INTO orders (order_type, total_amount, queue_number, created_at, status) VALUES (?, ?, ?, ?, 'PENDING')";
            pstmtOrder = conn.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS);
            pstmtOrder.setString(1, order.getOrderType());
            pstmtOrder.setInt(2, order.getTotal());
            pstmtOrder.setInt(3, order.getQueueNumber());
            pstmtOrder.setTimestamp(4, sqlTimestamp);
            int orderRows = pstmtOrder.executeUpdate();
            
            int orderId;
            try (ResultSet rs = pstmtOrder.getGeneratedKeys()) {
                orderId = -1;
                if (rs.next()) {
                    orderId = rs.getInt(1);
                }
            }
            
            if (orderId == -1) {
                conn.rollback();
                return false;
            }
            
            // 2. INSERT KE CARTITEM
            String itemQuery = "INSERT INTO cartitem (order_id, menu_name, quantity, price) VALUES (?, ?, ?, ?)";
            pstmtItems = conn.prepareStatement(itemQuery);
            
            for (CartItem item : cartItems) {
                pstmtItems.setInt(1, orderId);
                pstmtItems.setString(2, item.getMenuName());
                pstmtItems.setInt(3, item.getQuantity());
                pstmtItems.setInt(4, item.getPrice());
                pstmtItems.addBatch();
            }
            
            pstmtItems.executeBatch();
            
            // 3. INSERT KE TRANSACTIONS
            String transQuery = "INSERT INTO transactions (order_id, amount, payment_method, transaction_date) VALUES (?, ?, ?, ?)";
            pstmtTrans = conn.prepareStatement(transQuery);
            pstmtTrans.setInt(1, orderId);
            pstmtTrans.setInt(2, order.getTotal());
            pstmtTrans.setString(3, paymentMethod);
            pstmtTrans.setTimestamp(4, sqlTimestamp);
                    
            pstmtTrans.executeUpdate();
            
            conn.commit();
            
            System.out.println("Data berhasil disimpan ke database! Order ID: " + orderId);
            return true;
            
        } catch (SQLException e) {
            System.err.println("\nERROR MENYIMPAN KE DATABASE");
            System.err.println("Error: " + e.getMessage());
            
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rollback: " + ex.getMessage());
            }
            return false;
            
        } finally {
            try {
                if (pstmtOrder != null) pstmtOrder.close();
                if (pstmtItems != null) pstmtItems.close();
                if (pstmtTrans != null) pstmtTrans.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    connectionManager.disconnect();
                }
            } catch (SQLException e) {
                System.err.println("Error menutup koneksi: " + e.getMessage());
            }
        }
    }

    // ============================================
    // READ OPERATIONS
    // ============================================
    
    // 1. Lihat semua pesanan
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            // Pastikan kolom status ada
            checkAndCreateStatusColumn(conn);
            
            String query = "SELECT id, order_type, total_amount, queue_number, status FROM orders ORDER BY id DESC";
            pstmt = conn.prepareStatement(query);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setOrderType(rs.getString("order_type"));
                order.setTotal(rs.getInt("total_amount"));
                order.setQueueNumber(rs.getInt("queue_number"));
                
                // Set status dari database
                String status = rs.getString("status");
                order.setStatus(status != null ? status : "PENDING");
                
                orders.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Error membaca orders: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return orders;
    }
    
    // ============================================
    // METHOD TAMBAHAN UNTUK CRUD
    // ============================================
    
    // 2. Tandai pesanan sebagai selesai
    public boolean markOrderAsDone(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            
            // PASTIKAN KOLOM STATUS ADA
            if (!checkAndCreateStatusColumn(conn)) {
                System.err.println("Gagal membuat kolom status!");
                return false;
            }
            
            String query = "UPDATE orders SET status = 'SELESAI' WHERE id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Pesanan #" + orderId + " berhasil ditandai SELESAI!");
                
                // Ambil nomor antrian untuk dipanggil
                int queueNumber = getQueueNumberByOrderId(orderId);
                if (queueNumber > 0) {
                    System.out.println("HARAP PANGGIL NOMOR ANTRIAN: " + queueNumber);
                }
                return true;
            } else {
                System.out.println("Tidak ada pesanan dengan ID #" + orderId);
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("Error mark order as done: " + e.getMessage());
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
    
    // 3. Cek apakah order exists
    public boolean orderExists(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT COUNT(*) as count FROM orders WHERE id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error cek order: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return false;
    }
    
    // 4. Ambil items pesanan
    public List<String[]> getOrderItems(int orderId) {
        List<String[]> items = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT menu_name, quantity, price FROM cartitem WHERE order_id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String[] item = new String[3];
                item[0] = rs.getString("menu_name");
                item[1] = String.valueOf(rs.getInt("quantity"));
                item[2] = String.valueOf(rs.getInt("price"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.err.println("Error get order items: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return items;
    }
    
    // 5. Ambil info pembayaran
    public String[] getPaymentInfo(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT payment_method, amount, transaction_date FROM transactions WHERE order_id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String[] payment = new String[3];
                payment[0] = rs.getString("payment_method");
                payment[1] = String.valueOf(rs.getInt("amount"));
                payment[2] = rs.getTimestamp("transaction_date") != null ? 
                            rs.getTimestamp("transaction_date").toString() : "";
                return payment;
            }
        } catch (SQLException e) {
            System.err.println("Error get payment info: " + e.getMessage());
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
    
    // 6. Ambil status order
    public String getOrderStatus(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            
            // Pastikan kolom status ada
            if (!checkAndCreateStatusColumn(conn)) {
                return "PENDING"; // Default jika gagal
            }
            
            String query = "SELECT status FROM orders WHERE id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String status = rs.getString("status");
                return (status != null && !status.isEmpty()) ? status : "PENDING";
            }
            return "PENDING";
            
        } catch (SQLException e) {
            System.err.println("Error get order status: " + e.getMessage());
            return "PENDING";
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
    
    // 7. Hitung total items dalam order
    public int getTotalItems(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT SUM(quantity) as total FROM cartitem WHERE order_id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Error get total items: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return 0;
    }
    
    // 8. Ambil nomor antrian berdasarkan order ID
    public int getQueueNumberByOrderId(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT queue_number FROM orders WHERE id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("queue_number");
            }
        } catch (SQLException e) {
            System.err.println("Error get queue number: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return -1;
    }
    
    // ============================================
    // UPDATE OPERATIONS
    // ============================================
    
    public boolean updateItemQuantity(int orderId, String menuName, int newQuantity) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            conn.setAutoCommit(false);
            
            // Update quantity di cartitem
            String updateQuery = "UPDATE cartitem SET quantity = ? WHERE order_id = ? AND menu_name = ?";
            pstmt = conn.prepareStatement(updateQuery);
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, orderId);
            pstmt.setString(3, menuName);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                conn.rollback();
                return false;
            }
            
            // Hitung ulang total amount di orders
            String sumQuery = "SELECT SUM(quantity * price) as new_total FROM cartitem WHERE order_id = ?";
            pstmt.close();
            pstmt = conn.prepareStatement(sumQuery);
            pstmt.setInt(1, orderId);
            int newTotal;
            try (ResultSet rs = pstmt.executeQuery()) {
                newTotal = 0;
                if (rs.next()) {
                    newTotal = rs.getInt("new_total");
                }
            }
            
            // Update orders
            String updateOrderQuery = "UPDATE orders SET total_amount = ? WHERE id = ?";
            pstmt.close();
            pstmt = conn.prepareStatement(updateOrderQuery);
            pstmt.setInt(1, newTotal);
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
            
            // Update transactions
            String updateTransQuery = "UPDATE transactions SET amount = ? WHERE order_id = ?";
            pstmt.close();
            pstmt = conn.prepareStatement(updateTransQuery);
            pstmt.setInt(1, newTotal);
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rollback: " + ex.getMessage());
            }
            System.err.println("Error update quantity: " + e.getMessage());
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    connectionManager.disconnect();
                }
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
    }
    
    public boolean updatePaymentMethod(int orderId, String newPaymentMethod) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            String query = "UPDATE transactions SET payment_method = ? WHERE order_id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, newPaymentMethod);
            pstmt.setInt(2, orderId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error update payment method: " + e.getMessage());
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
    
    public boolean updateOrderType(int orderId, String newOrderType) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            String query = "UPDATE orders SET order_type = ? WHERE id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, newOrderType);
            pstmt.setInt(2, orderId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error update order type: " + e.getMessage());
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
    
    // ============================================
    // DELETE OPERATIONS
    // ============================================
    
    public boolean deleteOrder(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = connectionManager.connect();
            conn.setAutoCommit(false);
            
            // 1. Hapus dari transactions (child)
            String deleteTrans = "DELETE FROM transactions WHERE order_id = ?";
            pstmt = conn.prepareStatement(deleteTrans);
            pstmt.setInt(1, orderId);
            pstmt.executeUpdate();
            pstmt.close();
            
            // 2. Hapus dari cartitem (child)
            String deleteItems = "DELETE FROM cartitem WHERE order_id = ?";
            pstmt = conn.prepareStatement(deleteItems);
            pstmt.setInt(1, orderId);
            pstmt.executeUpdate();
            pstmt.close();
            
            // 3. Hapus dari orders (parent)
            String deleteOrder = "DELETE FROM orders WHERE id = ?";
            pstmt = conn.prepareStatement(deleteOrder);
            pstmt.setInt(1, orderId);
            int rowsAffected = pstmt.executeUpdate();
            
            conn.commit();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rollback: " + ex.getMessage());
            }
            System.err.println("Error delete order: " + e.getMessage());
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    connectionManager.disconnect();
                }
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
    }

    // ============================================
    // REPORTING OPERATIONS
    // ============================================
    
    public int getTotalOrdersCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT COUNT(*) as total FROM orders";
            pstmt = conn.prepareStatement(query);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Error count orders: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return 0;
    }
    
    public int getTotalRevenue() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT COALESCE(SUM(total_amount), 0) as revenue FROM orders";
            pstmt = conn.prepareStatement(query);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("revenue");
            }
        } catch (SQLException e) {
            System.err.println("Error calculate revenue: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return 0;
    }
    
    public void getDailyReport(String date) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT COUNT(*) as orders, COALESCE(SUM(total_amount), 0) as revenue " +
                         "FROM orders WHERE DATE(created_at) = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, date);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("\n=== LAPORAN HARIAN (" + date + ") ===");
                System.out.println("Total Pesanan : " + rs.getInt("orders"));
                System.out.println("Total Revenue : Rp" + rs.getInt("revenue"));
            }
        } catch (SQLException e) {
            System.err.println("Error daily report: " + e.getMessage());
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
    
    // ============================================
    // METHOD UTILITY TAMBAHAN
    // ============================================
    
    // Cek apakah order sudah dibayar
    public boolean isOrderPaid(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT COUNT(*) as count FROM transactions WHERE order_id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error cek pembayaran: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return false;
    }
    
    public Order getOrderById(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT id, order_type, total_amount, queue_number, status FROM orders WHERE id = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setOrderType(rs.getString("order_type"));
                order.setTotal(rs.getInt("total_amount"));
                order.setQueueNumber(rs.getInt("queue_number"));
                
                // Set status dari database
                String status = rs.getString("status");
                order.setStatus(status != null ? status : "PENDING");
                
                return order;
            }
        } catch (SQLException e) {
            System.err.println("Error get order by ID: " + e.getMessage());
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
    
    // Cek apakah item ada dalam order
    public boolean itemExistsInOrder(int orderId, String menuName) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = connectionManager.connect();
            String query = "SELECT COUNT(*) as count FROM cartitem WHERE order_id = ? AND menu_name = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, orderId);
            pstmt.setString(2, menuName);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error cek item: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) connectionManager.disconnect();
            } catch (SQLException e) {
                if (DEBUG_MODE) e.printStackTrace();
            }
        }
        return false;
    }
}