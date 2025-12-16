import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

/**
 * TransferRequestsWindow - Allows depot staff to view and process equipment transfer requests
 */
public class TransferRequestsWindow extends JFrame {
    
    private String warehouse;
    private boolean showAllWarehouses;
    private JTable requestsTable;
    private DefaultTableModel tableModel;
    private NotificationService notificationService;
    
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color CARD_COLOR = Color.WHITE;
    
    public TransferRequestsWindow(String warehouse) {
        this(warehouse, false);
    }
    
    public TransferRequestsWindow(String warehouse, boolean showAllWarehouses) {
        this.warehouse = warehouse;
        this.showAllWarehouses = showAllWarehouses;
        this.notificationService = new NotificationService();
        
        String title = showAllWarehouses ? 
            "All Equipment Transfer Requests - Management View" : 
            "Equipment Transfer Requests - " + warehouse;
        setTitle(title);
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
        loadTransferRequests();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        
        JLabel titleLabel = new JLabel("🚚 Equipment Transfer Requests");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Process equipment transfers between locations");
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
        
        String[] columnNames = {"Order ID", "Equipment", "Qty", "Requested By", "Current Location", 
                                "Target Warehouse", "Order Date", "Expected Delivery", "Transfer Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        requestsTable = new JTable(tableModel);
        requestsTable.setFont(new Font("Arial", Font.PLAIN, 13));
        requestsTable.setRowHeight(35);
        requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        requestsTable.getTableHeader().setBackground(new Color(52, 152, 219));
        requestsTable.getTableHeader().setForeground(Color.WHITE);
        
        // Center align all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < requestsTable.getColumnCount(); i++) {
            requestsTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // Custom renderer for transfer status column
        requestsTable.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value.toString();
                
                if ("Requested".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(255, 243, 205));
                    c.setForeground(new Color(121, 85, 0));
                } else if ("Fulfilled".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(212, 237, 218));
                    c.setForeground(new Color(21, 87, 36));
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
        
        JScrollPane scrollPane = new JScrollPane(requestsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        JButton fulfillButton = createStyledButton("✓ Fulfill Transfer", SUCCESS_COLOR);
        fulfillButton.addActionListener(e -> fulfillTransfer());
        
        JButton refreshButton = createStyledButton("🔄 Refresh", PRIMARY_COLOR);
        refreshButton.addActionListener(e -> loadTransferRequests());
        
        JButton backButton = createStyledButton("← Back", new Color(127, 140, 141));
        backButton.addActionListener(e -> dispose());
        
        buttonPanel.add(fulfillButton);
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
    
    private void loadTransferRequests() {
        tableModel.setRowCount(0);
        
        String query;
        if (showAllWarehouses) {
            // Upper management sees ALL PENDING transfer requests across all locations
            query = "SELECT orderID, equipmentName, quantity, requestedBy, availableLocation, warehouse, " +
                    "orderDate, expectedDeliveryDate, " +
                    "CASE WHEN isTransferRequested = 1 THEN 'Requested' ELSE 'Fulfilled' END AS transferStatus " +
                    "FROM Orders " +
                    "WHERE availableLocation IS NOT NULL AND availableLocation != warehouse " +
                    "AND isTransferRequested = 1 " +
                    "ORDER BY orderDate DESC";
        } else {
            // Warehouse staff only see transfers for equipment currently at their location (to ship out)
            query = "SELECT orderID, equipmentName, quantity, requestedBy, availableLocation, warehouse, " +
                    "orderDate, expectedDeliveryDate, " +
                    "CASE WHEN isTransferRequested = 1 THEN 'Requested' ELSE 'Fulfilled' END AS transferStatus " +
                    "FROM Orders " +
                    "WHERE availableLocation IS NOT NULL AND availableLocation != warehouse " +
                    "AND availableLocation = ? " +
                    "ORDER BY isTransferRequested DESC, orderDate DESC";
        }
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (!showAllWarehouses) {
                pstmt.setString(1, warehouse);
            }
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            
            while (rs.next()) {
                Object[] row = new Object[9];
                row[0] = rs.getInt("orderID");
                row[1] = rs.getString("equipmentName");
                row[2] = rs.getInt("quantity");
                row[3] = rs.getString("requestedBy");
                row[4] = rs.getString("availableLocation");
                row[5] = rs.getString("warehouse");
                
                Date orderDate = rs.getDate("orderDate");
                row[6] = orderDate != null ? sdf.format(orderDate) : "";
                
                Date deliveryDate = rs.getDate("expectedDeliveryDate");
                row[7] = deliveryDate != null ? sdf.format(deliveryDate) : "";
                
                row[8] = rs.getString("transferStatus");
                
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error loading transfer requests: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void fulfillTransfer() {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a transfer request to fulfill.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int orderID = (int) tableModel.getValueAt(selectedRow, 0);
        String transferStatus = (String) tableModel.getValueAt(selectedRow, 8);
        String requestedBy = (String) tableModel.getValueAt(selectedRow, 3);
        String equipmentName = (String) tableModel.getValueAt(selectedRow, 1);
        String targetWarehouse = (String) tableModel.getValueAt(selectedRow, 5);
        
        if ("Fulfilled".equalsIgnoreCase(transferStatus)) {
            JOptionPane.showMessageDialog(this,
                "This transfer has already been fulfilled.",
                "Already Fulfilled",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Mark transfer request #" + orderID + " as fulfilled?\n" +
            "Equipment: " + equipmentName + "\n" +
            "Will be transferred to: " + targetWarehouse,
            "Confirm Fulfillment",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        String updateQuery = "UPDATE Orders SET isTransferRequested = 0, status = 'Fulfilled', " +
                           "availableLocation = warehouse WHERE orderID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
            
            pstmt.setInt(1, orderID);
            pstmt.executeUpdate();
            
            // Send notification to employee
            int employeeID = getEmployeeIDByUsername(requestedBy);
            if (employeeID > 0) {
                String notificationMessage = "Your transfer request for " + equipmentName + 
                    " has been fulfilled. The equipment is now ready for pickup at " + targetWarehouse + ".";
                notificationService.createNotification(
                    "MaintenanceEmployee",
                    String.valueOf(employeeID),
                    notificationMessage,
                    "Transfer Complete"
                );
            }
            
            JOptionPane.showMessageDialog(this,
                "Transfer fulfilled successfully!\nNotification sent to " + requestedBy,
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            loadTransferRequests();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error fulfilling transfer: " + e.getMessage(),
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
