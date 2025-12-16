import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;

public class UpdateEquipmentStatusWindow extends JFrame {
    private String warehouse;
    private String userRole;
    private String userName;
    private JTable equipmentTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> actionComboBox;
    private JButton applyButton;
    private JButton refreshButton;
    private JButton backButton;
    private JLabel statusLabel;
    private NotificationService notificationService;
    
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color WARNING_COLOR = new Color(243, 156, 18);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color CARD_COLOR = Color.WHITE;

    public UpdateEquipmentStatusWindow(String warehouse, String userRole, String userName) {
        this.warehouse = warehouse;
        this.userRole = userRole;
        this.userName = userName;
        this.notificationService = new NotificationService();

        setTitle("Manage Damaged Equipment - " + warehouse);
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainPanel.add(createControlPanel(), BorderLayout.SOUTH);
        
        add(mainPanel);
        
        setupActionListeners();
        loadDamagedEquipment();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DANGER_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("⚠️ MANAGE DAMAGED EQUIPMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel warehouseLabel = new JLabel("Location: " + warehouse);
        warehouseLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        warehouseLabel.setForeground(new Color(236, 240, 241));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(DANGER_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(warehouseLabel, BorderLayout.SOUTH);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        
        return headerPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(CARD_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DANGER_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_COLOR);
        
        JLabel tableTitle = new JLabel("Equipment Requiring Attention");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(DANGER_COLOR);
        
        refreshButton = createStyledButton("↻ Refresh", PRIMARY_COLOR);
        refreshButton.setPreferredSize(new Dimension(130, 35));
        
        titlePanel.add(tableTitle, BorderLayout.WEST);
        titlePanel.add(refreshButton, BorderLayout.EAST);
        
        tableModel = new DefaultTableModel(
            new String[]{"Equipment ID", "Equipment Name", "Location", "Damage Details", "Last Used By", "Date Reported"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        equipmentTable = new JTable(tableModel);
        equipmentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        equipmentTable.setRowHeight(30);
        equipmentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        equipmentTable.getTableHeader().setBackground(DANGER_COLOR);
        equipmentTable.getTableHeader().setForeground(Color.WHITE);
        equipmentTable.setSelectionBackground(new Color(231, 76, 60, 100));
        equipmentTable.setSelectionForeground(Color.BLACK);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < equipmentTable.getColumnCount(); i++) {
            equipmentTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // Make damage details column wider
        equipmentTable.getColumnModel().getColumn(3).setPreferredWidth(250);
        
        JScrollPane scrollPane = new JScrollPane(equipmentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        
        tablePanel.add(titlePanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBackground(BACKGROUND_COLOR);
        
        // Action panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actionPanel.setBackground(BACKGROUND_COLOR);
        
        JLabel actionLabel = new JLabel("Action:");
        actionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        actionComboBox = new JComboBox<>(new String[]{
            "Mark as Available (Repaired)", 
            "Request Replacement (Cannot Repair)"
        });
        actionComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        actionComboBox.setPreferredSize(new Dimension(280, 35));
        
        applyButton = createStyledButton("✓ Apply Action", SUCCESS_COLOR);
        applyButton.setPreferredSize(new Dimension(180, 40));
        
        backButton = createStyledButton("← Back to Main", new Color(52, 73, 94));
        backButton.setPreferredSize(new Dimension(180, 40));
        
        actionPanel.add(actionLabel);
        actionPanel.add(actionComboBox);
        actionPanel.add(applyButton);
        actionPanel.add(backButton);
        
        // Status panel
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(44, 62, 80));
        statusPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        statusLabel = new JLabel("Select damaged equipment and choose action");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setHorizontalAlignment(JLabel.CENTER);
        
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        
        controlPanel.add(actionPanel, BorderLayout.NORTH);
        controlPanel.add(statusPanel, BorderLayout.SOUTH);
        
        return controlPanel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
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
    
    private void setupActionListeners() {
        applyButton.addActionListener(e -> applyAction());
        refreshButton.addActionListener(e -> loadDamagedEquipment());
        backButton.addActionListener(e -> {
            new GBMainWindow(warehouse, userRole, userName).setVisible(true);
            dispose();
        });
    }
    
    private void loadDamagedEquipment() {
        tableModel.setRowCount(0);
        
        String query = "SELECT e.equipmentID, e.name, e.location, e.damageNotes, " +
                       "e.lastEmployeeWithEquipment, CONVERT(VARCHAR, e.damageDate, 107) as damageDate " +
                       "FROM Equipment e WHERE e.status = 'Maintenance' AND e.damageNotes IS NOT NULL " +
                       "AND (e.location = ? OR e.location IS NULL) " +
                       "ORDER BY e.damageDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, warehouse);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String damageNotes = rs.getString("damageNotes");
                String lastEmployee = rs.getString("lastEmployeeWithEquipment");
                String damageDate = rs.getString("damageDate");
                
                tableModel.addRow(new Object[]{
                    rs.getInt("equipmentID"),
                    rs.getString("name"),
                    rs.getString("location") != null ? rs.getString("location") : warehouse,
                    damageNotes != null ? damageNotes : "No details",
                    lastEmployee != null ? lastEmployee : "Unknown",
                    damageDate != null ? damageDate : "Unknown"
                });
            }
            
            if (tableModel.getRowCount() == 0) {
                updateStatus("No damaged equipment at this location", SUCCESS_COLOR);
            } else {
                updateStatus("Loaded " + tableModel.getRowCount() + " damaged equipment items", WARNING_COLOR);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            updateStatus("Error loading equipment: " + e.getMessage(), DANGER_COLOR);
        }
    }
    
    private void applyAction() {
        int selectedRow = equipmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select an equipment item to update.", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int equipmentID = (int) tableModel.getValueAt(selectedRow, 0);
        String equipmentName = (String) tableModel.getValueAt(selectedRow, 1);
        String action = (String) actionComboBox.getSelectedItem();
        
        // Confirm action
        int confirm = JOptionPane.showConfirmDialog(this,
            "Apply action to " + equipmentName + ":\n" + action + "?",
            "Confirm Action",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        try {
            if (action.startsWith("Mark as Available")) {
                // Equipment repaired - set to Available
                markAsAvailable(equipmentID, equipmentName);
            } else {
                // Cannot repair - request replacement
                requestReplacement(equipmentID, equipmentName);
            }
            
            loadDamagedEquipment();
            
        } catch (SQLException e) {
            e.printStackTrace();
            updateStatus("Error: " + e.getMessage(), DANGER_COLOR);
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void markAsAvailable(int equipmentID, String equipmentName) throws SQLException {
        String updateQuery = "UPDATE Equipment SET status = 'Available', damageNotes = NULL, " +
                           "lastEmployeeWithEquipment = NULL WHERE equipmentID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
            pstmt.setInt(1, equipmentID);
            pstmt.executeUpdate();
            
            updateStatus("✓ " + equipmentName + " marked as Available", SUCCESS_COLOR);
            JOptionPane.showMessageDialog(this,
                equipmentName + " has been repaired and is now available for use.",
                "Equipment Repaired",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void requestReplacement(int equipmentID, String equipmentName) throws SQLException {
        // Mark as Out of Service
        String updateQuery = "UPDATE Equipment SET status = 'Out of Service' WHERE equipmentID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
            pstmt.setInt(1, equipmentID);
            pstmt.executeUpdate();
        }
        
        // Create replacement order
        String insertQuery = "INSERT INTO Orders (requestedBy, equipmentName, quantity, warehouse, " +
                           "status, orderDate, orderType, notes, oldEquipmentID) " +
                           "VALUES (?, ?, 1, ?, 'Pending', GETDATE(), 'Replacement', ?, ?)";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
            
            pstmt.setString(1, "Warehouse Staff - " + warehouse);
            pstmt.setString(2, equipmentName + " (Replacement)");
            pstmt.setString(3, warehouse);
            pstmt.setString(4, "Replacement for out-of-service equipment ID " + equipmentID + 
                              " - Cannot be repaired.");
            pstmt.setInt(5, equipmentID);
            
            pstmt.executeUpdate();
            
            // Notify upper management
            notificationService.createNotification(
                "UpperManagement",
                "ALL",
                "OrderPending",
                "Equipment Replacement Request",
                equipmentName + " at " + warehouse + " is beyond repair and requires replacement. " +
                "Order approval needed. (Replaces Equipment ID: " + equipmentID + ")",
                "High",
                null,
                0
            );
            
            updateStatus("✓ Replacement order created for " + equipmentName, SUCCESS_COLOR);
            JOptionPane.showMessageDialog(this,
                "Replacement order created for " + equipmentName + ".\n" +
                "Upper management has been notified for approval.\n" +
                "Equipment marked as Out of Service.",
                "Replacement Requested",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void updateStatus(String message, Color color) {
        statusLabel.setText(message);
    }
}
