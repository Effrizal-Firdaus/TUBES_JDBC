/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.utils;

import org.itenas.oop.tubes.jdbc.model.Order;

public class KitchenService {

    public static void sendToKitchen(Order order) {
        System.out.println("\n ==================================");
        System.out.println("          NOTIFIKASI DAPUR");
        System.out.println(" ==================================");
        System.out.println(" Kode Booking: " + order.getQueueNumber());
        System.out.println(" Tipe Pesanan: " + order.getOrderType());
        System.out.println(" Waktu: " + new java.util.Date());
        System.out.println(" ==================================");
        System.out.println(" PESANAN:");
        
        // Akan diisi oleh MainApp
    }
    
    public static void sendToKitchenWithDetails(Order order, String details) {
        System.out.println("\n ==================================");
        System.out.println("          NOTIFIKASI DAPUR");
        System.out.println(" ==================================");
        System.out.println(" Kode Booking: " + order.getQueueNumber());
        System.out.println(" Tipe Pesanan: " + order.getOrderType());
        System.out.println(" Waktu: " + new java.util.Date());
        System.out.println(" ==================================");
        System.out.println(" PESANAN:");
        System.out.println(details);
        System.out.println(" ==================================\n");
    }
}

