package model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import exception.ExpiredProductException;
import exception.InsufficientStockException;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private double purchasePrice;
    private String category;
    private LocalDateTime expirationDate;
    private int quantity;
    private int initialQuantity;

    private static final double FOOD_MARKUP = 0.2;
    private static final double NONFOOD_MARKUP = 0.3;
    private static final int DISCOUNT_DAYS_THRESHOLD = 2;
    private static final double DISCOUNT_PERCENTAGE = 0.15;

    public Product(String id, String name, double purchasePrice, String category, LocalDateTime expirationDate, int quantity) {
        this.id = id;
        this.name = name;
        this.purchasePrice = purchasePrice;
        this.category = category;
        this.expirationDate = expirationDate;
        this.quantity = quantity;
        this.initialQuantity = quantity;
    }

    public void increaseQuantity(int amount) {
        this.quantity += amount;
        this.initialQuantity += amount;
    }

    public double getSellingPrice() {
        if (isExpired()) {
            throw new ExpiredProductException("Product is expired and cannot be sold: " + name);
        }
        double markup = category.equals("food") ? FOOD_MARKUP : NONFOOD_MARKUP;
        double price = purchasePrice * (1 + markup);
        if (daysToExpiration() < DISCOUNT_DAYS_THRESHOLD) {
            price *= (1 - DISCOUNT_PERCENTAGE);
        }
        return Math.round(price * 100.0) / 100.0;
    }

    public boolean isExpired() {
        return expirationDate.isBefore(LocalDateTime.now());
    }

    private long daysToExpiration() {
        return Duration.between(LocalDateTime.now(), expirationDate).toDays();
    }

    public void reduceQuantity(int amount) {
        if (amount > quantity) {
            throw new InsufficientStockException("Not enough stock for: " + name + ". Required: " + amount + ", available: " + quantity);
        }
        quantity -= amount;
    }

    public int getQuantity() { return quantity; }
    public int getInitialQuantity() { return initialQuantity; }
    public String getName() { return name; }
    public String getId() { return id; }
    public double getPurchasePrice() { return purchasePrice; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product other = (Product) o;
        return this.id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
