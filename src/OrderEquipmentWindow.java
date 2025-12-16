import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * OrderEquipmentWindow - Modern UI for creating equipment orders
 * Warehouse staff can request new equipment on behalf of maintenance employees
 */
public class OrderEquipmentWindow extends JFrame {
    
    private String currentWarehouse;
    private String userRole;
    private String userName;
    
    private JComboBox<String> equipmentNameCombo;
    private JTextField quantityField;
    private JComboBox<String> targetWarehouseCombo;
    private JTextArea notesArea;
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color WARNING_COLOR = new Color(243, 156, 18);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color CARD_COLOR = Color.WHITE;
    
    // Common equipment types
    private final String[] COMMON_EQUIPMENT = {
        "-- Select Equipment Type --",
        "CNC Machine",
        "Welding Machine",
        "Lathe",
        "Milling Machine",
        "Drill Press",
        "Grinder",
        "Band Saw",
        "Air Compressor",
        "Hydraulic Press",
        "TIG Welder",
        "MIG Welder",
        "Plasma Cutter",
        "CNC Router",
        "3D Printer",
        "Inspection Equipment",
        "Safety Equipment",
        "Hand Tools Set",
        "Power Tools Set",
        "Other (specify in notes)"
    };
    
    public OrderEquipmentWindow(String warehouse, String userRole, String userName) {
        this.currentWarehouse = warehouse;
        this.userRole = userRole;
        this.userName = userName;
        
        setTitle("Order Equipment - " + warehouse);
        setSize(1300, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createContentPanel(), BorderLayout.CENTER);
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);
        
        add(mainPanel);
        loadOrders();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(PRIMARY_COLOR);
        
        JLabel titleLabel = new JLabel("📦 ORDER EQUIPMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Request new equipment for your warehouse");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(subtitleLabel);
        
        JButton backButton = createStyledButton("← Back to Main", new Color(52, 73, 94));
        backButton.setPreferredSize(new Dimension(150, 40));
        backButton.addActionListener(e -> {
            dispose();
            new GBMainWindow(currentWarehouse, userRole, userName).setVisible(true);
        });
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(backButton, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        contentPanel.add(createOrderFormCard());
        contentPanel.add(createOrdersTableCard());
        
        return contentPanel;
    }
    
    private JPanel createOrderFormCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(CARD_COLOR);
        
        JLabel headerLabel = new JLabel("📝 New Order Request");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headerLabel.setForeground(PRIMARY_COLOR);
        
        headerPanel.add(headerLabel);
        
        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_COLOR);
        
        // Equipment Name
        formPanel.add(createFieldLabel("Equipment Type:"));
        equipmentNameCombo = new JComboBox<>(COMMON_EQUIPMENT);
        equipmentNameCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        equipmentNameCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        equipmentNameCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(equipmentNameCombo);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Quantity
        formPanel.add(createFieldLabel("Quantity:"));
        quantityField = new JTextField("1");
        quantityField.setFont(new Font("Arial", Font.PLAIN, 14));
        quantityField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        quantityField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(quantityField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Target Warehouse
        formPanel.add(createFieldLabel("Destination Warehouse:"));
        targetWarehouseCombo = new JComboBox<>(new String[]{
            currentWarehouse,
            "Elk Grove Village, IL",
            "Itasca, IL",
            "Villa Park, IL"
        });
        targetWarehouseCombo.setSelectedItem(currentWarehouse);
        targetWarehouseCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        targetWarehouseCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        targetWarehouseCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(targetWarehouseCombo);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Notes
        formPanel.add(createFieldLabel("Notes / Specifications:"));
        notesArea = new JTextArea(4, 20);
        notesArea.setFont(new Font("Arial", Font.PLAIN, 13));
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(8, 8, 8, 8)
        ));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        notesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(notesScroll);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(CARD_COLOR);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton submitButton = createStyledButton("✓ Submit Order", SUCCESS_COLOR);
        submitButton.setPreferredSize(new Dimension(150, 40));
        submitButton.addActionListener(e -> submitOrder());
        
        JButton clearButton = createStyledButton("✕ Clear Form", WARNING_COLOR);
        clearButton.setPreferredSize(new Dimension(130, 40));
        clearButton.addActionListener(e -> clearForm());
        
        buttonPanel.add(submitButton);
        buttonPanel.add(clearButton);
        formPanel.add(buttonPanel);
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createOrdersTableCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(142, 68, 173), 2),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        // Header with refresh button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        
        JLabel headerLabel = new JLabel("📋 Recent Orders");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headerLabel.setForeground(new Color(142, 68, 173));
        
        JButton refreshButton = createStyledButton("↻ Refresh", PRIMARY_COLOR);
        refreshButton.setPreferredSize(new Dimension(120, 35));
        refreshButton.addActionListener(e -> loadOrders());
        
        headerPanel.add(headerLabel, BorderLayout.WEST);
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        // Table
        tableModel = new DefaultTableModel(
            new String[]{"Order ID", "Equipment", "Qty", "Warehouse", "Status", "Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        ordersTable = new JTable(tableModel);
        ordersTable.setFont(new Font("Arial", Font.PLAIN, 12));
        ordersTable.setRowHeight(28);
        ordersTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        ordersTable.getTableHeader().setBackground(new Color(142, 68, 173));
        ordersTable.getTableHeader().setForeground(Color.WHITE);
        ordersTable.setSelectionBackground(new Color(142, 68, 173, 100));
        
        // Center align columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < ordersTable.getColumnCount(); i++) {
            ordersTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // Set column widths
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // Order ID
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Equipment
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(40);  // Qty
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Warehouse
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Status
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(90);  // Date
        
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(44, 62, 80));
        footerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        statusLabel = new JLabel("Ready to create new order");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setHorizontalAlignment(JLabel.CENTER);
        
        footerPanel.add(statusLabel, BorderLayout.CENTER);
        
        return footerPanel;
    }
    
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(new Color(52, 73, 94));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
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
    
    private void submitOrder() {
        // Validate input
        String equipmentName = (String) equipmentNameCombo.getSelectedItem();
        if (equipmentName == null || equipmentName.equals("-- Select Equipment Type --")) {
            updateStatus("Please select an equipment type", DANGER_COLOR);
            JOptionPane.showMessageDialog(this,
                "Please select an equipment type from the dropdown.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String quantityStr = quantityField.getText().trim();
        if (quantityStr.isEmpty()) {
            updateStatus("Please enter quantity", DANGER_COLOR);
            JOptionPane.showMessageDialog(this,
                "Please enter the quantity needed.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            updateStatus("Invalid quantity", DANGER_COLOR);
            JOptionPane.showMessageDialog(this,
                "Quantity must be a positive number.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String targetWarehouse = (String) targetWarehouseCombo.getSelectedItem();
        String notes = notesArea.getText().trim();
        
        // Create order
        String insertQuery = "INSERT INTO Orders (requestedBy, equipmentName, quantity, warehouse, " +
                           "status, orderDate, notes) VALUES (?, ?, ?, ?, 'Pending', GETDATE(), ?)";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, "Warehouse Staff - " + userName);
            pstmt.setString(2, equipmentName);
            pstmt.setInt(3, quantity);
            pstmt.setString(4, targetWarehouse);
            pstmt.setString(5, notes.isEmpty() ? null : notes);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                int orderID = 0;
                if (rs.next()) {
                    orderID = rs.getInt(1);
                }
                
                // Notify upper management
                NotificationService notificationService = new NotificationService();
                notificationService.createNotification(
                    "UpperManagement",
                    "ALL",
                    "OrderPending",
                    "New Equipment Order",
                    equipmentName + " (Qty: " + quantity + ") requested by " + userName + 
                    " for " + targetWarehouse + ". Order #" + orderID + " requires approval.",
                    "High",
                    "Order",
                    orderID
                );
                
                updateStatus("✓ Order submitted successfully! Upper management will review.", SUCCESS_COLOR);
                JOptionPane.showMessageDialog(this,
                    "Order submitted successfully!\n" +
                    "Order ID: " + orderID + "\n" +
                    "Upper management has been notified for approval.",
                    "Order Created",
                    JOptionPane.INFORMATION_MESSAGE);
                
                clearForm();
                loadOrders();
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            updateStatus("Error creating order: " + e.getMessage(), DANGER_COLOR);
            JOptionPane.showMessageDialog(this,
                "Error creating order: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        equipmentNameCombo.setSelectedIndex(0);
        quantityField.setText("1");
        targetWarehouseCombo.setSelectedItem(currentWarehouse);
        notesArea.setText("");
        updateStatus("Form cleared - ready for new order", PRIMARY_COLOR);
    }
    
    private void loadOrders() {
        tableModel.setRowCount(0);
        
        // Load recent orders for this warehouse
        String query = "SELECT TOP 20 orderID, equipmentName, quantity, warehouse, status, " +
                      "CONVERT(VARCHAR, orderDate, 107) as orderDate " +
                      "FROM Orders WHERE warehouse = ? " +
                      "ORDER BY orderDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, currentWarehouse);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("orderID"),
                    rs.getString("equipmentName"),
                    rs.getInt("quantity"),
                    rs.getString("warehouse"),
                    rs.getString("status"),
                    rs.getString("orderDate")
                });
            }
            
            if (tableModel.getRowCount() == 0) {
                updateStatus("No orders found for this warehouse", WARNING_COLOR);
            } else {
                updateStatus("Loaded " + tableModel.getRowCount() + " recent orders", PRIMARY_COLOR);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            updateStatus("Error loading orders: " + e.getMessage(), DANGER_COLOR);
        }
    }
    
    private void updateStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.getParent().setBackground(color.darker());
    }
}
