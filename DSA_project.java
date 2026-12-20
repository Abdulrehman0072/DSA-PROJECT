
package com.mycompany.dsa_project;

import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;
import javax.swing.*;

class Product {
    String name;
    int quantity;
    double price;

    Product(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }
}

class StockOrder {
    int orderID;
    String productName;
    int quantity;
    String supplier;
    boolean received;

    StockOrder(int id, String name, int quantity, String supplier) {
        this.orderID = id;
        this.productName = name;
        this.quantity = quantity;
        this.supplier = supplier;
        this.received = false;
    }
}

public class DSA_project {

    static Scanner input = new Scanner(System.in);

    static ArrayList<Product> products = new ArrayList<>();
    static ArrayList<StockOrder> orders = new ArrayList<>();

    static int nextOrderID = 1;
    static String fileName = "inventory.txt";

    public static void main(String[] args) {

        loadData();

        int choice;

        do {
            System.out.println("\n===== CLOTHING INVENTORY SYSTEM =====");
            System.out.println("1. View Total Stock");
            System.out.println("2. View Individual Product Stock");
            System.out.println("3. View Total Stock Value");
            System.out.println("4. Place Stock Order");
            System.out.println("5. View Pending Orders");
            System.out.println("6. Receive Stock Order");
            System.out.println("7. Exit");
            System.out.println("8. Reset Inventory");
            System.out.println("9. Display All Inventory Items");
            System.out.println("10. Remove Stock items");

            System.out.print("Enter your choice: ");
            choice = input.nextInt();

            switch (choice) {

                case 1:
                    viewTotalStock();
                    break;

                case 2:
                    viewProductStock();
                    break;

                case 3:
                    calculateStockValue();
                    break;

                case 4:
                    placeOrder();
                    break;

                case 5:
                    viewPendingOrders();
                    break;

                case 6:
                    receiveOrder();
                    break;

                case 7:
                    saveData();
                    System.out.println("Exiting system...");
                    break;

                case 8:
                    resetInventory();
                    break;

                case 9:
                    displayAllItems();
                    break;
                case 10:
                    removeStock();
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);
    }

    public static void viewTotalStock() {

        int total = 0;

        for (int i = 0; i < products.size(); i++) {
            total += products.get(i).quantity;
        }

        System.out.println("Total Stock Quantity: " + total);
    }

    public static void viewProductStock() {

        System.out.print("Enter product name: ");
        String name = input.next();

        boolean found = false;

        for (int i = 0; i < products.size(); i++) {

            if (products.get(i).name.equalsIgnoreCase(name)) {

                double totalValue = products.get(i).quantity
                        * products.get(i).price;

                System.out.println("\n===== PRODUCT DETAILS =====");
                System.out.println("Product: " + products.get(i).name);
                System.out.println("Quantity: " + products.get(i).quantity);
                System.out.println("Individual Price: " + products.get(i).price);
                System.out.println("Total Stock Value: " + totalValue);

                found = true;
                break;
            }
        }

        if (found == false) {
            System.out.println("Product not found!");
        }
    }

    public static void calculateStockValue() {

        double totalValue = 0;

        for (int i = 0; i < products.size(); i++) {

            totalValue += products.get(i).quantity
                    * products.get(i).price;
        }

        System.out.println("Total Stock Value: " + totalValue);
    }

    public static void placeOrder() {

        System.out.print("Enter product name: ");
        String name = input.next();

        System.out.print("Enter order quantity: ");
        int quantity = input.nextInt();

        if (quantity <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }

        System.out.print("Enter supplier name: ");
        String supplier = input.next();

        StockOrder order = new StockOrder(
                nextOrderID, name, quantity, supplier);

        orders.add(order);

        System.out.println("Order placed successfully!");
        System.out.println("Order ID: " + nextOrderID);

        nextOrderID++;
    }

    public static void viewPendingOrders() {

        if (orders.isEmpty()) {
            System.out.println("No pending orders!");
            return;
        }

        System.out.println("\n===== PENDING ORDERS =====");

        for (int i = 0; i < orders.size(); i++) {

            System.out.println("\nOrder ID: " + orders.get(i).orderID);
            System.out.println("Product: " + orders.get(i).productName);
            System.out.println("Quantity: " + orders.get(i).quantity);
            System.out.println("Supplier: " + orders.get(i).supplier);
            System.out.println("Status: Pending");
        }
    }

    public static void receiveOrder() {

        System.out.print("Enter Order ID: ");
        int id = input.nextInt();

        for (int i = 0; i < orders.size(); i++) {

            if (orders.get(i).orderID == id) {

                String productName = orders.get(i).productName;
                int quantity = orders.get(i).quantity;

                boolean found = false;

                for (int j = 0; j < products.size(); j++) {

                    if (products.get(j).name.equalsIgnoreCase(productName)) {

                        products.get(j).quantity += quantity;
                        found = true;

                        System.out.println("Order received successfully!");
                        System.out.println("Updated "
                                + products.get(j).name
                                + " quantity: "
                                + products.get(j).quantity);

                        break;
                    }
                }

                if (found == false) {

                    products.add(new Product(productName, quantity, 0));

                    System.out.println("New product added to inventory!");
                    System.out.println("Product: " + productName);
                    System.out.println("Quantity: " + quantity);
                    System.out.println("Individual Price: 0.0");
                }

                orders.remove(i);

                return;
            }
        }

        System.out.println("Pending order ID not found!");
    }

    public static void resetInventory() {

        System.out.print("Are you sure you want to reset inventory? (yes/no): ");
        String answer = input.next();

        if (answer.equalsIgnoreCase("yes")) {

            for (int i = 0; i < products.size(); i++) {
                products.get(i).quantity = 0;
            }

            System.out.println("Inventory reset successfully!");

        } else {

            System.out.println("Inventory reset cancelled.");
        }
    }

    public static void displayAllItems() {

        if (products.isEmpty()) {
            System.out.println("Inventory is empty!");
            return;
        }

        System.out.println("\n===== COMPLETE INVENTORY =====");

        double grandTotal = 0;
        int totalQuantity = 0;

        for (int i = 0; i < products.size(); i++) {

            Product p = products.get(i);

            double totalValue = p.quantity * p.price;

            System.out.println("\nProduct: " + p.name);
            System.out.println("Quantity: " + p.quantity);
            System.out.println("Individual Price: " + p.price);
            System.out.println("Total Stock Value: " + totalValue);

            totalQuantity += p.quantity;
            grandTotal += totalValue;
        }

        System.out.println("\n==============================");
        System.out.println("Total Items Quantity: " + totalQuantity);
        System.out.println("Grand Total Stock Value: " + grandTotal);
    }

    public static void saveData() {

        try {

            PrintWriter writer = new PrintWriter(new FileWriter(fileName));

            writer.println("NEXT|" + nextOrderID);

            for (int i = 0; i < products.size(); i++) {

                Product p = products.get(i);

                writer.println("P|" + p.name + "|"
                        + p.quantity + "|" + p.price);
            }

            for (int i = 0; i < orders.size(); i++) {

                StockOrder o = orders.get(i);

                writer.println("O|" + o.orderID + "|"
                        + o.productName + "|"
                        + o.quantity + "|" + o.supplier);
            }

            writer.close();

            System.out.println("Data saved successfully!");

        } catch (IOException e) {

            System.out.println("Error saving data!");
            System.out.println(e.getMessage());
        }
    }

    public static void loadData() {

        File file = new File(fileName);

        if (!file.exists()) {

            System.out.println("No saved data found.");
            System.out.println("Creating new inventory...");

            products.add(new Product("Shirts", 10, 2000));
            products.add(new Product("Pants", 15, 3000));
            products.add(new Product("Dresses", 20, 4000));
            products.add(new Product("Jackets", 25, 5000));

            return;
        }

        try {

            BufferedReader reader = new BufferedReader(new FileReader(file));

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|");

                if (data[0].equals("NEXT")) {

                    nextOrderID = Integer.parseInt(data[1]);

                } else if (data[0].equals("P")) {

                    String name = data[1];
                    int quantity = Integer.parseInt(data[2]);
                    double price = Double.parseDouble(data[3]);

                    products.add(new Product(name, quantity, price));

                } else if (data[0].equals("O")) {

                    int id = Integer.parseInt(data[1]);
                    String productName = data[2];
                    int quantity = Integer.parseInt(data[3]);
                    String supplier = data[4];

                    orders.add(new StockOrder(
                            id, productName, quantity, supplier));
                }
            }

            reader.close();

            System.out.println("Saved data loaded successfully!");

        } catch (IOException | NumberFormatException e) {

            System.out.println("Error loading saved data!");
            System.out.println(e.getMessage());
        }
    }
}
