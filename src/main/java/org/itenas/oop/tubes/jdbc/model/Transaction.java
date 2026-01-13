/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java 
 */
package org.itenas.oop.tubes.jdbc.model;

public class Transaction {

    private Order order;

    public Transaction(Order order) {
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }
}


