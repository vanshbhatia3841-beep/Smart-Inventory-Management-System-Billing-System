import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * MainFrame.java - Central Application Window.
 * Designed with high-contrast, clearly visible buttons and clean fonts.
 */
public class MainFrame extends JFrame {

    private final String ownerName;

    // --- Tab 1: Billing Components ---
    private final JComboBox<String> comboItems = new JComboBox<>();
    private final JTextField txtBillQty = new JTextField("1", 5);
    private final JLabel lblAvailableStock = new JLabel("Stock: 0 | SP: ₹0.00");
    private final DefaultTableModel cartModel = new DefaultTableModel(new String[]{"Item Name", "Price (SP)", "Quantity", "Subtotal"}, 0);
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel lblGrandTotal = new JLabel("Grand Total: ₹ 0.00");
    private final ArrayList<CartItem> cartList = new ArrayList<>();

    // --- Tab 2: Inventory Components ---
    private final JTextField txtItemName = new JTextField(12);
    private final JTextField txtItemQty = new JTextField(6);
    private final JTextField txtItemCP = new JTextField(6);
    private final JTextField txtItemSP = new JTextField(6);
    private final DefaultTableModel invModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Quantity", "Cost Price (CP)", "Selling Price (SP)", "Profit / Unit"}, 0);
    private final JTable invTable = new JTable(invModel);

    // --- Tab 3: Daily Sales Components ---
    private final DefaultTableModel salesModel = new DefaultTableModel(new String[]{"Item Name", "Quantity", "Cost Price", "Selling Price", "Total Revenue", "Total Cost", "Profit"}, 0);
    private final JTable salesTable = new JTable(salesModel);
    private final JLabel lblTotalProfit = new JLabel("TOTAL PROFIT: ₹ 0.00");

    public MainFrame(String ownerName) {
        this.ownerName = ownerName;

        setTitle("Smart Inventory & Billing System - Owner: " + ownerName);
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 41, 59));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel brand = new JLabel("Smart Inventory Management System");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(Color.WHITE);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightHeader.setBackground(new Color(30, 41, 59));
        JLabel userBadge = new JLabel("Logged in as: " + ownerName);
        userBadge.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userBadge.setForeground(new Color(203, 213, 225));

        // High-contrast visible Log Out button
        JButton btnLogout = new JButton("Log Out");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setBackground(new Color(254, 226, 226)); // Soft light red
        btnLogout.setForeground(new Color(185, 28, 28));   // Dark red text (100% visible)
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createLineBorder(new Color(239, 68, 68), 1));
        btnLogout.setPreferredSize(new Dimension(85, 28));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        rightHeader.add(userBadge);
        rightHeader.add(btnLogout);
        header.add(brand, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Center: 3 Clean Tabs (No broken emojis)
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("Customer Billing (POS)", buildBillingTab());
        tabs.addTab("Inventory Management", buildInventoryTab());
        tabs.addTab("Daily Sales & Excel Report", buildSalesTab());

        tabs.addChangeListener(e -> {
            int sel = tabs.getSelectedIndex();
            if (sel == 0) loadItemCombo();
            else if (sel == 1) loadInventoryTable();
            else if (sel == 2) loadDailySalesTable();
        });

        add(tabs, BorderLayout.CENTER);

        // Initial Data Load
        loadItemCombo();
        loadInventoryTable();
        loadDailySalesTable();
    }

    // =========================================================================
    // TAB 1: CUSTOMER BILLING & PRINT BILL (EXIT FLOW)
    // =========================================================================
    private JPanel buildBillingTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Top: Selection bar
        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
        selectPanel.setBorder(BorderFactory.createTitledBorder("Select Items to Bill"));

        selectPanel.add(new JLabel("Product:"));
        comboItems.setPreferredSize(new Dimension(200, 28));
        comboItems.addActionListener(e -> updateStockDisplay());
        selectPanel.add(comboItems);

        selectPanel.add(new JLabel("Quantity:"));
        txtBillQty.setPreferredSize(new Dimension(60, 28));
        selectPanel.add(txtBillQty);

        lblAvailableStock.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAvailableStock.setForeground(new Color(30, 64, 175));
        selectPanel.add(lblAvailableStock);

        // High-contrast Add to Cart button
        JButton btnAddToCart = new JButton("+ Add to Cart");
        btnAddToCart.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAddToCart.setBackground(new Color(219, 234, 254)); // Soft light blue
        btnAddToCart.setForeground(new Color(30, 64, 175));   // Dark royal blue text (100% visible)
        btnAddToCart.setFocusPainted(false);
        btnAddToCart.setBorder(BorderFactory.createLineBorder(new Color(96, 165, 250), 1));
        btnAddToCart.setPreferredSize(new Dimension(120, 30));
        btnAddToCart.addActionListener(e -> addToCart());
        selectPanel.add(btnAddToCart);

        panel.add(selectPanel, BorderLayout.NORTH);

        // Center: Cart Table
        cartTable.setRowHeight(24);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // Bottom: Total & Checkout/Print Exit Button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        bottomPanel.setBorder(BorderFactory.createEtchedBorder());

        JButton btnRemove = new JButton("Remove Item");
        btnRemove.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRemove.setBackground(new Color(241, 245, 249));
        btnRemove.setForeground(new Color(51, 65, 85));
        btnRemove.setFocusPainted(false);
        btnRemove.addActionListener(e -> removeFromCart());
        bottomPanel.add(btnRemove);

        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblGrandTotal.setForeground(new Color(16, 185, 129));
        bottomPanel.add(lblGrandTotal);

        // High-contrast Checkout & Print button
        JButton btnExitPrint = new JButton("Print Bill & Checkout (Exit)");
        btnExitPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnExitPrint.setBackground(new Color(209, 250, 229)); // Soft light green
        btnExitPrint.setForeground(new Color(6, 95, 70));     // Dark emerald green text (100% visible)
        btnExitPrint.setFocusPainted(false);
        btnExitPrint.setBorder(BorderFactory.createLineBorder(new Color(52, 211, 153), 2));
        btnExitPrint.setPreferredSize(new Dimension(230, 36));
        btnExitPrint.addActionListener(e -> checkoutAndPrintBill());
        bottomPanel.add(btnExitPrint);

        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadItemCombo() {
        comboItems.removeAllItems();
        try (Connection con = DB.getConnection();
             ResultSet rs = con.createStatement().executeQuery("SELECT name FROM items ORDER BY name ASC")) {
            while (rs.next()) {
                comboItems.addItem(rs.getString("name"));
            }
        } catch (Exception ignored) {}
        updateStockDisplay();
    }

    private void updateStockDisplay() {
        String name = (String) comboItems.getSelectedItem();
        if (name == null) {
            lblAvailableStock.setText("Stock: 0 | SP: ₹0.00");
            return;
        }

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT quantity, selling_price FROM items WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblAvailableStock.setText(String.format("Available Stock: %d | SP: ₹%.2f",
                            rs.getInt("quantity"), rs.getDouble("selling_price")));
                }
            }
        } catch (Exception ignored) {}
    }

    private void addToCart() {
        String name = (String) comboItems.getSelectedItem();
        if (name == null) return;

        int qty;
        try {
            qty = Integer.parseInt(txtBillQty.getText().trim());
            if (qty <= 0) throw new Exception();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive quantity.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT id, cost_price, selling_price, quantity FROM items WHERE name = ?")) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                double cp = rs.getDouble("cost_price");
                double sp = rs.getDouble("selling_price");
                int stock = rs.getInt("quantity");

                // Check already in cart
                int inCart = 0;
                for (CartItem ci : cartList) {
                    if (ci.id == id) inCart += ci.qty;
                }

                if (inCart + qty > stock) {
                    JOptionPane.showMessageDialog(this, String.format("Insufficient Stock! Available: %d (In Cart: %d)", stock, inCart), "Stock Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                cartList.add(new CartItem(id, name, cp, sp, qty));
                refreshCartTable();
                txtBillQty.setText("1");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding item: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row >= 0 && row < cartList.size()) {
            cartList.remove(row);
            refreshCartTable();
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item from the cart table to remove.");
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        double grand = 0;
        for (CartItem ci : cartList) {
            double sub = ci.sp * ci.qty;
            cartModel.addRow(new Object[]{ci.name, String.format("%.2f", ci.sp), ci.qty, String.format("%.2f", sub)});
            grand += sub;
        }
        lblGrandTotal.setText(String.format("Grand Total: ₹ %.2f", grand));
    }

    private void checkoutAndPrintBill() {
        if (cartList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The cart is empty! Please add items first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DB.getConnection()) {
            con.setAutoCommit(false); // ACID Transaction

            StringBuilder receipt = new StringBuilder();
            receipt.append("=========================================\n");
            receipt.append("         SMART INVENTORY - BILL          \n");
            receipt.append("Date: ").append(LocalDate.now()).append("\n");
            receipt.append("Owner / Cashier: ").append(ownerName).append("\n");
            receipt.append("-----------------------------------------\n");
            receipt.append(String.format("%-18s %5s %7s %8s\n", "Item", "Qty", "Price", "Total"));
            receipt.append("-----------------------------------------\n");

            double grandTotal = 0;

            for (CartItem ci : cartList) {
                // 1. Deduct stock in items table
                try (PreparedStatement psUpdate = con.prepareStatement("UPDATE items SET quantity = quantity - ? WHERE id = ?")) {
                    psUpdate.setInt(1, ci.qty);
                    psUpdate.setInt(2, ci.id);
                    psUpdate.executeUpdate();
                }

                // 2. Insert into sales table
                double rev = ci.sp * ci.qty;
                double cost = ci.cp * ci.qty;
                double profit = rev - cost;

                try (PreparedStatement psSale = con.prepareStatement(
                        "INSERT INTO sales (item_name, quantity, cost_price, selling_price, total_revenue, total_cost, profit, sale_date) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                    psSale.setString(1, ci.name);
                    psSale.setInt(2, ci.qty);
                    psSale.setDouble(3, ci.cp);
                    psSale.setDouble(4, ci.sp);
                    psSale.setDouble(5, rev);
                    psSale.setDouble(6, cost);
                    psSale.setDouble(7, profit);
                    psSale.setDate(8, Date.valueOf(LocalDate.now()));
                    psSale.executeUpdate();
                }

                receipt.append(String.format("%-18s %5d %7.2f %8.2f\n",
                        ci.name.length() > 18 ? ci.name.substring(0, 15) + "..." : ci.name,
                        ci.qty, ci.sp, rev));
                grandTotal += rev;
            }

            con.commit(); // Transaction committed

            receipt.append("-----------------------------------------\n");
            receipt.append(String.format("GRAND TOTAL:                   ₹ %8.2f\n", grandTotal));
            receipt.append("=========================================\n");
            receipt.append("       Thank you for shopping with us!    \n");

            // 3. Update everyday Excel sheet
            createDailyExcel();

            // 4. Show Bill Receipt Dialog with Print Capability
            showPrintReceiptDialog(receipt.toString());

            // Clear Cart and Refresh UI
            cartList.clear();
            refreshCartTable();
            loadItemCombo();
            loadInventoryTable();
            loadDailySalesTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Checkout Transaction Failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showPrintReceiptDialog(String receiptText) {
        JDialog dialog = new JDialog(this, "Customer Bill Receipt", true);
        dialog.setSize(440, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JTextArea area = new JTextArea(receiptText);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnPrint = new JButton("Print Receipt");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnPrint.setBackground(new Color(219, 234, 254));
        btnPrint.setForeground(new Color(30, 64, 175));
        btnPrint.setFocusPainted(false);
        btnPrint.setBorder(BorderFactory.createLineBorder(new Color(96, 165, 250), 1));
        btnPrint.setPreferredSize(new Dimension(120, 32));
        btnPrint.addActionListener(e -> {
            try {
                area.print(); // Standard Java Print Service
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Print Error: " + ex.getMessage());
            }
        });

        JButton btnClose = new JButton("Done");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnClose.setBackground(new Color(241, 245, 249));
        btnClose.setForeground(new Color(51, 65, 85));
        btnClose.setFocusPainted(false);
        btnClose.setPreferredSize(new Dimension(80, 32));
        btnClose.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnPrint);
        btnPanel.add(btnClose);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // =========================================================================
    // TAB 2: INVENTORY MANAGEMENT (Add, View, Delete items)
    // =========================================================================
    private JPanel buildInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Add Item Form
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Add New Inventory Item"));

        form.add(new JLabel("Item Name:"));
        form.add(txtItemName);
        form.add(new JLabel("Qty:"));
        form.add(txtItemQty);
        form.add(new JLabel("Cost Price (CP):"));
        form.add(txtItemCP);
        form.add(new JLabel("Selling Price (SP):"));
        form.add(txtItemSP);

        JButton btnAdd = new JButton("+ Add Item");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(new Color(209, 250, 229));
        btnAdd.setForeground(new Color(6, 95, 70));
        btnAdd.setFocusPainted(false);
        btnAdd.setBorder(BorderFactory.createLineBorder(new Color(52, 211, 153), 1));
        btnAdd.setPreferredSize(new Dimension(100, 28));
        btnAdd.addActionListener(e -> addItem());
        form.add(btnAdd);

        panel.add(form, BorderLayout.NORTH);

        // Inventory Table
        invTable.setRowHeight(24);
        panel.add(new JScrollPane(invTable), BorderLayout.CENTER);

        // Bottom Controls
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnDelete = new JButton("Delete Selected Item");
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDelete.setBackground(new Color(254, 226, 226));
        btnDelete.setForeground(new Color(185, 28, 28));
        btnDelete.setFocusPainted(false);
        btnDelete.setBorder(BorderFactory.createLineBorder(new Color(239, 68, 68), 1));
        btnDelete.setPreferredSize(new Dimension(160, 30));
        btnDelete.addActionListener(e -> deleteItem());

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRefresh.setBackground(new Color(241, 245, 249));
        btnRefresh.setForeground(new Color(51, 65, 85));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setPreferredSize(new Dimension(85, 30));
        btnRefresh.addActionListener(e -> loadInventoryTable());

        bottom.add(btnDelete);
        bottom.add(btnRefresh);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void addItem() {
        String name = txtItemName.getText().trim();
        String qtyStr = txtItemQty.getText().trim();
        String cpStr = txtItemCP.getText().trim();
        String spStr = txtItemSP.getText().trim();

        if (name.isEmpty() || qtyStr.isEmpty() || cpStr.isEmpty() || spStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields to add an item.");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            double cp = Double.parseDouble(cpStr);
            double sp = Double.parseDouble(spStr);

            try (Connection con = DB.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO items (name, quantity, cost_price, selling_price) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, name);
                ps.setInt(2, qty);
                ps.setDouble(3, cp);
                ps.setDouble(4, sp);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Item '" + name + "' added successfully!");
            txtItemName.setText("");
            txtItemQty.setText("");
            txtItemCP.setText("");
            txtItemSP.setText("");

            loadInventoryTable();
            loadItemCombo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding item: " + ex.getMessage());
        }
    }

    private void deleteItem() {
        int row = invTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table to delete.");
            return;
        }

        int id = (Integer) invModel.getValueAt(row, 0);
        String name = (String) invModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete item: " + name + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DB.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM items WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadInventoryTable();
                loadItemCombo();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting item: " + ex.getMessage());
            }
        }
    }

    private void loadInventoryTable() {
        invModel.setRowCount(0);
        try (Connection con = DB.getConnection();
             ResultSet rs = con.createStatement().executeQuery("SELECT * FROM items ORDER BY id ASC")) {
            while (rs.next()) {
                double cp = rs.getDouble("cost_price");
                double sp = rs.getDouble("selling_price");
                double profitUnit = sp - cp;

                invModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        String.format("%.2f", cp),
                        String.format("%.2f", sp),
                        String.format("%.2f", profitUnit)
                });
            }
        } catch (Exception ignored) {}
    }

    // =========================================================================
    // TAB 3: DAILY SALES & EXCEL REPORT (CP, SP, Qty, Item Name, Profit, Total Profit)
    // =========================================================================
    private JPanel buildSalesTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Top Info & Excel Button
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        top.add(new JLabel("Daily Sales Report for: " + LocalDate.now()));

        JButton btnOpenExcel = new JButton("Open Daily Excel Sheet (.csv)");
        btnOpenExcel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnOpenExcel.setBackground(new Color(209, 250, 229));
        btnOpenExcel.setForeground(new Color(6, 95, 70));
        btnOpenExcel.setFocusPainted(false);
        btnOpenExcel.setBorder(BorderFactory.createLineBorder(new Color(52, 211, 153), 1));
        btnOpenExcel.setPreferredSize(new Dimension(220, 32));
        btnOpenExcel.addActionListener(e -> {
            File f = createDailyExcel();
            if (f != null && f.exists()) {
                try {
                    Desktop.getDesktop().open(f); // Launches Microsoft Excel
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Excel file saved at: " + f.getAbsolutePath());
                }
            }
        });
        top.add(btnOpenExcel);

        JButton btnRefresh = new JButton("Refresh Report");
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRefresh.setBackground(new Color(241, 245, 249));
        btnRefresh.setForeground(new Color(51, 65, 85));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setPreferredSize(new Dimension(120, 32));
        btnRefresh.addActionListener(e -> loadDailySalesTable());
        top.add(btnRefresh);

        panel.add(top, BorderLayout.NORTH);

        // Center Table
        salesTable.setRowHeight(24);
        panel.add(new JScrollPane(salesTable), BorderLayout.CENTER);

        // Bottom Summary: Total Profit
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        lblTotalProfit.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalProfit.setForeground(new Color(16, 185, 129));
        bottom.add(lblTotalProfit);

        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void loadDailySalesTable() {
        salesModel.setRowCount(0);
        double totalProfit = 0;

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM sales WHERE sale_date = ?")) {
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double profit = rs.getDouble("profit");
                totalProfit += profit;

                salesModel.addRow(new Object[]{
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        String.format("%.2f", rs.getDouble("cost_price")),
                        String.format("%.2f", rs.getDouble("selling_price")),
                        String.format("%.2f", rs.getDouble("total_revenue")),
                        String.format("%.2f", rs.getDouble("total_cost")),
                        String.format("%.2f", profit)
                });
            }
        } catch (Exception ignored) {}

        lblTotalProfit.setText(String.format("TOTAL PROFIT: ₹ %.2f", totalProfit));
    }

    private File createDailyExcel() {
        String fileName = "Daily_Sales_" + LocalDate.now() + ".csv";
        File file = new File(fileName);

        try (FileWriter fw = new FileWriter(file)) {
            fw.write("Item Name,Quantity,Cost Price (CP),Selling Price (SP),Total Revenue,Total Cost,Profit\n");

            double totalProfit = 0;
            double totalRevenue = 0;
            double totalCost = 0;
            int totalQty = 0;

            try (Connection con = DB.getConnection();
                 PreparedStatement ps = con.prepareStatement("SELECT * FROM sales WHERE sale_date = ?")) {
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String name = rs.getString("item_name");
                    int qty = rs.getInt("quantity");
                    double cp = rs.getDouble("cost_price");
                    double sp = rs.getDouble("selling_price");
                    double rev = rs.getDouble("total_revenue");
                    double cost = rs.getDouble("total_cost");
                    double profit = rs.getDouble("profit");

                    totalQty += qty;
                    totalRevenue += rev;
                    totalCost += cost;
                    totalProfit += profit;

                    fw.write(String.format("\"%s\",%d,%.2f,%.2f,%.2f,%.2f,%.2f\n",
                            name, qty, cp, sp, rev, cost, profit));
                }
            }

            fw.write("\n");
            fw.write(String.format("TOTAL,%d,,,%.2f,%.2f,%.2f\n", totalQty, totalRevenue, totalCost, totalProfit));
            fw.write(String.format("TOTAL PROFIT,,,,,,%.2f\n", totalProfit));

            return file;
        } catch (Exception e) {
            System.out.println("Excel export error: " + e.getMessage());
            return null;
        }
    }

    private static class CartItem {
        int id;
        String name;
        double cp;
        double sp;
        int qty;

        CartItem(int id, String name, double cp, double sp, int qty) {
            this.id = id;
            this.name = name;
            this.cp = cp;
            this.sp = sp;
            this.qty = qty;
        }
    }
}
