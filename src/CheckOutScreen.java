import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class CheckOutScreen extends JFrame {
    private String warehouse;
    private String userRole;
    private String userName;
    private JTextField employeeIDField;
    private JTextField employeeNameField;
    private JTextField employeeCredentialsField;
    private JTextField equipmentIDField;
    private JLabel statusLabel;
    private JButton addButton;
    private JButton checkOutButton;
    private JButton removeButton;
    private JButton clearAllButton;
    private JButton backButton;
    private JTable checkOutTable;
    private DefaultTableModel tableModel;
    
    // Color scheme
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color WARNING_COLOR = new Color(243, 156, 18);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color CARD_COLOR = Color.WHITE;

    public CheckOutScreen(String warehouse, String userRole, String userName) {
        this.warehouse = warehouse;
        this.userRole = userRole;
        this.userName = userName;

        setTitle("Equipment Check-Out System - " + warehouse);
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        
        // Employee Panel
        JPanel employeePanel = createEmployeePanel();
        
        // Equipment Panel
        JPanel equipmentPanel = createEquipmentPanel();
        
        // Table Panel
        JPanel tablePanel = createTablePanel();
        
        // Button Panel
        JPanel buttonPanel = createButtonPanel();
        
        // Status Panel
        JPanel statusPanel = createStatusPanel();
        
        // Combine employee and equipment panels
        JPanel topInputPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        topInputPanel.setBackground(BACKGROUND_COLOR);
        topInputPanel.setBorder(new EmptyBorder(20, 20, 10, 20));
        topInputPanel.add(employeePanel);
        topInputPanel.add(equipmentPanel);
        
        // Combine all center content
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(BACKGROUND_COLOR);
        centerPanel.add(topInputPanel, BorderLayout.NORTH);
        
        JPanel tablePanelContainer = new JPanel(new BorderLayout());
        tablePanelContainer.setBackground(BACKGROUND_COLOR);
        tablePanelContainer.setBorder(new EmptyBorder(0, 20, 10, 20));
        tablePanelContainer.add(tablePanel, BorderLayout.CENTER);
        centerPanel.add(tablePanelContainer, BorderLayout.CENTER);
        
        // Add all panels to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add to frame
        add(mainPanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
        
        // Setup action listeners
        setupActionListeners();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(PRIMARY_COLOR);
        
        JLabel titleLabel = new JLabel("➡ EQUIPMENT CHECK-OUT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel warehouseLabel = new JLabel("Location: " + warehouse);
        warehouseLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        warehouseLabel.setForeground(new Color(236, 240, 241));
        warehouseLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(warehouseLabel);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        
        return headerPanel;
    }
    
    private JPanel createEmployeePanel() {
        JPanel employeePanel = new JPanel(new BorderLayout(10, 10));
        employeePanel.setBackground(CARD_COLOR);
        employeePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel title = new JLabel("👤 Employee Information");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(PRIMARY_COLOR);
        
        JPanel fieldsPanel = new JPanel(new GridLayout(3, 2, 10, 12));
        fieldsPanel.setBackground(CARD_COLOR);
        
        JLabel idLabel = new JLabel("Employee ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        JLabel credLabel = new JLabel("Credentials:");
        credLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        employeeIDField = new JTextField();
        employeeIDField.setFont(new Font("Arial", Font.PLAIN, 14));
        employeeIDField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            new EmptyBorder(5, 10, 5, 10)
        ));
        
        employeeNameField = new JTextField();
        employeeNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        employeeNameField.setEditable(false);
        employeeNameField.setBackground(new Color(236, 240, 241));
        employeeNameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            new EmptyBorder(5, 10, 5, 10)
        ));
        
        employeeCredentialsField = new JTextField();
        employeeCredentialsField.setFont(new Font("Arial", Font.PLAIN, 12));
        employeeCredentialsField.setEditable(false);
        employeeCredentialsField.setBackground(new Color(236, 240, 241));
        employeeCredentialsField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            new EmptyBorder(5, 10, 5, 10)
        ));
        
        fieldsPanel.add(idLabel);
        fieldsPanel.add(employeeIDField);
        fieldsPanel.add(nameLabel);
        fieldsPanel.add(employeeNameField);
        fieldsPanel.add(credLabel);
        fieldsPanel.add(employeeCredentialsField);
        
        employeePanel.add(title, BorderLayout.NORTH);
        employeePanel.add(fieldsPanel, BorderLayout.CENTER);
        
        return employeePanel;
    }
    
    private JPanel createEquipmentPanel() {
        JPanel equipmentPanel = new JPanel(new BorderLayout(10, 10));
        equipmentPanel.setBackground(CARD_COLOR);
        equipmentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel title = new JLabel("🔧 Equipment Selection");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(PRIMARY_COLOR);
        
        JPanel fieldsPanel = new JPanel(new BorderLayout(10, 10));
        fieldsPanel.setBackground(CARD_COLOR);
        
        JLabel idLabel = new JLabel("Equipment ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        equipmentIDField = new JTextField();
        equipmentIDField.setFont(new Font("Arial", Font.PLAIN, 14));
        equipmentIDField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            new EmptyBorder(5, 10, 5, 10)
        ));
        
        addButton = createStyledButton("+ Add to Cart", SUCCESS_COLOR);
        addButton.setPreferredSize(new Dimension(150, 40));
        
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBackground(CARD_COLOR);
        inputPanel.add(equipmentIDField, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);
        
        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setBackground(CARD_COLOR);
        contentPanel.add(idLabel, BorderLayout.NORTH);
        contentPanel.add(inputPanel, BorderLayout.CENTER);
        
        equipmentPanel.add(title, BorderLayout.NORTH);
        equipmentPanel.add(contentPanel, BorderLayout.CENTER);
        
        return equipmentPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(CARD_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARD_COLOR);
        
        JLabel tableTitle = new JLabel("📋 Check-Out Cart");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(PRIMARY_COLOR);
        
        removeButton = createStyledButton("− Remove Selected", DANGER_COLOR);
        removeButton.setPreferredSize(new Dimension(150, 30));
        
        titlePanel.add(tableTitle, BorderLayout.WEST);
        titlePanel.add(removeButton, BorderLayout.EAST);
        
        // Table
        tableModel = new DefaultTableModel(
            new String[]{"Equipment ID", "Description", "Required Credentials", "Location"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        checkOutTable = new JTable(tableModel);
        checkOutTable.setFont(new Font("Arial", Font.PLAIN, 13));
        checkOutTable.setRowHeight(35);
        checkOutTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        checkOutTable.getTableHeader().setBackground(PRIMARY_COLOR);
        checkOutTable.getTableHeader().setForeground(Color.WHITE);
        checkOutTable.setSelectionBackground(new Color(52, 152, 219));
        checkOutTable.setSelectionForeground(Color.WHITE);
        
        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < checkOutTable.getColumnCount(); i++) {
            checkOutTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        JScrollPane scrollPane = new JScrollPane(checkOutTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        
        tablePanel.add(titlePanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        checkOutButton = createStyledButton("✓ Complete Check-Out", SUCCESS_COLOR);
        clearAllButton = createStyledButton("✕ Clear All", WARNING_COLOR);
        backButton = createStyledButton("← Back to Main", new Color(52, 73, 94));
        
        Dimension buttonSize = new Dimension(220, 45);
        checkOutButton.setPreferredSize(buttonSize);
        clearAllButton.setPreferredSize(buttonSize);
        backButton.setPreferredSize(buttonSize);
        
        buttonPanel.add(checkOutButton);
        buttonPanel.add(clearAllButton);
        buttonPanel.add(backButton);
        
        return buttonPanel;
    }
    
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(44, 62, 80));
        statusPanel.setBorder(new EmptyBorder(12, 20, 12, 20));
        
        statusLabel = new JLabel("Enter Employee ID to begin");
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
        // Add document listener to the employee ID field
        employeeIDField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateEmployeeName();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateEmployeeName();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateEmployeeName();
            }
        });

        addButton.addActionListener(e -> addEquipmentToTable());
        removeButton.addActionListener(e -> removeSelectedEquipment());
        checkOutButton.addActionListener(e -> checkOutEquipment());
        clearAllButton.addActionListener(e -> clearAll());
        backButton.addActionListener(e -> {
            dispose();
            new GBMainWindow(warehouse, userRole, userName).setVisible(true);
        });
    }
    
    private void updateEmployeeName() {
        String employeeIDText = employeeIDField.getText().trim();
        if (employeeIDText.isEmpty()) {
            employeeNameField.setText("");
            employeeCredentialsField.setText("");
            updateStatus("Enter Employee ID to begin", new Color(44, 62, 80));
            return;
        }

        try {
            int employeeID = Integer.parseInt(employeeIDText);
            CheckOutService checkOutService = new CheckOutService();
            MaintenanceEmployee maintenanceEmployee = checkOutService.getMaintenanceEmployee(employeeID);
            if (maintenanceEmployee != null) {
                employeeNameField.setText(maintenanceEmployee.getName());
                employeeCredentialsField.setText(maintenanceEmployee.getCredentials());
                employeeIDField.setEditable(false);
                employeeIDField.setBackground(new Color(236, 240, 241));
                updateStatus("✓ Employee validated - Ready to add equipment", SUCCESS_COLOR);
            } else {
                employeeNameField.setText("");
                employeeCredentialsField.setText("");
                updateStatus("✗ Employee not found", DANGER_COLOR);
            }
        } catch (NumberFormatException e) {
            employeeNameField.setText("");
            employeeCredentialsField.setText("");
            updateStatus("✗ Invalid Employee ID format", DANGER_COLOR);
        }
    }
    
    private void addEquipmentToTable() {
        if (employeeIDField.getText().trim().isEmpty()) {
            updateStatus("✗ Please enter employee ID first", WARNING_COLOR);
            return;
        }
        
        if (equipmentIDField.getText().trim().isEmpty()) {
            updateStatus("✗ Please enter equipment ID", WARNING_COLOR);
            return;
        }
        
        try {
            int employeeID = Integer.parseInt(employeeIDField.getText().trim());
            int equipmentID = Integer.parseInt(equipmentIDField.getText().trim());

            CheckOutService checkOutService = new CheckOutService();
            String[] equipmentDetails = checkOutService.getEquipmentDetails(equipmentID);

            // Check if equipment exists
            if (equipmentDetails[0].equals("N/A")) {
                updateStatus("✗ Equipment ID not found", DANGER_COLOR);
                return;
            }

            // Check employee credentials
            if (!checkOutService.checkEmployeeCredentials(employeeID, equipmentID)) {
                String required = equipmentDetails[1] != null && !equipmentDetails[1].isEmpty() ? equipmentDetails[1] : "None";
                updateStatus("✗ Employee lacks required credentials: " + required, DANGER_COLOR);
                return;
            }

            // Check if equipment ID is already in the table
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if ((int) tableModel.getValueAt(i, 0) == equipmentID) {
                    updateStatus("✗ Equipment is already in cart", WARNING_COLOR);
                    return;
                }
            }

            // Add to cart
            tableModel.addRow(new Object[]{
                equipmentID, 
                equipmentDetails[0], 
                equipmentDetails[1] != null ? equipmentDetails[1] : "None", 
                equipmentDetails[2] != null ? equipmentDetails[2] : "Warehouse"
            });
            updateStatus("✓ Equipment " + equipmentID + " added to cart", SUCCESS_COLOR);
            equipmentIDField.setText("");
            equipmentIDField.requestFocus();
        } catch (NumberFormatException e) {
            updateStatus("✗ Invalid equipment ID format", DANGER_COLOR);
        }
    }
    
    private void checkOutEquipment() {
        int rowCount = tableModel.getRowCount();
        if (rowCount == 0) {
            updateStatus("✗ No equipment in cart to check out", WARNING_COLOR);
            return;
        }

        try {
            CheckOutService checkOutService = new CheckOutService();
            int employeeID = Integer.parseInt(employeeIDField.getText().trim());
            
            int successCount = 0;
            int failCount = 0;

            for (int i = 0; i < rowCount; i++) {
                int equipmentID = (int) tableModel.getValueAt(i, 0);
                String result = checkOutService.processCheckOut(employeeID, equipmentID);
                if (result.contains("successfully")) {
                    successCount++;
                } else {
                    failCount++;
                }
            }

            // Clear the table after checking out
            tableModel.setRowCount(0);
            employeeIDField.setText("");
            employeeNameField.setText("");
            employeeCredentialsField.setText("");
            equipmentIDField.setText("");
            employeeIDField.setEditable(true);
            employeeIDField.setBackground(Color.WHITE);
            
            if (failCount == 0) {
                updateStatus("✓ Check-out complete! " + successCount + " items checked out successfully", SUCCESS_COLOR);
                
                // Show success dialog
                JOptionPane.showMessageDialog(this, 
                    "Check-out completed successfully!\n" + 
                    successCount + " item(s) checked out.\n" +
                    "Return date: 2 weeks from today",
                    "Check-Out Complete", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                updateStatus("⚠ Partial success: " + successCount + " succeeded, " + failCount + " failed", WARNING_COLOR);
            }
        } catch (NumberFormatException e) {
            updateStatus("✗ Invalid employee ID", DANGER_COLOR);
        }
    }
    
    private void removeSelectedEquipment() {
        int selectedRow = checkOutTable.getSelectedRow();
        if (selectedRow == -1) {
            updateStatus("✗ Please select an item to remove", WARNING_COLOR);
            return;
        }
        
        int equipmentID = (int) tableModel.getValueAt(selectedRow, 0);
        tableModel.removeRow(selectedRow);
        updateStatus("✓ Equipment " + equipmentID + " removed from cart", SUCCESS_COLOR);
    }
    
    private void clearAll() {
        if (tableModel.getRowCount() == 0) {
            updateStatus("Cart is already empty", WARNING_COLOR);
            return;
        }
        
        int response = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to clear all items from the cart?", 
            "Clear Cart", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (response == JOptionPane.YES_OPTION) {
            tableModel.setRowCount(0);
            employeeIDField.setText("");
            employeeNameField.setText("");
            employeeCredentialsField.setText("");
            equipmentIDField.setText("");
            employeeIDField.setEditable(true);
            employeeIDField.setBackground(Color.WHITE);
            updateStatus("Cart cleared - Ready for new check-out", PRIMARY_COLOR);
        }
    }
    
    private void updateStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.getParent().setBackground(color.darker());
        statusLabel.setForeground(Color.WHITE);
    }
}
