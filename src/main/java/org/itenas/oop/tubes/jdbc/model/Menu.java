/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java 
 */
package org.itenas.oop.tubes.jdbc.model;

public class Menu {

    private int id;
    private String name;
    private int price;
    private String category;

    public Menu(int id, String name, int price, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
    }
    // Tanpa id (untuk create dari database)
    public Menu(String name, int price, String category) {
        this.name = name;
        this.price = price;
        this.category = category;
    }
    
    public Menu() {
    }

    public int getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public void setId(int id) {
    this.id = id;
    }

    public void setName(String name) {
    this.name = name;
    }

    public void setPrice(int price) {
    this.price = price;
    }

    public void setCategory(String category) {
    this.category = category;
    }
    
    @Override
    public String toString() {
        return "Menu{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                '}';
    }
}


