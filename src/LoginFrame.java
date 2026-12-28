import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * LoginFrame.java - GUI for Owner Login and Registration.
 * Clean, standard Swing components with clear, visible buttons.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);

    public LoginFrame() {
        setTitle("Smart Inventory - Login");
        setSize(400, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // Header Title
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(30, 41, 59));
        JLabel titleLabel = new JLabel("Smart Inventory System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Center Input Form
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        txtUsername.setText("admin"); // Default
        txtPassword.setText("123");

        formPanel.add(userLabel);
        formPanel.add(txtUsername);
        formPanel.add(passLabel);
        formPanel.add(txtPassword);

        // High-contrast, clearly visible buttons
        JButton btnLogin = new JButton("Log In");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(new Color(219, 234, 254)); // Soft light blue
        btnLogin.setForeground(new Color(30, 64, 175));   // Dark bold blue text (100% visible)
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createLineBorder(new Color(96, 165, 250), 1));

        JButton btnRegister = new JButton("Create Account");
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRegister.setBackground(new Color(209, 250, 229)); // Soft light green
        btnRegister.setForeground(new Color(6, 95, 70));     // Dark bold green text (100% visible)
        btnRegister.setFocusPainted(false);
        btnRegister.setBorder(BorderFactory.createLineBorder(new Color(52, 211, 153), 1));

        formPanel.add(btnLogin);
        formPanel.add(btnRegister);
        add(formPanel, BorderLayout.CENTER);

        // Events
        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> handleRegister());
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT name FROM users WHERE username = ? AND password = ?")) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String ownerName = rs.getString("name");
                    JOptionPane.showMessageDialog(this, "Login Successful! Welcome, " + ownerName + ".");
                    new MainFrame(ownerName).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Username or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Connection Error! Check .env file.\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        JTextField regName = new JTextField();
        JTextField regUser = new JTextField();
        JPasswordField regPass = new JPasswordField();

        Object[] fields = {
            "Store Owner Name:", regName,
            "Choose Username:", regUser,
            "Choose Password:", regPass
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Create New Owner Account", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = regName.getText().trim();
            String user = regUser.getText().trim();
            String pass = new String(regPass.getPassword()).trim();

            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required to register!");
                return;
            }

            try (Connection con = DB.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO users (username, password, name) VALUES (?, ?, ?)")) {

                ps.setString(1, user);
                ps.setString(2, pass);
                ps.setString(3, name);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Account created successfully! You can now log in.");
                txtUsername.setText(user);
                txtPassword.setText(pass);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Registration Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
