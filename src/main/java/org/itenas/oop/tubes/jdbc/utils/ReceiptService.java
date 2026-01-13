/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.utils;

import org.itenas.oop.tubes.jdbc.model.CartItem;
import org.itenas.oop.tubes.jdbc.model.Order;

public class ReceiptService {

    public static void printReceipt(Order order, CartService cartService) {

        System.out.println("\n========= STRUK PEMESANAN =========");
        System.out.println("Jenis Pesanan : " + order.getOrderType());
        System.out.println("Nomor Antrian : " + order.getQueueNumber());
        System.out.println("\nDetail Pesanan:");

        for (CartItem item : cartService.getCartItems()) {
            System.out.println("- " + item.getMenu().getName()
                    + " x" + item.getQuantity()
                    + " : Rp" + item.getSubtotal());
        }

        System.out.println("\nTotal Bayar    : Rp" + order.getTotal());
        System.out.println("=================================");
        System.out.println("Terima kasih\n");
    }
}
