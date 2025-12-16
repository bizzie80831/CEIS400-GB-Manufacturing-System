import javax.swing.*;

public class GBMain {
    public static void main(String[] args) {
        // Initialize the application
        System.out.println("Welcome to the GB Manufacturing Equipment Management System!");

        // Test the database connection
        if (!DBConnect.testConnection()) {
            System.err.println("Failed to connect to database. Application will exit.");
            JOptionPane.showMessageDialog(null, 
                "Unable to connect to the database.\nPlease check your connection settings.", 
                "Database Connection Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Create and display the login screen (GUI)
        SwingUtilities.invokeLater(() -> {
            new DepotStaffLoginScreen().setVisible(true);
        });
    }
}
