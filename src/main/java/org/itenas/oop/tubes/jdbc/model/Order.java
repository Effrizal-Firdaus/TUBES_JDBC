/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java 
 */
package org.itenas.oop.tubes.jdbc.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Order {
    private int id;  
    private String orderNumber;
    private String orderType;
    private int totalAmount;
    private int queueNumber;
    private String status;
    private LocalDateTime createdAt;

    // Constructor tanpa parameter
    public Order() {
        this.orderNumber = generateOrderNumber();
        this.createdAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    // Constructor dengan orderType (sudah ada)
    public Order(String orderType) {
        this();
        this.orderType = orderType;
    }

    // Constructor lengkap (optional)
    public Order(int id, String orderType, int totalAmount, int queueNumber, String status) {
        this.id = id;
        this.orderType = orderType;
        this.totalAmount = totalAmount;
        this.queueNumber = queueNumber;
        this.status = status;
        this.orderNumber = generateOrderNumber();
        this.createdAt = LocalDateTime.now();
    }

    private String generateOrderNumber() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String date = LocalDateTime.now().format(formatter);
        Random random = new Random();
        int randomNum = random.nextInt(9999);
        return "ORD-" + date + "-" + String.format("%04d", randomNum);
    }

    public void generateQueueNumber() {
        this.queueNumber = new Random().nextInt(900) + 100;
    }

    // ==================== GETTER & SETTER ====================
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // OrderNumber Getter & Setter
    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    // OrderType Getter & Setter 
    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    // Total Getter & Setter (sudah ada)
    public int getTotal() {
        return totalAmount;
    }

    public void setTotal(int total) {
        this.totalAmount = total;
    }

    // QueueNumber Getter & Setter 
    public int getQueueNumber() {
        return queueNumber;
    }

    public void setQueueNumber(int queueNumber) {
        this.queueNumber = queueNumber;
    }

    // Status Getter & Setter
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // CreatedAt Getter & Setter
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // toString untuk debugging
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", orderType='" + orderType + '\'' +
                ", total=" + totalAmount +
                ", queueNumber=" + queueNumber +
                ", createdAt=" + createdAt +
                ", status=" + status +
                '}';
    }
}