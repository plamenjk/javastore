package service;

import java.io.*;
import java.util.*;
import model.*;
import exception.ExpiredProductException;
import exception.InsufficientStockException;

public class Store implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Product> products = new ArrayList<>();
    private List<Cashier> cashiers = new ArrayList<>();
    private List<Receipt> receipts = new ArrayList<>();
    private double totalRevenue = 0;
    private Map<String, SoldProducts> soldProductsMap = new HashMap<>();

    public void addProduct(Product product) {
        for (Product p : products) {
            if (p.getId().equals(product.getId())) {
                p.increaseQuantity(product.getQuantity());
                return;
            }
        }
        products.add(product);
    }

    public void addCashier(Cashier cashier) {
        cashiers.add(cashier);
    }

    public List<Product> getProducts() { return products; }
    public List<Cashier> getCashiers() { return cashiers; }

    public void sellProducts(Cashier cashier, List<Product> purchasedProducts) {
        Map<Product, Integer> saleCounts = new HashMap<>();
        for (Product product : purchasedProducts) {
            saleCounts.put(product, saleCounts.getOrDefault(product, 0) + 1);
        }
        for (Map.Entry<Product, Integer> entry : saleCounts.entrySet()) {
            Product product = entry.getKey();
            int saleQty = entry.getValue();
            if (product.isExpired()) {
                throw new ExpiredProductException("Product is expired and cannot be sold: " + product.getName());
            }
            if (saleQty > product.getQuantity()) {
                throw new InsufficientStockException("Not enough stock for product: " + product.getName() +
                        ". Required: " + saleQty + ", available: " + product.getQuantity());
            }
        }
        for (Map.Entry<Product, Integer> entry : saleCounts.entrySet()) {
            entry.getKey().reduceQuantity(entry.getValue());
        }
        Receipt receipt = new Receipt(cashier, purchasedProducts);
        receipts.add(receipt);
        double saleTotal = purchasedProducts.stream().mapToDouble(Product::getSellingPrice).sum();
        totalRevenue += saleTotal;
        for (Product product : purchasedProducts) {
            String productName = product.getName();
            double unitPrice = product.getSellingPrice();
            soldProductsMap.putIfAbsent(productName, new SoldProducts(0, unitPrice, 0));
            soldProductsMap.get(productName).addSale(1, unitPrice);
        }
        saveSoldProductsToFile();
    }

    private void saveSoldProductsToFile() {
        File soldProductsFile = new File("sold_products.txt");
        try (PrintWriter writer = new PrintWriter(new FileWriter(soldProductsFile))) {
            writer.println("Продукт - Продадени бройки X Цена за бройка = Обща сума");
            writer.println("--------------------------------------------------------");
            double totalSoldRevenue = 0;
            for (Map.Entry<String, SoldProducts> entry : soldProductsMap.entrySet()) {
                SoldProducts sold = entry.getValue();
                writer.println(entry.getKey() + " - " + sold.getQuantity() + " X " +
                        String.format("%.2f", sold.getUnitPrice()) + " USD = " +
                        String.format("%.2f", sold.getTotalPrice()) + " USD");
                totalSoldRevenue += sold.getTotalPrice();
            }
            writer.println("--------------------------------------------------------");
            writer.println("Обща сума на всички продажби: " + String.format("%.2f", totalSoldRevenue) + " USD");
        } catch (IOException e) {
            System.err.println("Error saving sold products: " + e.getMessage());
        }
    }

    public double calculateExpenses() {
        double cashiersExpense = cashiers.stream().mapToDouble(Cashier::getSalary).sum();
        double productsCost = products.stream()
                .mapToDouble(p -> p.getPurchasePrice() * p.getInitialQuantity())
                .sum();
        return cashiersExpense + productsCost;
    }

    public double calculateProfit() {
        double profit = totalRevenue - calculateExpenses();
        return Math.round(profit * 100.0) / 100.0;
    }

    public double getTotalRevenue() { return totalRevenue; }
    public int getReceiptCount() { return receipts.size(); }
}
