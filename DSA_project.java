package com.mycompany.dsa_project;

import java.util.ArrayList;
import java.awt.*;
import java.awt.event.*;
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

    static ArrayList<Product> products = new ArrayList<>();
    static ArrayList<StockOrder> orders = new ArrayList<>();

    static int nextOrderID = 1;
    static String fileName = "inventory.txt";

    static JFrame frame;
    static JTextArea output;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            loadData();
            createGUI();
        });
    }

    static void createGUI() {
        frame = new JFrame("Clothing Inventory System");
        frame.setSize(850, 550);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                exitSystem();
            }
        });

        JLabel heading = new JLabel(
                "CLOTHING INVENTORY SYSTEM",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 5));

        frame.add(heading, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 5, 5));

        buttons.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] names = {
            "View Total Stock",
            "View Individual Product Stock",
            "View Total Stock Value",
            "Place Stock Order",
            "View Pending Orders",
            "Receive Stock Order",
            "Reset Inventory",
            "Display All Inventory Items",
            "Remove Stock Items",
            "Exit"
        };

        for (int i = 0; i < names.length; i++) {
            JButton button = new JButton(names[i]);

            final int choice = i;

            button.addActionListener(e -> handleChoice(choice));
            buttons.add(button);
        }

        frame.add(buttons, BorderLayout.WEST);

        output = new JTextArea();
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 15));
        output.setMargin(new Insets(15, 15, 15, 15));

        frame.add(new JScrollPane(output), BorderLayout.CENTER);

        displayAllItems();

        frame.setVisible(true);
    }

    static void handleChoice(int choice) {
        switch (choice) {
            case 0:
                viewTotalStock();
                break;

            case 1:
                viewProductStock();
                break;

            case 2:
                calculateStockValue();
                break;

            case 3:
                placeOrder();
                break;

            case 4:
                viewPendingOrders();
                break;

            case 5:
                receiveOrder();
                break;

            case 6:
                resetInventory();
                break;

            case 7:
                displayAllItems();
                break;

            case 8:
                removeStock();
                break;

            case 9:
                exitSystem();
                break;
        }
    }

    static String ask(String message) {
        String value = JOptionPane.showInputDialog(frame, message);

        if (value == null) {
            return null;
        }

        value = value.trim();

        if (value.length() == 0 || value.indexOf('|') != -1) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Enter a non-empty value without |.");

            return null;
        }

        return value;
    }

    static Integer askNumber(String message) {
        String value = ask(message);

        if (value == null) {
            return null;
        }

        try {
            int number = Integer.parseInt(value);

            if (number > 0) {
                return number;
            }

        } catch (NumberFormatException e) {
        }

        JOptionPane.showMessageDialog(
                frame,
                "Enter a positive whole number.");

        return null;
    }

    static void viewTotalStock() {
        int total = 0;

        for (int i = 0; i < products.size(); i++) {
            total += products.get(i).quantity;
        }

        output.setText("Total Stock Quantity: " + total);
    }

    static void viewProductStock() {
        String name = ask("Enter product name:");

        if (name == null) {
            return;
        }

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);

            if (p.name.equalsIgnoreCase(name)) {
                output.setText(
                        "===== PRODUCT DETAILS =====\n\n"
                        + "Product: " + p.name
                        + "\nQuantity: " + p.quantity
                        + "\nIndividual Price: " + p.price
                        + "\nTotal Stock Value: "
                        + (p.quantity * p.price));

                return;
            }
        }

        output.setText("Product not found!");
    }

    static void calculateStockValue() {
        double total = 0;

        for (int i = 0; i < products.size(); i++) {
            total += products.get(i).quantity
                    * products.get(i).price;
        }

        output.setText("Total Stock Value: " + total);
    }

    static void placeOrder() {
        String name = ask("Enter product name:");

        if (name == null) {
            return;
        }

        Integer quantity = askNumber("Enter order quantity:");

        if (quantity == null) {
            return;
        }

        String supplier = ask("Enter supplier name:");

        if (supplier == null) {
            return;
        }

        orders.add(new StockOrder(
                nextOrderID, name, quantity, supplier));

        output.setText(
                "Order placed successfully!\nOrder ID: "
                + nextOrderID);

        nextOrderID++;

        saveData();
    }

    static void viewPendingOrders() {
        if (orders.isEmpty()) {
            output.setText("No pending orders!");
            return;
        }

        String result = "===== PENDING ORDERS =====\n";

        for (int i = 0; i < orders.size(); i++) {
            StockOrder o = orders.get(i);

            result += "\nOrder ID: " + o.orderID
                    + "\nProduct: " + o.productName
                    + "\nQuantity: " + o.quantity
                    + "\nSupplier: " + o.supplier
                    + "\nStatus: Pending\n";
        }

        output.setText(result);
    }

    static void receiveOrder() {
        Integer id = askNumber("Enter Order ID:");

        if (id == null) {
            return;
        }

        for (int i = 0; i < orders.size(); i++) {
            StockOrder o = orders.get(i);

            if (o.orderID == id) {

                for (int j = 0; j < products.size(); j++) {
                    Product p = products.get(j);

                    if (p.name.equalsIgnoreCase(o.productName)) {
                        p.quantity += o.quantity;

                        orders.remove(i);
                        saveData();

                        output.setText(
                                "Order received successfully!"
                                + "\nUpdated " + p.name
                                + " quantity: " + p.quantity);

                        return;
                    }
                }

                products.add(new Product(
                        o.productName, o.quantity, 0));

                orders.remove(i);
                saveData();

                output.setText(
                        "New product added to inventory!"
                        + "\nProduct: " + o.productName
                        + "\nQuantity: " + o.quantity
                        + "\nIndividual Price: 0.0");

                return;
            }
        }

        output.setText("Pending order ID not found!");
    }

    static void resetInventory() {
        int answer = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to reset inventory?",
                "Reset Inventory",
                JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {

            for (int i = 0; i < products.size(); i++) {
                products.get(i).quantity = 0;
            }

            saveData();

            output.setText("Inventory reset successfully!");

        } else {
            output.setText("Inventory reset cancelled.");
        }
    }

    static void displayAllItems() {
        if (products.isEmpty()) {
            output.setText("Inventory is empty!");
            return;
        }

        String result = "===== COMPLETE INVENTORY =====\n";

        double grandTotal = 0;
        int totalQuantity = 0;

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);

            double totalValue = p.quantity * p.price;

            result += "\nProduct: " + p.name
                    + "\nQuantity: " + p.quantity
                    + "\nIndividual Price: " + p.price
                    + "\nTotal Stock Value: " + totalValue
                    + "\n";

            totalQuantity += p.quantity;
            grandTotal += totalValue;
        }

        result += "\nTotal Items Quantity: " + totalQuantity
                + "\nGrand Total Stock Value: " + grandTotal;

        output.setText(result);
        output.setCaretPosition(0);
    }

    static void removeStock() {
        String name = ask("Enter product name:");

        if (name == null) {
            return;
        }

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);

            if (p.name.equalsIgnoreCase(name)) {
                Integer quantity = askNumber(
                        "Enter quantity to remove:");

                if (quantity == null) {
                    return;
                }

                if (quantity > p.quantity) {
                    output.setText("Not enough stock!");
                    return;
                }

                p.quantity -= quantity;

                saveData();

                output.setText(
                        "Stock removed successfully!"
                        + "\nProduct: " + p.name
                        + "\nRemaining Quantity: " + p.quantity);
                return;
            }
        }

        output.setText("Product not found!");
    }

    static void exitSystem() {
        saveData();
        frame.dispose();
    }
    public static void saveData() {
        try {
            PrintWriter writer = new PrintWriter(
                    new FileWriter(fileName));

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

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Error saving data: " + e.getMessage());
        }
    }

    public static void loadData() {
        File file = new File(fileName);

        if (!file.exists()) {

            products.add(new Product("Shirts", 10, 2000));
            products.add(new Product("Pants", 15, 3000));
            products.add(new Product("Dresses", 20, 4000));
            products.add(new Product("Jackets", 25, 5000));

            return;
        }

        try {
            BufferedReader reader = new BufferedReader(
                    new FileReader(file));

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|");

                if (data[0].equals("NEXT")) {

                    nextOrderID = Integer.parseInt(data[1]);

                } else if (data[0].equals("P")) {

                    String name = data[1];
                    int quantity = Integer.parseInt(data[2]);
                    double price = Double.parseDouble(data[3]);

                    products.add(new Product(
                            name, quantity, price));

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

        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Error loading data: " + e.getMessage());
        }
    }
}
