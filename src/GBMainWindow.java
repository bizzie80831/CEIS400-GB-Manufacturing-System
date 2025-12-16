import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GBMainWindow extends JFrame {

    private String warehouse;
    private String userRole;  // WAREHOUSE_STAFF or UPPER_MANAGEMENT
    private String userName;
    
    // Color scheme
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color INFO_COLOR = new Color(142, 68, 173);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);

    public GBMainWindow(String warehouse, String userRole, String userName) {
        this.warehouse = warehouse;
        this.userRole = userRole;
        this.userName = userName;

        setTitle("GB Manufacturing Equipment Management System");
        setSize(1100, 650); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        
        // Center Panel with buttons
        JPanel centerPanel = createCenterPanel();
        
        // Footer Panel
        JPanel footerPanel = createFooterPanel();
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(PRIMARY_COLOR);
        
        JLabel titleLabel = new JLabel("GB Manufacturing");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Equipment Management System");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel warehouseLabel = new JLabel("📍 Location: " + warehouse);
        warehouseLabel.setFont(new Font("Arial", Font.BOLD, 16));
        warehouseLabel.setForeground(new Color(241, 196, 15));
        warehouseLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        warehouseLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        String roleDisplay = "UPPER_MANAGEMENT".equals(userRole) ? "Upper Management" : "Warehouse Staff";
        JLabel userLabel = new JLabel("👤 " + userName + " (" + roleDisplay + ")");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(new Color(236, 240, 241));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        userLabel.setBorder(new EmptyBorder(5, 0, 0, 0));
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(subtitleLabel);
        titlePanel.add(warehouseLabel);
        titlePanel.add(userLabel);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        
        // Notification bell button on the right (Warehouse Staff only)
        if ("WAREHOUSE_STAFF".equals(userRole)) {
            JButton notificationButton = createNotificationBellButton();
            headerPanel.add(notificationButton, BorderLayout.EAST);
        }
        
        return headerPanel;
    }
    
    private JButton createNotificationBellButton() {
        // Get unread notification count
        NotificationService notificationService = new NotificationService();
        String recipientType = "UPPER_MANAGEMENT".equals(userRole) ? "UpperManagement" : "WarehouseStaff";
        String recipientID = "UPPER_MANAGEMENT".equals(userRole) ? "ALL" : warehouse;
        int unreadCount = notificationService.getUnreadCount(recipientType, recipientID);
        
        // Create button with bell icon and badge
        String buttonText = unreadCount > 0 ? "🔔 " + unreadCount : "🔔";
        JButton bellButton = new JButton(buttonText);
        bellButton.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        bellButton.setForeground(Color.WHITE);
        bellButton.setBackground(unreadCount > 0 ? new Color(231, 76, 60) : new Color(52, 152, 219));
        bellButton.setFocusPainted(false);
        bellButton.setBorderPainted(false);
        bellButton.setOpaque(true);
        bellButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bellButton.setPreferredSize(new Dimension(80, 60));
        bellButton.setToolTipText(unreadCount > 0 ? unreadCount + " unread notifications" : "View notifications");
        
        // Hover effect
        Color originalBg = bellButton.getBackground();
        bellButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                bellButton.setBackground(originalBg.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                bellButton.setBackground(originalBg);
            }
        });
        
        // Click to open notifications window
        bellButton.addActionListener(e -> {
            new NotificationsWindow(warehouse, userRole, userName).setVisible(true);
        });
        
        return bellButton;
    }
    
    private JPanel createCenterPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(BACKGROUND_COLOR);
        wrapperPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        JLabel instructionLabel = new JLabel("Select an operation:");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 18));
        instructionLabel.setForeground(new Color(52, 73, 94));
        instructionLabel.setHorizontalAlignment(JLabel.CENTER);
        instructionLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        // Grid panel for buttons (2 rows, 3 columns)
        JPanel centerPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        centerPanel.setBackground(BACKGROUND_COLOR);
        
        // Create buttons
        JButton checkOutButton = createMenuButton(
            "➡ Check Out Equipment", 
            "Issue equipment to maintenance employees",
            SUCCESS_COLOR
        );
        
        JButton checkInButton = createMenuButton(
            "⬅ Check In Equipment", 
            "Return equipment from maintenance employees",
            PRIMARY_COLOR
        );
        
        JButton reportButton = createMenuButton(
            "📊 Generate Reports", 
            "View equipment usage and inventory reports",
            INFO_COLOR
        );
        
        JButton inventorySearchButton = createMenuButton(
            "📋 Manage Inventory",
            "Search equipment or add new inventory",
            new Color(230, 126, 34)
        );
        
        JButton orderEquipmentButton = createMenuButton(
            "📦 Order Equipment", 
            "Place orders for new or replacement equipment",
            new Color(231, 76, 60)
        );
        
        JButton updateStatusButton = createMenuButton(
            "⚠️ Manage Damaged Equipment", 
            "Review and update damaged equipment status",
            new Color(231, 76, 60)
        );
        
        // Get pending order count for upper management
        int pendingOrderCount = 0;
        if ("UPPER_MANAGEMENT".equals(userRole)) {
            pendingOrderCount = getPendingOrderCount();
        }
        
        String approveOrdersText = "✓ Approve Orders";
        if (pendingOrderCount > 0) {
            approveOrdersText += " (" + pendingOrderCount + ")";
        }
        
        JButton approveOrdersButton = createMenuButton(
            approveOrdersText, 
            "Review and approve equipment orders",
            new Color(46, 204, 113)
        );
        
        // Create transfer requests button with different text for upper management
        JButton transferRequestsButton;
        if ("UPPER_MANAGEMENT".equals(userRole)) {
            transferRequestsButton = createMenuButton(
                "🚚 All Transfers", 
                "View all equipment transfers across warehouses",
                new Color(52, 152, 219)
            );
        } else {
            transferRequestsButton = createMenuButton(
                "🚚 Transfer Requests", 
                "Process equipment transfer requests",
                new Color(52, 152, 219)
            );
        }

        // Set preferred size for icon card buttons
        Dimension buttonSize = new Dimension(330, 110);
        checkOutButton.setPreferredSize(buttonSize);
        checkInButton.setPreferredSize(buttonSize);
        reportButton.setPreferredSize(buttonSize);
        inventorySearchButton.setPreferredSize(buttonSize);
        orderEquipmentButton.setPreferredSize(buttonSize);
        updateStatusButton.setPreferredSize(buttonSize);
        approveOrdersButton.setPreferredSize(buttonSize);
        transferRequestsButton.setPreferredSize(buttonSize);
        
        checkOutButton.setMaximumSize(buttonSize);
        checkInButton.setMaximumSize(buttonSize);
        reportButton.setMaximumSize(buttonSize);
        inventorySearchButton.setMaximumSize(buttonSize);
        orderEquipmentButton.setMaximumSize(buttonSize);
        updateStatusButton.setMaximumSize(buttonSize);
        approveOrdersButton.setMaximumSize(buttonSize);
        transferRequestsButton.setMaximumSize(buttonSize);

        // Add buttons in grid layout based on role
        if ("UPPER_MANAGEMENT".equals(userRole)) {
            // Top row: Check Out, Check In, Generate Reports
            centerPanel.add(checkOutButton);
            centerPanel.add(checkInButton);
            centerPanel.add(reportButton);
            
            // Bottom row: Search Inventory, Approve Orders, All Transfers
            centerPanel.add(inventorySearchButton);
            centerPanel.add(approveOrdersButton);
            centerPanel.add(transferRequestsButton);
        } else {
            // Warehouse staff
            // Top row: Check Out, Check In, Search Inventory
            centerPanel.add(checkOutButton);
            centerPanel.add(checkInButton);
            centerPanel.add(inventorySearchButton);
            
            // Bottom row: Order Equipment, Transfer Requests, Update Status
            centerPanel.add(orderEquipmentButton);
            centerPanel.add(transferRequestsButton);
            centerPanel.add(updateStatusButton);
        }
        
        // Action listeners for buttons
        checkOutButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new CheckOutScreen(warehouse, userRole, userName).setVisible(true);
            }
        });

        checkInButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new CheckInScreen(warehouse, userRole, userName).setVisible(true);
            }
        });

        reportButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ReportGenerationWindow(warehouse, userRole, userName).setVisible(true);
            }
        });
        
        inventorySearchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    dispose();
                    new InventorySearchWindow(warehouse, userRole, userName).setVisible(true);
                } catch (Exception ex) {
                    System.err.println("Error opening InventorySearchWindow: " + ex.getMessage());
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, 
                        "Error opening Manage Inventory:\n" + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    // Recreate main window if error occurs
                    new GBMainWindow(warehouse, userRole, userName).setVisible(true);
                }
            }
        });
        
        orderEquipmentButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new OrderEquipmentWindow(warehouse, userRole, userName).setVisible(true);
            }
        });
        
        updateStatusButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new UpdateEquipmentStatusWindow(warehouse, userRole, userName).setVisible(true);
            }
        });
        
        approveOrdersButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new OrderApprovalWindow(warehouse, userName).setVisible(true);
            }
        });
        
        transferRequestsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Upper management sees all transfers, warehouse staff sees only their location
                boolean showAll = "UPPER_MANAGEMENT".equals(userRole);
                new TransferRequestsWindow(warehouse, showAll).setVisible(true);
            }
        });
        
        wrapperPanel.add(instructionLabel, BorderLayout.NORTH);
        wrapperPanel.add(centerPanel, BorderLayout.CENTER);
        
        return wrapperPanel;
    }
    
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(44, 62, 80));
        footerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel footerLabel = new JLabel("© 2025 GB Manufacturing - Equipment Management System v2.0");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(189, 195, 199));
        footerLabel.setHorizontalAlignment(JLabel.CENTER);
        
        // Logout button with gradient styling
        JButton logoutButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color startColor = new Color(192, 57, 43);
                Color endColor = new Color(231, 76, 60);
                GradientPaint gradient = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        
        logoutButton.setText("🚪 Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setContentAreaFilled(false);
        logoutButton.setOpaque(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.setPreferredSize(new Dimension(140, 40));
        logoutButton.setBorder(new EmptyBorder(8, 15, 8, 15));
        
        // Hover effect with shadow
        logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutButton.setBorder(new EmptyBorder(5, 12, 11, 18));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutButton.setBorder(new EmptyBorder(8, 15, 8, 15));
            }
        });
        
        // Logout action - return to login screen
        logoutButton.addActionListener(e -> {
            dispose();
            new DepotStaffLoginScreen();
        });
        
        footerPanel.add(footerLabel, BorderLayout.CENTER);
        footerPanel.add(logoutButton, BorderLayout.EAST);
        
        return footerPanel;
    }
    
    private JButton createMenuButton(String title, String description, Color bgColor) {
        // Create icon card with gradient background
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient from base color to lighter shade
                Color startColor = bgColor;
                Color endColor = new Color(
                    Math.min(255, bgColor.getRed() + 30),
                    Math.min(255, bgColor.getGreen() + 30),
                    Math.min(255, bgColor.getBlue() + 30)
                );
                GradientPaint gradient = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
                g2d.setPaint(gradient);
                
                // Draw rounded rectangle with shadow effect
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2d.dispose();
            }
        };
        
        button.setLayout(new BorderLayout(20, 10));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5),
            new EmptyBorder(20, 25, 20, 25)
        ));
        
        // Extract icon (first emoji) from title
        String icon = "";
        String buttonText = title;
        if (title.length() > 0 && Character.isHighSurrogate(title.charAt(0))) {
            icon = title.substring(0, 2);
            buttonText = title.substring(2).trim();
        } else if (title.length() > 0) {
            icon = title.substring(0, 1);
            buttonText = title.substring(1).trim();
        }
        
        // Icon label (large)
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setHorizontalAlignment(JLabel.CENTER);
        iconLabel.setVerticalAlignment(JLabel.CENTER);
        
        // Text panel
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("<html><div style='width: 200px;'>" + buttonText + "</div></html>");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel descLabel = new JLabel("<html><div style='width: 200px;'>" + description + "</div></html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        descLabel.setForeground(new Color(245, 245, 245));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        textPanel.add(titleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        textPanel.add(descLabel);
        
        button.add(iconLabel, BorderLayout.WEST);
        button.add(textPanel, BorderLayout.CENTER);
        
        // Hover effect with scale
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(2, 2, 8, 8),
                    new EmptyBorder(20, 25, 20, 25)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(5, 5, 5, 5),
                    new EmptyBorder(20, 25, 20, 25)
                ));
            }
        });
        
        return button;
    }
    
    private int getPendingOrderCount() {
        int count = 0;
        String query = "SELECT COUNT(*) FROM Orders WHERE status = 'Pending'";
        try (java.sql.Connection conn = DBConnect.getConnection();
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new DepotStaffLoginScreen().setVisible(true);
        });
    }
}
