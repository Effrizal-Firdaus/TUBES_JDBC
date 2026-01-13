/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java 
 */
package org.itenas.oop.tubes.jdbc.model;

public class CartItem {
    private int id;
    private int orderId;
    private String menuName;
    private int quantity;
    private int price;
    
    // Constructor
    public CartItem(int id, int orderId, String menuName, int quantity, int price) {
        this.id = id;
        this.orderId = orderId;
        this.menuName = menuName;
        this.quantity = quantity;
        this.price = price;
    }
    
    public CartItem(String menuName, int quantity, int price) {
        this.menuName = menuName;
        this.quantity = quantity;
        this.price = price; 
    }
    
    public CartItem(Menu menu, int quantity) {
        this.menuName = menu.getName();
        this.quantity = quantity;
        this.price = menu.getPrice();
    }
    
    public CartItem() {
    }
    
    // Getter dan Setter
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getOrderId() {
        return orderId;
    }
    
     public void setOrderId(int orderId) {
        this.orderId = orderId;
    }
    
    public String getMenuName() {
        return menuName;
    }
    
    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public int getPrice() {
        return price;
    }
    
    public void setPrice(int price) {
        this.price = price;
    }
    
    public Menu getMenu() {
        return new Menu(0, menuName, price, "");
    }
    
    public void setMenu(Menu menu) {
        this.menuName = menu.getName();
        this.price = menu.getPrice();
    }
    
    public int getSubtotal() {
        return price * quantity;
    }
    
    @Override
    public String toString() {
        return "CartItem{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", menuName='" + menuName + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                '}';
    }
}



