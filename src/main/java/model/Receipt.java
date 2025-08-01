package model;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import model.Cashier;
import model.Product;

public class Receipt implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int receiptCounter = 0;

    private int receiptNumber;
    private Cashier cashier;
    private LocalDateTime dateTime;
    private List<Product> products;
    private double totalAmount;

    public Receipt(Cashier cashier, List<Product> products) {
        this.receiptNumber = ++receiptCounter;
        this.cashier = cashier;
        this.dateTime = LocalDateTime.now();
        this.products = new ArrayList<>(products);
        this.totalAmount = products.stream().mapToDouble(Product::getSellingPrice).sum();
        this.totalAmount = Math.round(this.totalAmount * 100.0) / 100.0;
        saveToFile();
        serialize();
    }

    private void saveToFile() {
        File receiptsFolder = new File("receipts");
        if (!receiptsFolder.exists()) receiptsFolder.mkdir();
        try (PrintWriter writer = new PrintWriter(new File(receiptsFolder, "receipt_" + receiptNumber + ".txt"))) {
            writer.println("Receipt No: " + receiptNumber);
            writer.println("Cashier: " + cashier.getName());
            writer.println("Date: " + dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println("--------------------------------");
            Map<String, Integer> productCount = new HashMap<>();
            Map<String, Double> productTotal = new HashMap<>();
            for (Product p : products) {
                String productName = p.getName();
                double productPrice = p.getSellingPrice();
                productCount.put(productName, productCount.getOrDefault(productName, 0) + 1);
                productTotal.put(productName, productTotal.getOrDefault(productName, 0.0) + productPrice);
            }
            for (String productName : productCount.keySet()) {
                int qty = productCount.get(productName);
                double totPrice = productTotal.get(productName);
                double unitPrice = totPrice / qty;
                writer.println(productName + " - " + qty + " x " +
                        String.format("%.2f", unitPrice) + " USD = " + String.format("%.2f", totPrice) + " USD");
            }
            writer.println("Total: " + String.format("%.2f", totalAmount) + " USD");
        } catch (IOException e) {
            System.err.println("Error saving receipt: " + e.getMessage());
        }
    }

    public void serialize() {
        File receiptsFolder = new File("receipts");
        if (!receiptsFolder.exists()) receiptsFolder.mkdir();
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(new File(receiptsFolder, "receipt_" + receiptNumber + ".ser")))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.err.println("Error serializing receipt: " + e.getMessage());
        }
    }

    public static Receipt deserialize(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (Receipt) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error deserializing receipt: " + e.getMessage());
            return null;
        }
    }
}
