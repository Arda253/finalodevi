package com.example.finalodevi;

public class Product {
    private int id;
    private String name;
    private int quantity;
    private double price;
    private String date;

    public Product(int id, String name, int quantity, double price, String date) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.date = date;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public String getDate() { return date; }

    @Override
    public String toString() {

        return name + "\nAdet: " + quantity + " | " + price + " TL\nTarih: " + date;
    }
}