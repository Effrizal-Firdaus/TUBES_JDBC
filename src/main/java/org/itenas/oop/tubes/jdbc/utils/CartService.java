/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.itenas.oop.tubes.jdbc.utils;

import org.itenas.oop.tubes.jdbc.model.Menu;
import org.itenas.oop.tubes.jdbc.model.CartItem;
import java.util.ArrayList;
import java.util.List;

public class CartService {
    private List<CartItem> cart = new ArrayList<>();

    // ==================== CREATE ====================
    public void addItem(String menuName, int price, int qty) {
        // Cek apakah item sudah ada di keranjang
        for (CartItem item : cart) {
            if (item.getMenuName().equals(menuName)) {
                // Jika sudah ada, update quantity
                item.setQuantity(item.getQuantity() + qty);
                System.out.println(menuName + " ditambah " + qty + " (total: " + item.getQuantity() + ")");
                return;
            }
        }
        // Jika belum ada, tambah baru
        cart.add(new CartItem(menuName, qty, price));
        System.out.println(menuName + " x" + qty + " ditambahkan ke keranjang!");
    }
    
    public void addItem(Menu menu, int qty) {
    addItem(menu.getName(), menu.getPrice(), qty);
}

    // ==================== READ ====================
    public List<CartItem> getCartItems() {
        return cart;
    }
    
    public int getItemCount() {
        return cart.size();
    }
    
    public boolean isEmpty() {
        return cart.isEmpty();
    }
    
    public CartItem getItemByIndex(int index) {
        if (index >= 0 && index < cart.size()) {
            return cart.get(index);
        }
        return null;
    }
    
    public CartItem findItemByName(String menuName) {
        for (CartItem item : cart) {
            if (item.getMenuName().equalsIgnoreCase(menuName)) {
                return item;
            }
        }
        return null;
    }

    // ==================== UPDATE ====================
    public boolean updateItemQuantity(Menu menu, int newQuantity) {
        for (CartItem item : cart) {
            if (item.getMenuName().equals(menu.getName())) {
                if (newQuantity <= 0) {
                    // Jika quantity 0 atau minus, hapus item
                    cart.remove(item);
                    return true;
                }
                item.setQuantity(newQuantity);
                return true;
            }
        }
        return false; // Item tidak ditemukan
    }
    
    public boolean updateItemQuantityByIndex(int index, int newQuantity) {
        if (index >= 0 && index < cart.size()) {
            CartItem item = cart.get(index);
            if (newQuantity <= 0) {
                cart.remove(index);
                return true;
            }
            item.setQuantity(newQuantity);
            return true;
        }
        return false;
    }

    // ==================== DELETE ====================
    public boolean removeItem(Menu menu) {
        return cart.removeIf(item -> item.getMenuName().equals(menu.getName()));
    }
    
    public boolean removeItemByName(String menuName) {
        return cart.removeIf(item -> item.getMenuName().equalsIgnoreCase(menuName));
    }
    
    public boolean removeItemByIndex(int index) {
        if (index >= 0 && index < cart.size()) {
            cart.remove(index);
            return true;
        }
        return false;
    }
    
    public void clearCart() {
        cart.clear();
        System.out.println("Keranjang dikosongkan.");
    }

    // ==================== CALCULATION ====================
    public int calculateTotal() {
        int total = 0;
        for (CartItem item : cart) {
            total += item.getSubtotal();
        }
        return total;
    }
    
    public int getTotalItems() {
        int totalItems = 0;
        for (CartItem item : cart) {
            totalItems += item.getQuantity();
        }
        return totalItems;
    }

    // ==================== DISPLAY ====================
    public void displayCart() {
        if (cart.isEmpty()) {
            System.out.println("Keranjang kosong.");
            return;
        }
        
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ISI KERANJANG ANDA:");
        System.out.println("=".repeat(50));
        
        int itemNumber = 1;
        for (CartItem item : cart) {
            System.out.printf("%2d. %-25s x%-3d = Rp%-8d\n",
                itemNumber++,
                item.getMenuName(),
                item.getQuantity(),
                item.getPrice(),
                item.getSubtotal()
            );
        }
        
        System.out.println("-".repeat(50));
        System.out.printf("Total Item : %d pcs\n", getTotalItems());
        System.out.printf("Total Harga: Rp%-8d\n", calculateTotal());
        System.out.println("=".repeat(50));
    }
    
    // ==================== VALIDATION ====================
    public boolean containsItem(String menuName) {
        for (CartItem item : cart) {
            if (item.getMenuName().equalsIgnoreCase(menuName)) {
                return true;
            }
        }
        return false;
    }
}