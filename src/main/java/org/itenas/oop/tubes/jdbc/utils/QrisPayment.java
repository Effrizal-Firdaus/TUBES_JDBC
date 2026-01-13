/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.utils;

public class QrisPayment extends PaymentService {

    @Override
    public boolean processPayment(int amount) {
        System.out.println("Pembayaran QRIS sebesar Rp" + amount);
        return true;
    }
}

