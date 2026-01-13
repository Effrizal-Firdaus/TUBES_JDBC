/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.utils;

public class CashPayment extends PaymentService {

    @Override
    public boolean processPayment(int amount) {
        System.out.println("Pembayaran Tunai sebesar Rp" + amount);
        return true;
    }
}
