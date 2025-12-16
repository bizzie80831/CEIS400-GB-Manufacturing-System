import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

/**
 * OrderApprovalWindow - Allows upper management to approve/reject equipment orders
 */
public class OrderApprovalWindow extends JFrame {
    
    private String warehouse;
    private String userName;
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private NotificationService notificationService;
    
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color CARD_COLOR = Color.WHITE;
    
    public OrderApprovalWindow(String warehouse, String userName) {
        this.warehouse = warehouse;
        this.userName = userName;
        this.notificationService = new NotificationService();
        
        setTitle("Order Approval - Upper Management");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);
        
        add(mainPanel);
        loadOrders();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        
        JLabel titleLabel = new JLabel("📋 Equipment Order Approvals");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Review and approve pending equipment orders");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(PRIMARY_COLOR);
        textPanel.add(titleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(subtitleLabel);
        
        headerPanel.add(textPanel, BorderLayout.WEST);
        
        return headerPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(CARD_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        String[] columnNames = {"Order ID", "Equipment", "Qty", "Requested By", "Warehouse", 
                                "Status", "Order Date", "Expected Delivery", "Notes"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        ordersTable = new JTable(tableModel);
        ordersTable.setFont(new Font("Arial", Font.PLAIN, 13));
        ordersTable.setRowHeight(35);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        ordersTable.getTableHeader().setBackground(new Color(52, 152, 219));
        ordersTable.getTableHeader().setForeground(Color.WHITE);
        
        // Center align all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < ordersTable.getColumnCount(); i++) {
            ordersTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // Custom renderer for status column
        ordersTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value.toString();
                
                if ("Pending".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(255, 243, 205));
                    c.setForeground(new Color(121, 85, 0));
                } else if ("Approved".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(212, 237, 218));
                    c.setForeground(new Color(21, 87, 36));
                } else if ("Rejected".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(248, 215, 218));
                    c.setForeground(new Color(114, 28, 36));
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                }
                
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        JButton approveButton = createStyledButton("✓ Approve Order", SUCCESS_COLOR);
        approveButton.addActionListener(e -> approveOrder());
        
        JButton rejectButton = createStyledButton("✗ Reject Order", DANGER_COLOR);
        rejectButton.addActionListener(e -> rejectOrder());
        
        JButton refreshButton = createStyledButton("🔄 Refresh", PRIMARY_COLOR);
        refreshButton.addActionListener(e -> loadOrders());
        
        JButton backButton = createStyledButton("← Back", new Color(127, 140, 141));
        backButton.addActionListener(e -> {
            dispose();
            new GBMainWindow(warehouse, "UPPER_MANAGEMENT", userName).setVisible(true);
        });
        
        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);
        
        return buttonPanel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(160, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void loadOrders() {
        tableModel.setRowCount(0);
        
        String query = "SELECT orderID, equipmentName, quantity, requestedBy, warehouse, status, " +
                       "orderDate, expectedDeliveryDate, notes " +
                       "FROM Orders " +
                       "WHERE status = 'Pending' " +
                       "ORDER BY orderDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            
            while (rs.next()) {
                Object[] row = new Object[9];
                row[0] = rs.getInt("orderID");
                row[1] = rs.getString("equipmentName");
                row[2] = rs.getInt("quantity");
                row[3] = rs.getString("requestedBy");
                row[4] = rs.getString("warehouse");
                row[5] = rs.getString("status");
                
                Date orderDate = rs.getDate("orderDate");
                row[6] = orderDate != null ? sdf.format(orderDate) : "";
                
                Date deliveryDate = rs.getDate("expectedDeliveryDate");
                row[7] = deliveryDate != null ? sdf.format(deliveryDate) : "";
                
                row[8] = rs.getString("notes");
                
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error loading orders: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void approveOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an order to approve.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int orderID = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 5);
        String requestedBy = (String) tableModel.getValueAt(selectedRow, 3);
        String equipmentName = (String) tableModel.getValueAt(selectedRow, 1);
        String targetWarehouse = (String) tableModel.getValueAt(selectedRow, 4);
        
        if (!"Pending".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this,
                "Only pending orders can be approved.",
                "Invalid Status",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Approve order #" + orderID + " for " + equipmentName + "?",
            "Confirm Approval",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        String updateQuery = "UPDATE Orders SET status = 'Approved', approvedBy = ?, approvalDate = GETDATE() WHERE orderID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
            
            pstmt.setString(1, userName);
            pstmt.setInt(2, orderID);
            pstmt.executeUpdate();
            
            // Send notification to maintenance employee
            int employeeID = getEmployeeIDByUsername(requestedBy);
            if (employeeID > 0) {
                String notificationMessage = "Your order for " + equipmentName + " has been APPROVED by " + userName + ".";
                notificationService.createNotification(
                    "MaintenanceEmployee",
                    String.valueOf(employeeID),
                    notificationMessage,
                    "Order Approved"
                );
            }
            
            // Send notification to warehouse staff at destination warehouse
            notificationService.createNotification(
                "WarehouseStaff",
                targetWarehouse,
                "OrderApproved",
                "Order Approved",
                "Order #" + orderID + " for " + equipmentName + " has been APPROVED. Please fulfill this order.",
                "Medium",
                "Order",
                orderID
            );
            
            JOptionPane.showMessageDialog(this,
                "Order approved successfully!\nNotifications sent to " + requestedBy + " and warehouse",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            loadOrders();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error approving order: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void rejectOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an order to reject.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int orderID = (int) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 5);
        String requestedBy = (String) tableModel.getValueAt(selectedRow, 3);
        String equipmentName = (String) tableModel.getValueAt(selectedRow, 1);
        
        if (!"Pending".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this,
                "Only pending orders can be rejected.",
                "Invalid Status",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String reason = JOptionPane.showInputDialog(this,
            "Please provide a reason for rejection:",
            "Rejection Reason",
            JOptionPane.QUESTION_MESSAGE);
        
        if (reason == null || reason.trim().isEmpty()) {
            return; // User cancelled
        }
        
        String updateQuery = "UPDATE Orders SET status = 'Rejected', approvedBy = ?, approvalDate = GETDATE(), notes = ? WHERE orderID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
            
            pstmt.setString(1, userName);
            pstmt.setString(2, "REJECTED: " + reason);
            pstmt.setInt(3, orderID);
            pstmt.executeUpdate();
            
            // Send notification to maintenance employee
            int employeeID = getEmployeeIDByUsername(requestedBy);
            if (employeeID > 0) {
                String notificationMessage = "Your order for " + equipmentName + " has been REJECTED by " + userName + ". Reason: " + reason;
                notificationService.createNotification(
                    "MaintenanceEmployee",
                    String.valueOf(employeeID),
                    notificationMessage,
                    "Order Rejected"
                );
            }
            
            JOptionPane.showMessageDialog(this,
                "Order rejected.\nNotification sent to " + requestedBy,
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            loadOrders();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error rejecting order: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int getEmployeeIDByUsername(String username) {
        String query = "SELECT employeeID FROM MaintenanceEmployee WHERE username = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("employeeID");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}
