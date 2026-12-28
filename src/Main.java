import javax.swing.*;

/**
 * Main.java - Application Entry Point.
 */
public class Main {
    public static void main(String[] args) {
        // Set native look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Ensure database & tables exist
        new Thread(DB::initDatabase).start();

        // Launch Login Window on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
