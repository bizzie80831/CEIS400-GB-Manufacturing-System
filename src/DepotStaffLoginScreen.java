import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * This class represents the login screen for depot staff.
 * It authenticates the user and transitions to the main window upon successful login.
 */
public class DepotStaffLoginScreen extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JButton loginButton;
    
    // Color scheme matching GBMainWindow
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);

    public DepotStaffLoginScreen() {
        setTitle("GB Manufacturing - Login");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(0, 0));
        
        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        JLabel titleLabel = new JLabel("GB Manufacturing");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Staff Login Portal");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(PRIMARY_COLOR);
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(subtitleLabel);
        
        headerPanel.add(titlePanel);

        // Center Panel for form
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(BACKGROUND_COLOR);
        centerPanel.setBorder(new EmptyBorder(30, 50, 30, 50));
        
        // Username field
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setMaximumSize(new Dimension(350, 35));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Password field
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setMaximumSize(new Dimension(350, 35));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Status label
        statusLabel = new JLabel("");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 13));
        statusLabel.setForeground(DANGER_COLOR);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Login button
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setBackground(PRIMARY_COLOR);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setOpaque(true);
        loginButton.setPreferredSize(new Dimension(350, 45));
        loginButton.setMaximumSize(new Dimension(350, 45));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(PRIMARY_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(PRIMARY_COLOR);
            }
        });
        
        centerPanel.add(userLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        centerPanel.add(usernameField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(passLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        centerPanel.add(passwordField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(statusLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(loginButton);

        // Adding panels to frame
        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        setVisible(true);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("⚠ Please enter username and password.");
            return;
        }

        // Disable login button during authentication
        loginButton.setEnabled(false);
        loginButton.setText("Authenticating...");
        statusLabel.setText("");

        // Try authenticating as depot staff first
        DepotStaffService depotStaffService = new DepotStaffService();
        DepotStaff depotStaff = depotStaffService.authenticate(username, password);

        if (depotStaff != null) {
            // Open GBMainWindow and pass warehouse, role, and name info
            new GBMainWindow(depotStaff.getWarehouse(), depotStaff.getRole(), depotStaff.getName()).setVisible(true);
            dispose(); // Close login screen
        } else {
            // Try authenticating as maintenance employee
            MaintenanceEmployee employee = authenticateMaintenanceEmployee(username, password);
            
            if (employee != null) {
                // Open MaintenanceEmployeeWindow (mobile-style interface)
                new MaintenanceEmployeeWindow(employee.getEmployeeID(), employee.getName());
                dispose(); // Close login screen
            } else {
                statusLabel.setText("✖ Invalid username or password.");
                loginButton.setEnabled(true);
                loginButton.setText("Login");
                passwordField.setText(""); // Clear password field
            }
        }
    }
    
    private MaintenanceEmployee authenticateMaintenanceEmployee(String username, String password) {
        String query = "SELECT employeeID, name, email, credentials FROM MaintenanceEmployee " +
                      "WHERE username = ? AND password = ?";
        
        try (java.sql.Connection conn = DBConnect.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            java.sql.ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new MaintenanceEmployee(
                    rs.getInt("employeeID"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("credentials")
                );
            }
        } catch (java.sql.SQLException e) {
            System.err.println("Error authenticating maintenance employee: " + e.getMessage());
        }
        
        return null;
    }

    public static void main(String[] args) {
        new DepotStaffLoginScreen();
    }
}
