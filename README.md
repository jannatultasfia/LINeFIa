# LINeFIa — Desktop E-Commerce Application

LINeFIa is a Java-based desktop shopping application built with **Java Swing**. It provides a graphical shopping experience with product browsing, cart management, checkout, order tracking, customer accounts, and administrator tools.

## Features

### Customer Features
- Browse products and explore product categories
- Search products and filter by category
- View product information and available stock
- Add products to the shopping cart
- Update quantities, remove items, or clear the cart
- Register, sign in, and manage account details
- Complete checkout with delivery information
- View personal order history, invoices, and order status
- Track order progress through the order status interface

### Payment Options
The checkout interface includes the following payment methods:
- Credit/debit card
- bKash
- Nagad
- Cash on Delivery (COD)

> **Important:** The payment classes in this project demonstrate application-level payment handling. They are not connected to real payment gateways or banks. Do not enter real card, wallet, or transaction credentials.

### Administrator Features
- Add, edit, and delete products
- Manage customer and administrator accounts
- Reset user passwords
- View orders
- Update order status

## Technology Stack

- **Language:** Java
- **GUI:** Java Swing
- **Architecture:** Object-oriented, package-based structure
- **Collections:** Java Collections Framework

## Project Structure

```text
LINeFIa/
├── Main.java
├── gui/
│   ├── CartPanel.java
│   ├── CheckoutPanel.java
│   ├── MainFrame.java
│   ├── OrderTrackingBar.java
│   ├── ProductPanel.java
│   ├── UITheme.java
│   └── UserManagementPanel.java
├── model/
│   ├── CartItem.java
│   ├── Money.java
│   ├── Order.java
│   ├── Product.java
│   ├── Shipping.java
│   ├── User.java
│   └── Validator.java
├── payment/
│   ├── BkashPayment.java
│   ├── CardPayment.java
│   ├── CashOnDelivery.java
│   ├── MobileWalletPayment.java
│   ├── NagadPayment.java
│   └── PaymentMethod.java
└── service/
    ├── ProductService.java
    └── ShoppingCart.java
```

## Requirements

- JDK 8 or later
- Windows, macOS, or Linux
- A terminal or Java IDE (such as Visual Studio Code, IntelliJ IDEA, or Eclipse)

Verify that Java is installed:

```bash
java -version
javac -version
```

## How to Run

### 1. Download and Extract the Project

Extract `LINeFIa-main.zip`, then open the extracted `LINeFIa-main` folder in Visual Studio Code.

### 2. Open the Terminal

Make sure the terminal is at the project root — the folder containing `Main.java`.

### 3. Compile the Source Files

**Windows PowerShell:**

```powershell
$files = Get-ChildItem -Path . -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
......
javac -d . Main.java gui/*.java model/*.java payment/*.java service/*.java
```

**macOS / Linux:**

```bash
mkdir -p out
javac -d out $(find . -name "*.java")
```

### 4. Run the Application

```bash
java -cp out Main
......
java Main
```

If compilation succeeds, the LINeFIa desktop application window will open.

## Demo Administrator Account

The current source code initializes a sample administrator account:

| Field | Demo Value |
|---|---|
| Username | `tasfia` |
| Password | `tasfiaboss142` |

This is a demonstration account defined in the source code. Change the credentials before distributing the application. Do not use this setup for a production system.

## Data and Security Notes

- Product, user, and order data are held in application memory by the current implementation.
- Data changes are not saved to a database or permanent storage. They are reset when the application is restarted.
- This project is a desktop application prototype and does not currently provide a production backend, persistent database, or live payment gateway integration.
- The sample administrator credentials are hard-coded in the source code. This is not suitable for production use.

## Future Improvements

- Add persistent storage with a database such as MySQL or PostgreSQL
- Integrate verified payment gateway APIs
- Improve authentication and password security
- Add automated tests and application logging
- Package the application as an executable installer

## License

No license file was included in the supplied project archive. Add a `LICENSE` file before publishing or redistributing the project.

---

**LINeFIa** — A Java Swing E-Commerce Application.
