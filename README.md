# Nile.com — Event-Driven Shopping Simulation

**Course:** CNT 4714 – Enterprise Computing | Spring 2026  
**Author:** Joshua Khooba  
**Language:** Java (Swing GUI)

---

## Overview

Nile.com is a Java desktop application that simulates an e-commerce shopping experience. Built as an event-driven enterprise simulation, the app lets a user search for items by ID, add them to a cart (up to 5 items), apply quantity-based discounts, calculate tax, and finalize a checkout — all logged to a running `transactions.csv` file.

Key features:
- Inventory lookup from `inventory.csv`
- Dynamic discount tiers based on quantity ordered
- Live cart with subtotal, tax (6%), and grand total
- Transaction logging with timestamps
- Full Swing GUI with search, add, delete, checkout, and new order controls

---

## Screenshots

### Application Launch
![App Launch](Screenshots/Screenshot%202026-02-01%20at%204.30.30%20PM.png)

### Searching for an Item
![Item Search](Screenshots/Screenshot%202026-02-01%20at%204.31.17%20PM.png)

### Adding Items to Cart
![Add to Cart](Screenshots/Screenshot%202026-02-01%20at%204.32.03%20PM.png)

### Cart with Multiple Items
![Cart View](Screenshots/Screenshot%202026-02-01%20at%204.32.42%20PM.png)

### Checkout Summary
![Checkout](Screenshots/Screenshot%202026-02-01%20at%204.34.58%20PM.png)

---

## Project Structure

```
Project 1/
├── Source Code Folder/
│   ├── NileDotCom.java       # Main application class
│   └── inventory.csv         # Product inventory data
├── transactions.csv           # Auto-generated transaction log
└── Screenshots/               # UI screenshots
```

---

## Requirements

- Java JDK 8 or higher
- No external libraries required — uses standard Java SE (`javax.swing`, `java.awt`, `java.io`)

---

## How to Download

```bash
git clone https://github.com/joshuakhooba/nile-dotcom-shopping-sim.git
cd nile-dotcom-shopping-sim
```

---

## How to Compile & Run

1. Navigate to the source folder:
   ```bash
   cd "Source Code Folder"
   ```

2. Compile:
   ```bash
   javac NileDotCom.java
   ```

3. Run (make sure `inventory.csv` is in the same directory):
   ```bash
   java NileDotCom
   ```

---

## How to Use

1. **Enter an Item ID** in the Item ID field and click **Search** to look up the item.
2. **Enter a Quantity** and click **Add to Cart** to add the item.
3. Repeat up to 5 times — a discount is automatically applied based on quantity.
4. Click **Checkout** to finalize and log the transaction.
5. Click **New Order** to reset and start over, or **Exit** to close.

> A `transactions.csv` file will be created (or appended to) in the working directory each time you check out.

---

## Discount Tiers

| Quantity | Discount |
|----------|----------|
| 1–4      | 0%       |
| 5–9      | 10%      |
| 10–14    | 15%      |
| 15+      | 20%      |
