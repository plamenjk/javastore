package model;

import java.io.Serializable;

public class SoldProducts implements Serializable {
    private static final long serialVersionUID = 1L;
    private int quantity;
    private double unitPrice;
    private double totalPrice;

    public SoldProducts(int quantity, double unitPrice, double totalPrice) {
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }

    public void addSale(int amount, double price) {
        this.quantity += amount;
        this.totalPrice += price;
    }

    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public double getUnitPrice() { return unitPrice; }
}
