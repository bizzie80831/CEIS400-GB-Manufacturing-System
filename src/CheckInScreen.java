import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.*;

public class CheckInScreen extends JFrame {
    private String warehouse;
    private String userRole;
    private String userName;
    private JTextField equipmentIDField;
    private JLabel equipmentNameLabel;
    private JLabel equipmentStatusLabel;
    private JLabel equipmentLocationLabel;
    private JLabel statusLabel;
    private JCheckBox damagedCheckBox;
    private JTextArea damageNotesArea;
    private JButton checkInButton;
    private JButton clearButton;
    private JButton backButton;
    private JButton refreshButton;
    private JTable checkedOutTable;
    private DefaultTableModel tableModel;
    private NotificationService notificationService;
    
    // Color scheme
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color WARNING_COLOR = new Color(243, 156, 18);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color CARD_COLOR = Color.WHITE;

    public CheckInScreen(String warehouse, String userRole, String userName) {
        this.warehouse = warehouse;
        this.userRole = userRole;
        this.userName = userName;
        this.notificationService = new NotificationService();

        setTitle("Equipment Check-In System - " + warehouse);
        setSize(950, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Main container panel
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        
        // Input Panel
        JPanel inputPanel = createInputPanel();
        
        // Table Panel
        JPanel tablePanel = createTablePanel();
        
        // Button Panel
        JPanel buttonPanel = createButtonPanel();
        
        // Status Panel
        JPanel statusPanel = createStatusPanel();
        
        // Combine input and table
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBackground(BACKGROUND_COLOR);
        centerPanel.add(inputPanel);
        centerPanel.add(tablePanel);
        
        // Add all panels to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
        
        // Add action listeners
        setupActionListeners();
        
        // Load checked out equipment
        loadCheckedOutEquipment();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("⬅ EQUIPMENT CHECK-IN");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel warehouseLabel = new JLabel("Location: " + warehouse);
        warehouseLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        warehouseLabel.setForeground(new Color(236, 240, 241));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(PRIMARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(warehouseLabel, BorderLayout.SOUTH);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        
        return headerPanel;
    }
    
    private JPanel createInputPanel() {
        JPanel mainInputPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        mainInputPanel.setBackground(BACKGROUND_COLOR);
        
        // Left card - Equipment Information
        JPanel equipmentCard = new JPanel();
        equipmentCard.setLayout(new BorderLayout(10, 10));
        equipmentCard.setBackground(CARD_COLOR);
        equipmentCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel equipmentTitle = new JLabel("🔍 Equipment Information");
        equipmentTitle.setFont(new Font("Arial", Font.BOLD, 18));
        equipmentTitle.setForeground(PRIMARY_COLOR);
        
        JPanel fieldsPanel = new JPanel(new GridLayout(4, 2, 15, 15));
        fieldsPanel.setBackground(CARD_COLOR);
        fieldsPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        // Equipment ID
        JLabel idLabel = new JLabel("Equipment ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 14));
        equipmentIDField = new JTextField(20);
        equipmentIDField.setFont(new Font("Arial", Font.PLAIN, 14));
        equipmentIDField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            new EmptyBorder(5, 10, 5, 10)
        ));
        
        // Equipment Name
        JLabel nameLabel = new JLabel("Equipment Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        equipmentNameLabel = new JLabel("N/A");
        equipmentNameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        equipmentNameLabel.setForeground(new Color(127, 140, 141));
        
        // Equipment Status
        JLabel statusLabelText = new JLabel("Current Status:");
        statusLabelText.setFont(new Font("Arial", Font.BOLD, 14));
        equipmentStatusLabel = new JLabel("N/A");
        equipmentStatusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Equipment Location
        JLabel locationLabel = new JLabel("Checked Out To:");
        locationLabel.setFont(new Font("Arial", Font.BOLD, 14));
        equipmentLocationLabel = new JLabel("N/A");
        equipmentLocationLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        equipmentLocationLabel.setForeground(new Color(127, 140, 141));
        
        fieldsPanel.add(idLabel);
        fieldsPanel.add(equipmentIDField);
        fieldsPanel.add(nameLabel);
        fieldsPanel.add(equipmentNameLabel);
        fieldsPanel.add(statusLabelText);
        fieldsPanel.add(equipmentStatusLabel);
        fieldsPanel.add(locationLabel);
        fieldsPanel.add(equipmentLocationLabel);
        
        equipmentCard.add(equipmentTitle, BorderLayout.NORTH);
        equipmentCard.add(fieldsPanel, BorderLayout.CENTER);
        
        // Right card - Damage Reporting
        JPanel damageCard = new JPanel(new BorderLayout(10, 10));
        damageCard.setBackground(CARD_COLOR);
        damageCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DANGER_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel damageTitle = new JLabel("⚠ Damage Reporting");
        damageTitle.setFont(new Font("Arial", Font.BOLD, 18));
        damageTitle.setForeground(DANGER_COLOR);
        
        JPanel damageContentPanel = new JPanel(new BorderLayout(10, 10));
        damageContentPanel.setBackground(CARD_COLOR);
        damageContentPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        damagedCheckBox = new JCheckBox("Mark equipment as damaged");
        damagedCheckBox.setFont(new Font("Arial", Font.BOLD, 14));
        damagedCheckBox.setForeground(DANGER_COLOR);
        damagedCheckBox.setBackground(CARD_COLOR);
        damagedCheckBox.addActionListener(e -> {
            boolean selected = damagedCheckBox.isSelected();
            damageNotesArea.setEnabled(selected);
            if (selected) {
                damageNotesArea.requestFocus();
            }
        });
        
        JLabel notesLabel = new JLabel("Damage Description (required if damaged):");
        notesLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        notesLabel.setForeground(new Color(127, 140, 141));
        
        damageNotesArea = new JTextArea(5, 30);
        damageNotesArea.setFont(new Font("Arial", Font.PLAIN, 13));
        damageNotesArea.setLineWrap(true);
        damageNotesArea.setWrapStyleWord(true);
        damageNotesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            new EmptyBorder(8, 8, 8, 8)
        ));
        damageNotesArea.setEnabled(false);
        
        JScrollPane scrollPane = new JScrollPane(damageNotesArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 2));
        
        JPanel notesContainerPanel = new JPanel(new BorderLayout(5, 5));
        notesContainerPanel.setBackground(CARD_COLOR);
        notesContainerPanel.add(notesLabel, BorderLayout.NORTH);
        notesContainerPanel.add(scrollPane, BorderLayout.CENTER);
        
        damageContentPanel.add(damagedCheckBox, BorderLayout.NORTH);
        damageContentPanel.add(notesContainerPanel, BorderLayout.CENTER);
        
        damageCard.add(damageTitle, BorderLayout.NORTH);
        damageCard.add(damageContentPanel, BorderLayout.CENTER);
        
        mainInputPanel.add(equipmentCard);
        mainInputPanel.add(damageCard);
        
        return mainInputPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(CARD_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        // Title with refresh button
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_COLOR);
        
        JLabel tableTitle = new JLabel("Currently Checked Out Equipment");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(PRIMARY_COLOR);
        
        refreshButton = createStyledButton("↻ Refresh", PRIMARY_COLOR);
        refreshButton.setPreferredSize(new Dimension(130, 35));
        
        titlePanel.add(tableTitle, BorderLayout.WEST);
        titlePanel.add(refreshButton, BorderLayout.EAST);
        
        // Table
        tableModel = new DefaultTableModel(
            new String[]{"Equipment ID", "Equipment Name", "Location", "Status", "Check Out Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        checkedOutTable = new JTable(tableModel);
        checkedOutTable.setFont(new Font("Arial", Font.PLAIN, 13));
        checkedOutTable.setRowHeight(30);
        checkedOutTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        checkedOutTable.getTableHeader().setBackground(PRIMARY_COLOR);
        checkedOutTable.getTableHeader().setForeground(Color.WHITE);
        checkedOutTable.setSelectionBackground(new Color(52, 152, 219));
        checkedOutTable.setSelectionForeground(Color.WHITE);
        
        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < checkedOutTable.getColumnCount(); i++) {
            checkedOutTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        JScrollPane scrollPane = new JScrollPane(checkedOutTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        
        tablePanel.add(titlePanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        checkInButton = createStyledButton("✓ Check In Equipment", SUCCESS_COLOR);
        clearButton = createStyledButton("✕ Clear Form", WARNING_COLOR);
        backButton = createStyledButton("← Back to Main", new Color(52, 73, 94));
        
        Dimension buttonSize = new Dimension(200, 45);
        checkInButton.setPreferredSize(buttonSize);
        clearButton.setPreferredSize(buttonSize);
        backButton.setPreferredSize(buttonSize);
        
        buttonPanel.add(checkInButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(backButton);
        
        return buttonPanel;
    }
    
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(44, 62, 80));
        statusPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        statusLabel = new JLabel("Ready to check in equipment");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setHorizontalAlignment(JLabel.CENTER);
        
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        
        return statusPanel;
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
        
        // Hover effect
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
        // Equipment ID field - lookup on Enter or focus loss
        equipmentIDField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    lookupEquipment();
                }
            }
        });
        
        equipmentIDField.addActionListener(e -> lookupEquipment());
        
        // Check In button
        checkInButton.addActionListener(e -> checkInEquipment());
        
        // Clear button
        clearButton.addActionListener(e -> clearForm());
        
        // Refresh button
        refreshButton.addActionListener(e -> loadCheckedOutEquipment());
        
        // Back button
        backButton.addActionListener(e -> {
            new GBMainWindow(warehouse, userRole, userName).setVisible(true);
            dispose();
        });
        
        // Table selection
        checkedOutTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && checkedOutTable.getSelectedRow() != -1) {
                int selectedRow = checkedOutTable.getSelectedRow();
                String equipmentID = tableModel.getValueAt(selectedRow, 0).toString();
                equipmentIDField.setText(equipmentID);
                lookupEquipment();
            }
        });
    }
    
    private void lookupEquipment() {
        String idText = equipmentIDField.getText().trim();
        if (idText.isEmpty()) {
            updateStatus("Please enter an equipment ID", WARNING_COLOR);
            return;
        }
        
        try {
            int equipmentID = Integer.parseInt(idText);
            CheckInService service = new CheckInService();
            String[] details = service.getEquipmentDetails(equipmentID);
            
            if (details != null && !details[0].equals("N/A")) {
                equipmentNameLabel.setText(details[0]);
                equipmentLocationLabel.setText(details[2]);
                
                // Set status with color
                String status = details[1];
                equipmentStatusLabel.setText(status);
                
                if ("Checked Out".equals(status)) {
                    equipmentStatusLabel.setForeground(DANGER_COLOR);
                    updateStatus("Equipment is checked out - Ready to check in", SUCCESS_COLOR);
                    checkInButton.setEnabled(true);
                } else if ("Available".equals(status)) {
                    equipmentStatusLabel.setForeground(SUCCESS_COLOR);
                    updateStatus("Equipment is already available", WARNING_COLOR);
                    checkInButton.setEnabled(false);
                } else {
                    equipmentStatusLabel.setForeground(WARNING_COLOR);
                    updateStatus("Equipment status: " + status, WARNING_COLOR);
                    checkInButton.setEnabled(false);
                }
            } else {
                updateStatus("Equipment ID not found", DANGER_COLOR);
                clearEquipmentInfo();
            }
        } catch (NumberFormatException e) {
            updateStatus("Invalid equipment ID format", DANGER_COLOR);
            clearEquipmentInfo();
        }
    }
    
    private void checkInEquipment() {
        String idText = equipmentIDField.getText().trim();
        if (idText.isEmpty()) {
            updateStatus("Please enter an equipment ID", WARNING_COLOR);
            return;
        }
        
        boolean isDamaged = damagedCheckBox.isSelected();
        String damageNotes = damageNotesArea.getText().trim();
        
        if (isDamaged && damageNotes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please provide a description of the damage.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE);
            damageNotesArea.requestFocus();
            return;
        }
        
        try {
            int equipmentID = Integer.parseInt(idText);
            
            // Get equipment name from database (not from label which might be stale)
            String equipmentName = getEquipmentName(equipmentID);
            if (equipmentName == null) {
                updateStatus("Equipment not found", DANGER_COLOR);
                return;
            }
            
            CheckInService service = new CheckInService();
            
            // First, get the employee who had the equipment
            String employeeID = getEmployeeWithEquipment(equipmentID);
            String employeeName = getEmployeeNameByID(employeeID);
            
            // Process check-in
            String result = service.processCheckIn(equipmentID);
            
            if (result.contains("successfully")) {
                // If equipment is damaged, update status
                if (isDamaged) {
                    updateEquipmentToDamaged(equipmentID, damageNotes, warehouse, employeeName);
                    
                    updateStatus("✓ Equipment checked in as DAMAGED", WARNING_COLOR);
                    JOptionPane.showMessageDialog(this,
                        "Equipment marked as DAMAGED and ready for review.",
                        "Damage Reported",
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    updateStatus("✓ " + result, SUCCESS_COLOR);
                    
                    // Send notifications to employees with pending orders for this equipment
                    notifyWaitingEmployees(equipmentID, equipmentName);
                }
                
                clearForm();
                loadCheckedOutEquipment();
                
                // Flash success
                Timer timer = new Timer(3000, e -> updateStatus("Ready to check in equipment", PRIMARY_COLOR));
                timer.setRepeats(false);
                timer.start();
            } else {
                updateStatus("✗ " + result, DANGER_COLOR);
            }
        } catch (NumberFormatException e) {
            updateStatus("Invalid equipment ID", DANGER_COLOR);
        }
    }
    
    private String getEquipmentName(int equipmentID) {
        String query = "SELECT name FROM Equipment WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, equipmentID);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private String getEmployeeWithEquipment(int equipmentID) {
        String query = "SELECT location FROM Equipment WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, equipmentID);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("location");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private void updateEquipmentToDamaged(int equipmentID, String damageNotes, String reportedBy, String lastEmployee) {
        // Get the original warehouse location for this equipment
        String originalLocation = getOriginalWarehouseLocation(equipmentID);
        
        // Use 'Maintenance' status since 'Damaged' is not in the CHECK constraint
        String query = "UPDATE Equipment SET status = 'Maintenance', location = ?, damageNotes = ?, damagedBy = ?, lastEmployeeWithEquipment = ?, damageDate = GETDATE() WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, originalLocation);
            pstmt.setString(2, damageNotes);
            pstmt.setString(3, reportedBy);
            pstmt.setString(4, lastEmployee != null ? lastEmployee : "Unknown");
            pstmt.setInt(5, equipmentID);
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Updated " + rowsAffected + " rows to Maintenance status (damaged) for equipment " + equipmentID);
        } catch (SQLException e) {
            System.err.println("Error updating equipment to damaged: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private String getEmployeeNameByID(String employeeID) {
        if (employeeID == null || employeeID.trim().isEmpty()) {
            return "Unknown";
        }
        
        String query = "SELECT name FROM MaintenanceEmployee WHERE employeeID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, Integer.parseInt(employeeID));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
        return "Unknown";
    }
    
    private String getOriginalWarehouseLocation(int equipmentID) {
        // Query Orders table to find where this equipment should be located
        String query = "SELECT TOP 1 warehouse FROM Orders WHERE equipmentID = ? AND status = 'Approved' ORDER BY orderDate DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, equipmentID);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("warehouse");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Default to current warehouse if can't find order
        return warehouse;
    }
    
    private void notifyWaitingEmployees(int equipmentID, String equipmentName) {
        // Find employees with approved orders for this equipment
        String query = "SELECT DISTINCT requestedBy FROM Orders WHERE equipmentID = ? AND status = 'Approved'";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, equipmentID);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String username = rs.getString("requestedBy");
                int employeeID = getEmployeeIDByUsername(username);
                
                if (employeeID > 0) {
                    String message = "Good news! " + equipmentName + " (ID: " + equipmentID + 
                                   ") has been checked in and is now available for pickup.";
                    notificationService.createNotification(
                        "MaintenanceEmployee",
                        String.valueOf(employeeID),
                        message,
                        "Equipment Available"
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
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
    
    private void loadCheckedOutEquipment() {
        tableModel.setRowCount(0);
        CheckInService service = new CheckInService();
        java.util.List<String[]> checkedOutEquipment = service.getCheckedOutEquipment(warehouse);
        
        for (String[] equipment : checkedOutEquipment) {
            tableModel.addRow(equipment);
        }
        
        updateStatus("Loaded " + checkedOutEquipment.size() + " checked out items", PRIMARY_COLOR);
    }
    
    private void clearForm() {
        equipmentIDField.setText("");
        clearEquipmentInfo();
        damagedCheckBox.setSelected(false);
        damageNotesArea.setText("");
        damageNotesArea.setEnabled(false);
        checkedOutTable.clearSelection();
        checkInButton.setEnabled(true);
        updateStatus("Form cleared - Ready for next check-in", PRIMARY_COLOR);
    }
    
    private void clearEquipmentInfo() {
        equipmentNameLabel.setText("N/A");
        equipmentStatusLabel.setText("N/A");
        equipmentStatusLabel.setForeground(new Color(127, 140, 141));
        equipmentLocationLabel.setText("N/A");
    }
    
    private void updateStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.getParent().setBackground(color.darker());
    }
}
