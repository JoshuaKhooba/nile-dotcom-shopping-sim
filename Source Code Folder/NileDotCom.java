/* Name: Joshua Khooba>
 Course: CNT 4714 – Spring 2026
 Assignment title: Project 1 – An Event-driven Enterprise Simulation
 Date: Sunday February 1, 2026
*/

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class NileDotCom extends JFrame {
    // Constants
    private static final int MAX_ITEMS = 5;
    private static final double TAX_RATE = 0.06;
    private static final String INVENTORY_FILE = "inventory.csv";
    private static final String TRANSACTION_FILE = "transactions.csv";
    
    // GUI Components
    private JTextField itemIdField;
    private JTextField quantityField;
    private JTextArea itemDetailsArea;
    private JTextArea cartArea;
    private JLabel itemNumberLabel;
    private JLabel quantityLabel;
    private JLabel detailsLabel;
    private JLabel subtotalTextLabel;
    private JLabel subtotalLabel;
    private JLabel cartTitleLabel;
    private JButton searchButton;
    private JButton addButton;
    private JButton deleteButton;
    private JButton checkoutButton;
    private JButton newOrderButton;
    private JButton exitButton;
    
    // Data structures
    private ArrayList<InventoryItem> inventory;
    private ArrayList<CartItem> cart;
    private int currentItemNumber;
    private double subtotal;
    private InventoryItem currentItem;
    private int currentQuantity;
    private boolean orderComplete;
    
    // Formatter
    private DecimalFormat currencyFormat = new DecimalFormat("$#,##0.00");
    private DecimalFormat percentFormat = new DecimalFormat("0%");
    
    public NileDotCom() {
        super("Nile.Com - SPRING 2026");
        
        // Initialize data structures
        inventory = new ArrayList<>();
        cart = new ArrayList<>();
        currentItemNumber = 1;
        subtotal = 0.0;
        currentItem = null;
        currentQuantity = 0;
        orderComplete = false;
        
        // Load inventory
        loadInventory();
        
        // Setup GUI
        setupGUI();
        
        // Set frame properties
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void setupGUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);
        
        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        
        // Top Panel - Input Area (Dark Gray)
        JPanel inputPanel = createInputPanel();
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        
        // Center Panel - Shopping Cart (Black)
        JPanel cartPanel = createCartPanel();
        mainPanel.add(cartPanel, BorderLayout.CENTER);
        
        // Bottom Panel - Buttons (Brown)
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(64, 64, 64)); // Dark gray
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.EAST;
        
        // Item ID Label (Yellow)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        itemNumberLabel = new JLabel("Enter item ID for Item #1:");
        itemNumberLabel.setFont(new Font("Arial", Font.BOLD, 16));
        itemNumberLabel.setForeground(new Color(255, 255, 102)); // Yellow
        panel.add(itemNumberLabel, gbc);
        
        // Item ID Field
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        itemIdField = new JTextField(30);
        itemIdField.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(itemIdField, gbc);
        
        // Quantity Label (Yellow)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        quantityLabel = new JLabel("Enter quantity for Item #1:");
        quantityLabel.setFont(new Font("Arial", Font.BOLD, 16));
        quantityLabel.setForeground(new Color(255, 255, 102)); // Yellow
        panel.add(quantityLabel, gbc);
        
        // Quantity Field
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        quantityField = new JTextField(30);
        quantityField.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(quantityField, gbc);
        
        // Details Label (Cyan)
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        detailsLabel = new JLabel("Details for Item #1:");
        detailsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        detailsLabel.setForeground(new Color(102, 204, 255)); // Cyan
        panel.add(detailsLabel, gbc);
        
        // Details Field (displays item info)
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JTextField detailsField = new JTextField(30);
        detailsField.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsField.setEditable(false);
        detailsField.setBackground(Color.WHITE);
        panel.add(detailsField, gbc);
        
        // Store reference to details field for updates
        itemDetailsArea = new JTextArea(1, 30);
        itemDetailsArea.setFont(new Font("Arial", Font.PLAIN, 14));
        itemDetailsArea.setEditable(false);
        itemDetailsArea.setLineWrap(false);
        itemDetailsArea.setBackground(Color.WHITE);
        // Replace the text field with the text area
        panel.remove(detailsField);
        gbc.gridx = 1;
        panel.add(itemDetailsArea, gbc);
        
        // Subtotal Label (Cyan)
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        subtotalTextLabel = new JLabel("Current Subtotal for 0 item(s):");
        subtotalTextLabel.setFont(new Font("Arial", Font.BOLD, 16));
        subtotalTextLabel.setForeground(new Color(102, 204, 255)); // Cyan
        panel.add(subtotalTextLabel, gbc);
        
        // Subtotal Value
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        subtotalLabel = new JLabel("$0.00");
        subtotalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        subtotalLabel.setForeground(Color.BLACK);
        subtotalLabel.setOpaque(true);
        subtotalLabel.setBackground(Color.WHITE);
        subtotalLabel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        panel.add(subtotalLabel, gbc);
        
        return panel;
    }
    
    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Title Label (Red)
        cartTitleLabel = new JLabel("Your Shopping Cart Currently Contains 0 Item(s)", JLabel.CENTER);
        cartTitleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        cartTitleLabel.setForeground(Color.RED);
        cartTitleLabel.setOpaque(true);
        cartTitleLabel.setBackground(Color.BLACK);
        cartTitleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(cartTitleLabel, BorderLayout.NORTH);
        
        // Shopping Cart Area (White text area on black)
        cartArea = new JTextArea(10, 60);
        cartArea.setEditable(false);
        cartArea.setFont(new Font("Arial", Font.PLAIN, 14));
        cartArea.setBackground(Color.WHITE);
        cartArea.setForeground(Color.BLACK);
        JScrollPane cartScroll = new JScrollPane(cartArea);
        cartScroll.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        panel.add(cartScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(139, 90, 43)); // Brown
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        // Title Label
        JLabel titleLabel = new JLabel("USER CONTROLS", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(255, 255, 102)); // Yellow
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Buttons Grid
        JPanel buttonsGrid = new JPanel(new GridLayout(3, 2, 15, 15));
        buttonsGrid.setBackground(new Color(139, 90, 43)); // Brown
        buttonsGrid.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Search Button - White background, black text
        searchButton = new JButton("Search For Item #1");
        searchButton.setFont(new Font("Arial", Font.BOLD, 16));
        searchButton.setBackground(Color.WHITE);
        searchButton.setForeground(Color.BLACK);
        searchButton.setFocusPainted(false);
        searchButton.setOpaque(true);
        searchButton.setContentAreaFilled(true);
        searchButton.setBorderPainted(true);
        searchButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        searchButton.addActionListener(e -> searchForItem());
        
        // Add Button - White background, black text (same as other buttons)
        addButton = new JButton("Add Item #1 To Cart");
        addButton.setFont(new Font("Arial", Font.BOLD, 16));
        addButton.setBackground(Color.WHITE);
        addButton.setForeground(Color.BLACK);
        addButton.setEnabled(false);
        addButton.setFocusPainted(false);
        addButton.setOpaque(true);
        addButton.setContentAreaFilled(true);
        addButton.setBorderPainted(true);
        addButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        addButton.addActionListener(e -> addItemToCart());
        
        // Delete Button - White background
        deleteButton = new JButton("Delete Last Item From Cart");
        deleteButton.setFont(new Font("Arial", Font.BOLD, 16));
        deleteButton.setBackground(Color.WHITE);
        deleteButton.setForeground(Color.BLACK);
        deleteButton.setEnabled(false);
        deleteButton.setFocusPainted(false);
        deleteButton.setOpaque(true);
        deleteButton.setContentAreaFilled(true);
        deleteButton.setBorderPainted(true);
        deleteButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        deleteButton.addActionListener(e -> deleteLastItem());
        
        // Checkout Button - White background
        checkoutButton = new JButton("Check Out");
        checkoutButton.setFont(new Font("Arial", Font.BOLD, 16));
        checkoutButton.setBackground(Color.WHITE);
        checkoutButton.setForeground(Color.BLACK);
        checkoutButton.setEnabled(false);
        checkoutButton.setFocusPainted(false);
        checkoutButton.setOpaque(true);
        checkoutButton.setContentAreaFilled(true);
        checkoutButton.setBorderPainted(true);
        checkoutButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        checkoutButton.addActionListener(e -> checkout());
        
        // New Order Button - White background
        newOrderButton = new JButton("Empty Cart - Start A New Order");
        newOrderButton.setFont(new Font("Arial", Font.BOLD, 16));
        newOrderButton.setBackground(Color.WHITE);
        newOrderButton.setForeground(Color.BLACK);
        newOrderButton.setFocusPainted(false);
        newOrderButton.setOpaque(true);
        newOrderButton.setContentAreaFilled(true);
        newOrderButton.setBorderPainted(true);
        newOrderButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        newOrderButton.addActionListener(e -> newOrder());
        
        // Exit Button - White background
        exitButton = new JButton("Exit (Close App)");
        exitButton.setFont(new Font("Arial", Font.BOLD, 16));
        exitButton.setBackground(Color.WHITE);
        exitButton.setForeground(Color.BLACK);
        exitButton.setFocusPainted(false);
        exitButton.setOpaque(true);
        exitButton.setContentAreaFilled(true);
        exitButton.setBorderPainted(true);
        exitButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        exitButton.addActionListener(e -> System.exit(0));
        
        buttonsGrid.add(searchButton);
        buttonsGrid.add(addButton);
        buttonsGrid.add(deleteButton);
        buttonsGrid.add(checkoutButton);
        buttonsGrid.add(newOrderButton);
        buttonsGrid.add(exitButton);
        
        panel.add(buttonsGrid, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadInventory() {
        try (BufferedReader br = new BufferedReader(new FileReader(INVENTORY_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                InventoryItem item = parseInventoryLine(line);
                if (item != null) {
                    inventory.add(item);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error loading inventory file: " + e.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private InventoryItem parseInventoryLine(String line) {
        try {
            // Split by comma but preserve quoted strings
            String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            
            if (parts.length >= 5) {
                String id = parts[0].trim();
                String description = parts[1].trim().replaceAll("\"", "");
                boolean inStock = Boolean.parseBoolean(parts[2].trim());
                int quantity = Integer.parseInt(parts[3].trim());
                double price = Double.parseDouble(parts[4].trim());
                
                return new InventoryItem(id, description, inStock, quantity, price);
            }
        } catch (Exception e) {
            System.err.println("Error parsing line: " + line);
        }
        return null;
    }
    
    private void searchForItem() {
        String itemId = itemIdField.getText().trim();
        String quantityStr = quantityField.getText().trim();
        
        // Validate inputs
        if (itemId.isEmpty() || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both Item ID and Quantity",
                "Input Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a positive quantity",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid quantity",
                "Input Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Search for item in inventory
        InventoryItem item = findInventoryItem(itemId);
        
        if (item == null) {
            JOptionPane.showMessageDialog(this,
                "Item ID \"" + itemId + "\" not found in inventory.",
                "Item Not Found",
                JOptionPane.ERROR_MESSAGE);
            itemIdField.setText("");
            quantityField.setText("");
            updateSubtotalLabel(); // Reset to current cart size
            return;
        }
        
        if (!item.inStock) {
            JOptionPane.showMessageDialog(this,
                "Sorry... item \"" + item.description + "\" is currently out of stock.\n" +
                "Please try another item.",
                "Item Out of Stock",
                JOptionPane.WARNING_MESSAGE);
            itemIdField.setText("");
            quantityField.setText("");
            updateSubtotalLabel(); // Reset to current cart size
            return;
        }
        
        if (quantity > item.quantity) {
            JOptionPane.showMessageDialog(this,
                "Insufficient stock. Only " + item.quantity + " on hand. " +
                "Please reduce quantity.",
                "Insufficient Stock",
                JOptionPane.WARNING_MESSAGE);
            quantityField.setText("");
            updateSubtotalLabel(); // Reset to current cart size
            return;
        }
        
        // Item found and available
        currentItem = item;
        currentQuantity = quantity;
        
        // Update details label for the current item being searched
        detailsLabel.setText("Details for Item #" + currentItemNumber + ":");
        
        // Display item details
        displayItemDetails(item, quantity);
        
        // Update subtotal label to show current cart size + 1 pending item
        subtotalTextLabel.setText("Order subtotal for " + currentItemNumber + " item(s):");
        
        // Update button states
        searchButton.setEnabled(false);
        addButton.setEnabled(true);
        addButton.setText("Add Item #" + currentItemNumber + " To Cart");
    }
    
    private void displayItemDetails(InventoryItem item, int quantity) {
        double discount = calculateDiscount(quantity);
        double itemTotal = item.price * quantity * (1 - discount);
        
        StringBuilder details = new StringBuilder();
        details.append(String.format("Item %d - SKU: %s, Desc: \"%s\", Price Ea. %s, Qty: %d, Total: %s",
            currentItemNumber,
            item.id,
            item.description,
            currencyFormat.format(item.price),
            quantity,
            currencyFormat.format(itemTotal)));
        
        itemDetailsArea.setText(details.toString());
        
        // Update subtotal label to show current cart items (not including the pending item yet)
        updateSubtotalLabel();
    }
    
    private void addItemToCart() {
        if (currentItem == null) return;
        
        // Check if cart is full
        if (cart.size() >= MAX_ITEMS) {
            JOptionPane.showMessageDialog(this,
                "Cart is full. Maximum " + MAX_ITEMS + " items allowed.",
                "Cart Full",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Add to cart
        double discount = calculateDiscount(currentQuantity);
        double itemTotal = currentItem.price * currentQuantity * (1 - discount);
        
        CartItem cartItem = new CartItem(
            currentItemNumber,
            currentItem.id,
            currentItem.description,
            currentItem.price,
            currentQuantity,
            discount,
            itemTotal
        );
        
        cart.add(cartItem);
        subtotal += itemTotal;
        
        // Update cart display
        updateCartDisplay();
        
        // Update subtotal
        updateSubtotalLabel();
        
        // Keep item details showing the item that was just added (don't clear)
        // The details area will continue to show the last item added to cart
        
        // Reset for next item
        currentItemNumber++;
        currentItem = null;
        currentQuantity = 0;
        
        itemIdField.setText("");
        quantityField.setText("");
        itemIdField.setEnabled(true);
        quantityField.setEnabled(true);
        
        // Update labels with new item number
        itemNumberLabel.setText("Enter item ID for Item #" + currentItemNumber + ":");
        quantityLabel.setText("Enter quantity for Item #" + currentItemNumber + ":");
        detailsLabel.setText("Details for Item #" + (currentItemNumber - 1) + ":");
        
        // Update button states
        searchButton.setEnabled(true);
        searchButton.setText("Search For Item #" + currentItemNumber);
        addButton.setEnabled(false);
        addButton.setText("Add Item #" + currentItemNumber + " To Cart");
        deleteButton.setEnabled(true);
        checkoutButton.setEnabled(true);
        
        // Check if cart is full
        if (cart.size() >= MAX_ITEMS) {
            searchButton.setEnabled(false);
            itemIdField.setEnabled(false);
            quantityField.setEnabled(false);
        }
    }
    
    private void deleteLastItem() {
        if (cart.isEmpty()) return;
        
        // Remove last item
        CartItem lastItem = cart.remove(cart.size() - 1);
        subtotal -= lastItem.total;
        currentItemNumber--;
        
        // Update displays
        updateCartDisplay();
        updateSubtotalLabel();
        
        // Update labels with corrected item number
        itemNumberLabel.setText("Enter item ID for Item #" + currentItemNumber + ":");
        quantityLabel.setText("Enter quantity for Item #" + currentItemNumber + ":");
        
        // If cart is not empty, show details of the last item still in cart
        if (!cart.isEmpty()) {
            CartItem lastInCart = cart.get(cart.size() - 1);
            detailsLabel.setText("Details for Item #" + lastInCart.itemNumber + ":");
            itemDetailsArea.setText(String.format("Item %d - SKU: %s, Desc: \"%s\", Price Ea. %s, Qty: %d, Total: %s",
                lastInCart.itemNumber,
                lastInCart.id,
                lastInCart.description,
                currencyFormat.format(lastInCart.price),
                lastInCart.quantity,
                currencyFormat.format(lastInCart.total)));
        } else {
            // Cart is empty, reset details
            detailsLabel.setText("Details for Item #1:");
            itemDetailsArea.setText("");
        }
        
        // Update button states
        searchButton.setEnabled(true);
        searchButton.setText("Search For Item #" + currentItemNumber);
        addButton.setText("Add Item #" + currentItemNumber + " To Cart");
        itemIdField.setEnabled(true);
        quantityField.setEnabled(true);
        
        if (cart.isEmpty()) {
            deleteButton.setEnabled(false);
            checkoutButton.setEnabled(false);
        }
    }
    
    private void checkout() {
        if (cart.isEmpty()) return;
        
        // Calculate totals
        double taxAmount = subtotal * TAX_RATE;
        double total = subtotal + taxAmount;
        
        // Get current date/time
        Date now = new Date();
        SimpleDateFormat invoiceDateFormat = new SimpleDateFormat("MMMM dd, yyyy, h:mm:ssa z");
        SimpleDateFormat transactionIdFormat = new SimpleDateFormat("ddMMyyyyHHmmss");
        
        String invoiceDate = invoiceDateFormat.format(now);
        String transactionId = transactionIdFormat.format(now);
        
        // Create invoice matching the exact format from screenshot
        StringBuilder invoice = new StringBuilder();
        invoice.append("Date: ").append(invoiceDate).append("\n\n");
        invoice.append("Number of line items: ").append(cart.size()).append("\n\n");
        invoice.append("Item# / ID / Title / Price / Qty / Disc % / Subtotal:\n\n");
        
        // List items in format: 1. ID "Title" $Price Qty Disc% $Subtotal
        int itemNum = 1;
        for (CartItem item : cart) {
            invoice.append(String.format("%d. %s \"%s\" %s %d %s %s\n",
                itemNum++,
                item.id,
                item.description,
                currencyFormat.format(item.price),
                item.quantity,
                percentFormat.format(item.discount),
                currencyFormat.format(item.total)));
        }
        
        invoice.append("\n\n");
        invoice.append("Order subtotal:  ").append(currencyFormat.format(subtotal)).append("\n\n");
        invoice.append("Tax rate:        6%\n\n");
        invoice.append("Tax amount:      ").append(currencyFormat.format(taxAmount)).append("\n\n");
        invoice.append("ORDER TOTAL:     ").append(currencyFormat.format(total)).append("\n\n");
        invoice.append("Thanks for shopping at Nile Dot Com!");
        
        // Show invoice
        JTextArea invoiceArea = new JTextArea(invoice.toString());
        invoiceArea.setEditable(false);
        invoiceArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(invoiceArea);
        scrollPane.setPreferredSize(new Dimension(550, 450));
        
        JOptionPane.showMessageDialog(this,
            scrollPane,
            "Nile Dot Com - FINAL INVOICE",
            JOptionPane.INFORMATION_MESSAGE);
        
        // Write to transaction file
        writeTransaction(transactionId, now);
        
        // Clear cart and reset for new order
        cart.clear();
        currentItemNumber = 1;
        subtotal = 0.0;
        currentItem = null;
        currentQuantity = 0;
        orderComplete = false;
        
        // Clear displays
        itemDetailsArea.setText("");
        cartArea.setText("");
        itemIdField.setText("");
        quantityField.setText("");
        
        // Update labels back to item #1
        itemNumberLabel.setText("Enter item ID for Item #1:");
        quantityLabel.setText("Enter quantity for Item #1:");
        detailsLabel.setText("Details for Item #1:");
        cartTitleLabel.setText("Your Shopping Cart Currently Contains 0 Item(s)");
        updateSubtotalLabel();
        
        // Enable inputs for next order
        itemIdField.setEnabled(true);
        quantityField.setEnabled(true);
        
        // Reset buttons
        searchButton.setEnabled(true);
        searchButton.setText("Search For Item #1");
        addButton.setEnabled(false);
        addButton.setText("Add Item #1 To Cart");
        deleteButton.setEnabled(false);
        checkoutButton.setEnabled(false);
    }
    
    private void writeTransaction(String transactionId, Date date) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TRANSACTION_FILE, true))) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss z");
            
            String dateStr = dateFormat.format(date);
            String timeStr = timeFormat.format(date);
            
            for (CartItem item : cart) {
                // Format: transactionID, date, time, itemID, description, quantity, price, discount, subtotal, orderSubtotal
                pw.printf("%s, %s, %s, %s, \"%s\", %d, %s, %s, %s, %s%n",
                    transactionId,
                    dateStr,
                    timeStr,
                    item.id,
                    item.description,
                    item.quantity,
                    currencyFormat.format(item.price),
                    percentFormat.format(item.discount),
                    currencyFormat.format(item.total),
                    currencyFormat.format(subtotal));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error writing transaction: " + e.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void newOrder() {
        // Clear everything
        cart.clear();
        currentItemNumber = 1;
        subtotal = 0.0;
        currentItem = null;
        currentQuantity = 0;
        orderComplete = false;
        
        // Clear displays
        itemDetailsArea.setText("");
        cartArea.setText("");
        itemIdField.setText("");
        quantityField.setText("");
        
        // Update labels back to item #1
        itemNumberLabel.setText("Enter item ID for Item #1:");
        quantityLabel.setText("Enter quantity for Item #1:");
        detailsLabel.setText("Details for Item #1:");
        cartTitleLabel.setText("Your Shopping Cart Currently Contains 0 Item(s)");
        updateSubtotalLabel();
        
        // Enable inputs
        itemIdField.setEnabled(true);
        quantityField.setEnabled(true);
        
        // Reset buttons
        searchButton.setEnabled(true);
        searchButton.setText("Search For Item #1");
        addButton.setEnabled(false);
        addButton.setText("Add Item #1 To Cart");
        deleteButton.setEnabled(false);
        checkoutButton.setEnabled(false);
    }
    
    private void updateCartDisplay() {
        StringBuilder cartText = new StringBuilder();
        for (CartItem item : cart) {
            cartText.append(String.format("Item %d - SKU: %s, Desc: \"%s\", Price Ea. %s, Qty: %d, Total: %s\n",
                item.itemNumber,
                item.id,
                item.description,
                currencyFormat.format(item.price),
                item.quantity,
                currencyFormat.format(item.total)));
        }
        cartArea.setText(cartText.toString());
        
        // Update cart title label
        cartTitleLabel.setText("Your Shopping Cart Currently Contains " + cart.size() + " Item(s)");
    }
    
    private void updateSubtotalLabel() {
        subtotalLabel.setText(currencyFormat.format(subtotal));
        subtotalTextLabel.setText("Order subtotal for " + cart.size() + " item(s):");
    }
    
    private InventoryItem findInventoryItem(String id) {
        for (InventoryItem item : inventory) {
            if (item.id.equals(id)) {
                return item;
            }
        }
        return null;
    }
    
    private double calculateDiscount(int quantity) {
        if (quantity >= 15) {
            return 0.20;
        } else if (quantity >= 10) {
            return 0.15;
        } else if (quantity >= 5) {
            return 0.10;
        } else {
            return 0.0;
        }
    }
    
    // Inner classes
    class InventoryItem {
        String id;
        String description;
        boolean inStock;
        int quantity;
        double price;
        
        InventoryItem(String id, String description, boolean inStock, int quantity, double price) {
            this.id = id;
            this.description = description;
            this.inStock = inStock;
            this.quantity = quantity;
            this.price = price;
        }
    }
    
    class CartItem {
        int itemNumber;
        String id;
        String description;
        double price;
        int quantity;
        double discount;
        double total;
        
        CartItem(int itemNumber, String id, String description, double price,
                int quantity, double discount, double total) {
            this.itemNumber = itemNumber;
            this.id = id;
            this.description = description;
            this.price = price;
            this.quantity = quantity;
            this.discount = discount;
            this.total = total;
        }
    }
    
    public static void main(String[] args) {
        // Set cross-platform look and feel to ensure button colors work
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            NileDotCom app = new NileDotCom();
            app.setVisible(true);
        });
    }
}