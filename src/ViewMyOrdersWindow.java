import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * ViewMyOrdersWindow - Display orders for maintenance employees
 */
public class ViewMyOrdersWindow extends JFrame {
    
    private int employeeID;
    private String employeeName;
    
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color PENDING_COLOR = new Color(255, 243, 205);
    private final Color APPROVED_COLOR = new Color(212, 239, 223);
    private final Color REJECTED_COLOR = new Color(248, 215, 218);
    
    public ViewMyOrdersWindow(int employeeID, String employeeName) {
        this.employeeID = employeeID;
        this.employeeName = employeeName;
        
        setTitle("My Orders");
        setSize(420, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createOrdersPanel(), BorderLayout.CENTER);
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Back button
        JButton backButton = new JButton("← Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(Color.WHITE);
        backButton.setBackground(new Color(52, 152, 219));
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setOpaque(true);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(90, 35));
        
        backButton.addActionListener(e -> {
            dispose();
            new MaintenanceEmployeeWindow(employeeID, employeeName);
        });
        
        // Title
        JLabel titleLabel = new JLabel("📦 My Orders");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        return headerPanel;
    }
    
    private JPanel createOrdersPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(BACKGROUND_COLOR);
        wrapperPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Get orders for this employee
        List<OrderData> orders = getEmployeeOrders();
        
        if (orders.isEmpty()) {
            JLabel emptyLabel = new JLabel("<html><div style='text-align: center;'>" +
                "📭<br><br>" +
                "No orders yet<br>" +
                "<span style='font-size: 12px; color: gray;'>" +
                "Equipment orders will appear here" +
                "</span></div></html>");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyLabel.setForeground(new Color(127, 140, 141));
            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            wrapperPanel.add(emptyLabel, BorderLayout.CENTER);
        } else {
            JPanel orderListPanel = new JPanel();
            orderListPanel.setLayout(new BoxLayout(orderListPanel, BoxLayout.Y_AXIS));
            orderListPanel.setBackground(BACKGROUND_COLOR);
            
            for (OrderData order : orders) {
                JPanel orderCard = createOrderCard(order);
                orderListPanel.add(orderCard);
                orderListPanel.add(Box.createRigidArea(new Dimension(0, 12)));
            }
            
            JScrollPane scrollPane = new JScrollPane(orderListPanel);
            scrollPane.setBorder(null);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setBackground(BACKGROUND_COLOR);
            wrapperPanel.add(scrollPane, BorderLayout.CENTER);
        }
        
        return wrapperPanel;
    }
    
    private List<OrderData> getEmployeeOrders() {
        List<OrderData> orders = new ArrayList<>();
        
        // First get employee username from database
        String usernameQuery = "SELECT username FROM MaintenanceEmployee WHERE employeeID = ?";
        String username = "";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(usernameQuery)) {
            pstmt.setInt(1, employeeID);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                username = rs.getString("username");
            }
        } catch (SQLException e) {
            System.err.println("Error fetching username: " + e.getMessage());
        }
        
        if (username.isEmpty()) {
            System.err.println("No username found for employee ID: " + employeeID);
            return orders;
        }
        
        System.out.println("Looking for orders by username: " + username);
        
        String query = "SELECT orderID, equipmentName, quantity, " +
                      "orderDate, expectedDeliveryDate, status, notes, availableLocation, isTransferRequested " +
                      "FROM Orders WHERE requestedBy = ? " +
                      "ORDER BY orderDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                OrderData order = new OrderData();
                order.orderID = rs.getInt("orderID");
                order.equipmentName = rs.getString("equipmentName");
                order.quantityNeeded = rs.getInt("quantity");
                order.urgencyLevel = rs.getString("notes") != null ? "Normal" : "Normal";
                order.requestDate = rs.getTimestamp("orderDate");
                order.deliveryDate = rs.getTimestamp("expectedDeliveryDate");
                order.orderStatus = rs.getString("status");
                order.availableLocation = rs.getString("availableLocation");
                
                // Check if isTransferRequested column exists
                try {
                    order.isTransferRequested = rs.getBoolean("isTransferRequested");
                } catch (SQLException e) {
                    order.isTransferRequested = false;
                }
                orders.add(order);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching orders: " + e.getMessage());
        }
        
        return orders;
    }
    
    private JPanel createOrderCard(OrderData order) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Shadow
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 15, 15);
                
                // Background based on status
                Color bgColor = CARD_COLOR;
                if ("Pending".equalsIgnoreCase(order.orderStatus)) {
                    bgColor = PENDING_COLOR;
                } else if ("Approved".equalsIgnoreCase(order.orderStatus) || 
                          "Fulfilled".equalsIgnoreCase(order.orderStatus)) {
                    bgColor = APPROVED_COLOR;
                } else if ("Rejected".equalsIgnoreCase(order.orderStatus)) {
                    bgColor = REJECTED_COLOR;
                }
                
                g2d.setColor(bgColor);
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 15, 15);
                
                g2d.dispose();
            }
        };
        
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(390, 140));
        card.setPreferredSize(new Dimension(390, 130));
        
        // Icon based on status
        String icon = getStatusIcon(order.orderStatus);
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setVerticalAlignment(JLabel.TOP);
        
        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(order.equipmentName);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 15));
        nameLabel.setForeground(new Color(44, 62, 80));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel detailsLabel = new JLabel(
            "Qty: " + order.quantityNeeded + " | " +
            "Urgency: " + order.urgencyLevel
        );
        detailsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        detailsLabel.setForeground(new Color(52, 73, 94));
        detailsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel statusLabel = new JLabel("Status: " + order.orderStatus);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 13));
        statusLabel.setForeground(getStatusColor(order.orderStatus));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");
        String dateInfo = "Ordered: " + sdf.format(order.requestDate);
        if (order.deliveryDate != null) {
            dateInfo += " | ETA: " + sdf.format(order.deliveryDate);
        }
        JLabel dateLabel = new JLabel(dateInfo);
        dateLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        dateLabel.setForeground(new Color(149, 165, 166));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        contentPanel.add(nameLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(detailsLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(statusLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(dateLabel);
        
        // Add location info if available
        if (order.availableLocation != null && !order.availableLocation.isEmpty()) {
            JLabel locationLabel = new JLabel("📍 Location: " + order.availableLocation);
            locationLabel.setFont(new Font("Arial", Font.BOLD, 12));
            locationLabel.setForeground(new Color(41, 128, 185));
            locationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            contentPanel.add(locationLabel);
        }
        
        card.add(iconLabel, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);
        
        // Add transfer button if available at different location and not yet requested
        // Check for both "Available" status AND that equipment is at a different location than employee's warehouse
        if (("Available".equalsIgnoreCase(order.orderStatus) || "Approved".equalsIgnoreCase(order.orderStatus)) && 
            order.availableLocation != null && 
            !order.availableLocation.trim().isEmpty() &&
            !order.isTransferRequested) {
            
            JButton transferBtn = new JButton("🚚");
            transferBtn.setFont(new Font("Arial", Font.BOLD, 18));
            transferBtn.setForeground(Color.WHITE);
            transferBtn.setBackground(new Color(52, 152, 219));
            transferBtn.setFocusPainted(false);
            transferBtn.setBorderPainted(false);
            transferBtn.setPreferredSize(new Dimension(50, 50));
            transferBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            transferBtn.setToolTipText("Request Transfer");
            
            transferBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Request transfer of " + order.equipmentName + "\nfrom " + order.availableLocation + " to your location?",
                    "Request Transfer",
                    JOptionPane.YES_NO_OPTION
                );
                
                if (confirm == JOptionPane.YES_OPTION) {
                    requestTransfer(order.orderID, order.equipmentName);
                }
            });
            
            card.add(transferBtn, BorderLayout.EAST);
        } else if (order.isTransferRequested) {
            JLabel transferLabel = new JLabel("🚚");
            transferLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
            transferLabel.setToolTipText("Transfer Requested");
            card.add(transferLabel, BorderLayout.EAST);
        }
        
        return card;
    }
    
    private void requestTransfer(int orderID, String equipmentName) {
        String updateQuery = "UPDATE Orders SET isTransferRequested = 1 WHERE orderID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
            
            pstmt.setInt(1, orderID);
            int updated = pstmt.executeUpdate();
            
            if (updated > 0) {
                // Create notification for depot staff
                NotificationService notificationService = new NotificationService();
                notificationService.createNotification(
                    "DepotStaff",
                    "ALL",
                    "TransferRequest",
                    "Equipment Transfer Requested",
                    "Transfer requested for " + equipmentName + " (Order #" + orderID + "). Please arrange inter-warehouse transfer.",
                    "Medium",
                    "Order",
                    orderID
                );
                
                JOptionPane.showMessageDialog(
                    this,
                    "Transfer request submitted!\nDepot staff will be notified.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
                
                // Refresh the window
                dispose();
                new ViewMyOrdersWindow(employeeID, employeeName);
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Error requesting transfer: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private String getStatusIcon(String status) {
        switch (status.toLowerCase()) {
            case "pending":
                return "⏳";
            case "approved":
                return "✅";
            case "fulfilled":
                return "📦";
            case "rejected":
                return "❌";
            default:
                return "📋";
        }
    }
    
    private Color getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case "pending":
                return new Color(243, 156, 18);
            case "approved":
                return new Color(39, 174, 96);
            case "fulfilled":
                return new Color(41, 128, 185);
            case "rejected":
                return new Color(192, 57, 43);
            default:
                return new Color(127, 140, 141);
        }
    }
    
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(44, 62, 80));
        footerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));
        
        JLabel footerLabel = new JLabel("© 2025 GB Manufacturing");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(189, 195, 199));
        footerLabel.setHorizontalAlignment(JLabel.CENTER);
        
        footerPanel.add(footerLabel, BorderLayout.CENTER);
        
        return footerPanel;
    }
    
    // Data class for orders
    private class OrderData {
        int orderID;
        String equipmentName;
        int quantityNeeded;
        String urgencyLevel;
        Timestamp requestDate;
        Timestamp deliveryDate;
        String orderStatus;
        String availableLocation;
        boolean isTransferRequested;
    }
}
