# Smart Inventory Management & Billing System

A Java Swing desktop application for small shops to manage stock, bill customers and track daily profit, using MySQL through JDBC.

Built as a college project for Advanced Java (CSH305C / CSH306C).

## Features

- **Owner login and registration**
- **Customer billing (POS):** add items to a cart, with a stock availability check
- **Checkout:** deducts stock, records the sale and shows a printable receipt
- **Inventory management:** add and delete items, and see the profit per unit
- **Daily sales report:** quantity, cost, revenue and profit for today's sales
- **CSV export:** open the day's report in Excel

## Tech Stack

- Java (Swing)
- MySQL
- JDBC with MySQL Connector/J 8.4.0

## Project Structure

```
├── src/
│   ├── Main.java          # Entry point
│   ├── DB.java            # Database connection and setup
│   ├── LoginFrame.java    # Login and registration window
│   └── MainFrame.java     # Billing, inventory and sales tabs
├── lib/
│   └── mysql-connector-j-8.4.0.jar
├── database_setup.sql     # Database schema and sample data
├── .env.example           # Sample database settings
└── run.bat                # Compiles (first run) and starts the app
```

## Getting Started

### Prerequisites

- JDK 8 or later (`java` and `javac` available in PATH)
- MySQL Server, running

### Setup

1. Clone or download this repository.
2. Copy `.env.example` to `.env` and enter your MySQL details:

   ```
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=smart_inventory
   DB_USER=root
   DB_PASSWORD=your_password
   ```

3. The app creates the database and tables on startup. You can also run `database_setup.sql` manually in MySQL.

### Run

**Windows:** double-click `run.bat`.

`run.bat` compiles only if `bin\Main.class` is missing. After changing the code, delete the `bin` folder and run it again.

**Linux / macOS:**

```bash
mkdir -p bin
javac -encoding UTF-8 -cp "lib/mysql-connector-j-8.4.0.jar" -d bin src/*.java
java -cp "lib/mysql-connector-j-8.4.0.jar:bin" Main
```

### Default Login

| Username | Password |
|----------|----------|
| `admin`  | `123`    |

## Limitations

This is a learning project. Passwords are stored as plain text and the default login is weak, so it is not suitable for real business use as it is.

## Author

**Vansh Bhatia**
B.Tech CSE, Manav Rachna University, Faridabad
