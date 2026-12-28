import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;

/**
 * DB.java - Handles Database Connection and Initialization using JDBC.
 * Reads connection settings dynamically from the local .env file.
 */
public class DB {
    private static final HashMap<String, String> env = new HashMap<>();

    // Read .env file at startup
    static {
        loadEnv();
    }

    public static void loadEnv() {
        File file = new File(".env");
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    String[] parts = line.split("=", 2);
                    if (parts.length == 2) {
                        env.put(parts[0].trim(), parts[1].trim());
                    }
                }
            } catch (Exception e) {
                System.out.println("Note: Error reading .env: " + e.getMessage());
            }
        }
    }

    public static String get(String key, String defaultValue) {
        String val = env.get(key);
        return (val != null && !val.isEmpty()) ? val : defaultValue;
    }

    // Step 1 & 2 of JDBC: Load driver and establish Connection
    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String host = get("DB_HOST", "localhost");
        String port = get("DB_PORT", "3306");
        String name = get("DB_NAME", "smart_inventory");
        String user = get("DB_USER", "root");
        String pass = get("DB_PASSWORD", "");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + name + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        return DriverManager.getConnection(url, user, pass);
    }

    // Automatically create database and tables if they do not exist
    public static void initDatabase() {
        String host = get("DB_HOST", "localhost");
        String port = get("DB_PORT", "3306");
        String name = get("DB_NAME", "smart_inventory");
        String user = get("DB_USER", "root");
        String pass = get("DB_PASSWORD", "");

        try {
            // 1. Create database if not exists
            String rootUrl = "jdbc:mysql://" + host + ":" + port + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            try (Connection conn = DriverManager.getConnection(rootUrl, user, pass);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + name);
            } catch (Exception ignored) {}

            // 2. Create tables
            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {

                // Users table
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "username VARCHAR(50) UNIQUE NOT NULL, " +
                        "password VARCHAR(50) NOT NULL, " +
                        "name VARCHAR(100) NOT NULL)");

                // Items table (Inventory)
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS items (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "name VARCHAR(100) NOT NULL, " +
                        "quantity INT NOT NULL DEFAULT 0, " +
                        "cost_price DOUBLE NOT NULL DEFAULT 0.0, " +
                        "selling_price DOUBLE NOT NULL DEFAULT 0.0)");

                // Sales table (Daily Records)
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS sales (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "item_name VARCHAR(100) NOT NULL, " +
                        "quantity INT NOT NULL, " +
                        "cost_price DOUBLE NOT NULL, " +
                        "selling_price DOUBLE NOT NULL, " +
                        "total_revenue DOUBLE NOT NULL, " +
                        "total_cost DOUBLE NOT NULL, " +
                        "profit DOUBLE NOT NULL, " +
                        "sale_date DATE NOT NULL)");

                // Seed sample user if empty
                stmt.executeUpdate("INSERT INTO users (username, password, name) VALUES ('admin', '123', 'Store Owner') " +
                        "ON DUPLICATE KEY UPDATE username=username");

                // Seed sample items if empty
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM items");
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate("INSERT INTO items (name, quantity, cost_price, selling_price) VALUES " +
                            "('Wireless Mouse', 30, 250.0, 450.0), " +
                            "('Gaming Keyboard', 15, 1100.0, 1850.0), " +
                            "('USB-C Cable', 50, 80.0, 199.0), " +
                            "('Notebook A5', 80, 45.0, 90.0)");
                }
            }
        } catch (Exception e) {
            System.out.println("Database auto-init notice: " + e.getMessage());
        }
    }
}
