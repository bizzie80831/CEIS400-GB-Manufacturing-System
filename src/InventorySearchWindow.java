import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * InventorySearchWindow - Manage Inventory with Search and Add modes
 */
public class InventorySearchWindow extends JFrame {
    
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(243, 156, 18);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    
    private String currentWarehouse;
    private String userRole;
    private String userName;
    private boolean isAddMode = false;  // Toggle between Search and Add mode
    
    // Search mode components
    private JTextField searchField;
    private JComboBox<String> searchTypeComboBox;
    private JComboBox<String> statusFilterComboBox;
    private JComboBox<String> warehouseFilterComboBox;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JButton searchButton;
    private JButton clearButton;
    
    // Add mode components
    private JTextField equipmentNameField;
    private JComboBox<String> equipmentTypeCombo;
    private JComboBox<String> certificationCombo;
    private JComboBox<String> orderCombo;
    private JTextArea notesArea;
    private JButton addEquipmentButton;
    private JButton clearAddButton;
    
    // Shared components
    private JButton toggleModeButton;
    private JButton backButton;
    private JLabel statusLabel;
    private JPanel contentPanel;
    
    private final String[] EQUIPMENT_TYPES = {
        "-- Select Type --",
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
        "Other"
    };
    
    private final String[] CERTIFICATION_TYPES = {
        "-- None / No Certification Required --",
        "Forklift Operator",
        "Crane Operator",
        "Welding Certification",
        "CNC Programming",
        "Electrical Safety",
        "Confined Space",
        "OSHA 10",
        "OSHA 30",
        "Hazmat Handler",
        "Lockout/Tagout",
        "Fall Protection",
        "Machine Operator Level 1",
        "Machine Operator Level 2",
        "Quality Inspector"
    };

    public InventorySearchWindow(String warehouse, String userRole, String userName) {
        try {
            this.currentWarehouse = warehouse;
            this.userRole = userRole;
            this.userName = userName;
            
            setTitle("Manage Inventory - " + warehouse);
            setSize(1300, 800);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLocationRelativeTo(null);
            getContentPane().setBackground(BACKGROUND_COLOR);
            
            JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
            mainPanel.setBackground(BACKGROUND_COLOR);
            mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
            
            mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
            mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);
            
            // Content panel that switches between modes
            contentPanel = new JPanel(new BorderLayout());
            contentPanel.setBackground(BACKGROUND_COLOR);
            showSearchMode();  // Start in search mode
            
            mainPanel.add(contentPanel, BorderLayout.CENTER);
            
            add(mainPanel);
        } catch (Exception e) {
            System.err.println("Error creating InventorySearchWindow: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error opening Manage Inventory window:\n" + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(PRIMARY_COLOR);
        
        JLabel titleLabel = new JLabel("🛠️ MANAGE INVENTORY");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Search existing equipment or add new inventory");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        titlePanel.add(subtitleLabel);
        
        // Right side buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        
        toggleModeButton = createStyledButton("➕ Add New Equipment", SUCCESS_COLOR);
        toggleModeButton.setPreferredSize(new Dimension(190, 40));
        toggleModeButton.addActionListener(e -> toggleMode());
        
        backButton = createStyledButton("← Back to Main", new Color(52, 73, 94));
        backButton.setPreferredSize(new Dimension(150, 40));
        backButton.addActionListener(e -> {
            dispose();
            new GBMainWindow(currentWarehouse, userRole, userName).setVisible(true);
        });
        
        buttonPanel.add(toggleModeButton);
        buttonPanel.add(backButton);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private void toggleMode() {
        isAddMode = !isAddMode;
        if (isAddMode) {
            showAddMode();
            toggleModeButton.setText("🔍 Search Equipment");
            toggleModeButton.setBackground(PRIMARY_COLOR);
        } else {
            showSearchMode();
            toggleModeButton.setText("➕ Add New Equipment");
            toggleModeButton.setBackground(SUCCESS_COLOR);
        }
    }
    
    private void showSearchMode() {
        contentPanel.removeAll();
        contentPanel.add(createSearchPanel(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
        updateStatus("Search mode - Enter criteria to find equipment", PRIMARY_COLOR);
    }
    
    private void showAddMode() {
        contentPanel.removeAll();
        contentPanel.add(createAddPanel(), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
        updateStatus("Add mode - Enter new equipment details", SUCCESS_COLOR);
    }
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(15, 15));
        searchPanel.setBackground(BACKGROUND_COLOR);
        
        // Search form card
        JPanel searchCard = new JPanel(new BorderLayout(10, 10));
        searchCard.setBackground(CARD_COLOR);
        searchCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel searchTitle = new JLabel("🔍 Search Equipment");
        searchTitle.setFont(new Font("Arial", Font.BOLD, 18));
        searchTitle.setForeground(PRIMARY_COLOR);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Row 1 - Labels
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.25;
        formPanel.add(createLabel("Search Term:"), gbc);
        
        gbc.gridx = 1;
        formPanel.add(createLabel("Search By:"), gbc);
        
        gbc.gridx = 2;
        formPanel.add(createLabel("Status Filter:"), gbc);
        
        gbc.gridx = 3;
        formPanel.add(createLabel("Warehouse:"), gbc);
        
        // Row 2 - Fields
        gbc.gridy = 1;
        gbc.gridx = 0;
        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(searchField, gbc);
        
        gbc.gridx = 1;
        searchTypeComboBox = new JComboBox<>(new String[]{"Name", "ID", "Type"});
        searchTypeComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(searchTypeComboBox, gbc);
        
        gbc.gridx = 2;
        statusFilterComboBox = new JComboBox<>(new String[]{"All", "Available", "Checked Out", "Maintenance", "Out of Service"});
        statusFilterComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(statusFilterComboBox, gbc);
        
        gbc.gridx = 3;
        warehouseFilterComboBox = new JComboBox<>(new String[]{"All Warehouses", "Elk Grove Village, IL", "Itasca, IL", "Villa Park, IL"});
        warehouseFilterComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(warehouseFilterComboBox, gbc);
        
        // Row 3 - Buttons
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        JPanel searchButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchButtonPanel.setBackground(CARD_COLOR);
        searchButton = createStyledButton("Search", PRIMARY_COLOR);
        searchButton.setPreferredSize(new Dimension(100, 35));
        searchButton.addActionListener(e -> performSearch());
        clearButton = createStyledButton("Clear", WARNING_COLOR);
        clearButton.setPreferredSize(new Dimension(80, 35));
        clearButton.addActionListener(e -> clearSearchFilters());
        searchButtonPanel.add(searchButton);
        searchButtonPanel.add(clearButton);
        formPanel.add(searchButtonPanel, gbc);
        
        searchCard.add(searchTitle, BorderLayout.NORTH);
        searchCard.add(formPanel, BorderLayout.CENTER);
        
        // Results table card
        JPanel resultsCard = new JPanel(new BorderLayout(10, 10));
        resultsCard.setBackground(CARD_COLOR);
        resultsCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(142, 68, 173), 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel resultsTitle = new JLabel("📊 Search Results");
        resultsTitle.setFont(new Font("Arial", Font.BOLD, 18));
        resultsTitle.setForeground(new Color(142, 68, 173));
        
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Status", "Location", "Certification"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        resultsTable = new JTable(tableModel);
        resultsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        resultsTable.setRowHeight(28);
        resultsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        resultsTable.getTableHeader().setBackground(new Color(142, 68, 173));
        resultsTable.getTableHeader().setForeground(Color.WHITE);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < resultsTable.getColumnCount(); i++) {
            resultsTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        
        resultsCard.add(resultsTitle, BorderLayout.NORTH);
        resultsCard.add(scrollPane, BorderLayout.CENTER);
        
        searchPanel.add(searchCard, BorderLayout.NORTH);
        searchPanel.add(resultsCard, BorderLayout.CENTER);
        
        return searchPanel;
    }
    
    private JPanel createAddPanel() {
        JPanel addPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        addPanel.setBackground(BACKGROUND_COLOR);
        
        // Add form card
        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBackground(CARD_COLOR);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SUCCESS_COLOR, 2),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel formTitle = new JLabel("➕ Add New Equipment");
        formTitle.setFont(new Font("Arial", Font.BOLD, 20));
        formTitle.setForeground(SUCCESS_COLOR);
        
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setBackground(CARD_COLOR);
        
        // Equipment Type
        fieldsPanel.add(createFieldLabel("Equipment Type:"));
        equipmentTypeCombo = new JComboBox<>(EQUIPMENT_TYPES);
        equipmentTypeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        equipmentTypeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        equipmentTypeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(equipmentTypeCombo);
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Equipment Name
        fieldsPanel.add(createFieldLabel("Equipment Name / Model:"));
        equipmentNameField = new JTextField();
        equipmentNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        equipmentNameField.setPreferredSize(new Dimension(500, 35));
        equipmentNameField.setMaximumSize(new Dimension(500, 35));
        equipmentNameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(equipmentNameField);
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Certification Requirements
        fieldsPanel.add(createFieldLabel("Certification Requirements:"));
        certificationCombo = new JComboBox<>(CERTIFICATION_TYPES);
        certificationCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        certificationCombo.setPreferredSize(new Dimension(500, 35));
        certificationCombo.setMaximumSize(new Dimension(500, 35));
        certificationCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(certificationCombo);
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Link to Order (optional)
        fieldsPanel.add(createFieldLabel("Link to Order (if fulfilling approved order):"));
        orderCombo = new JComboBox<>();
        orderCombo.addItem("-- None / Not linked to order --");
        loadPendingOrders();
        orderCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        orderCombo.setPreferredSize(new Dimension(500, 35));
        orderCombo.setMaximumSize(new Dimension(500, 35));
        orderCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(orderCombo);
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Notes
        fieldsPanel.add(createFieldLabel("Notes:"));
        notesArea = new JTextArea(3, 20);
        notesArea.setFont(new Font("Arial", Font.PLAIN, 13));
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(8, 8, 8, 8)
        ));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        notesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(notesScroll);
        fieldsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(CARD_COLOR);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        addEquipmentButton = createStyledButton("✓ Add to Inventory", SUCCESS_COLOR);
        addEquipmentButton.setPreferredSize(new Dimension(160, 40));
        addEquipmentButton.addActionListener(e -> addEquipment());
        
        clearAddButton = createStyledButton("✕ Clear Form", WARNING_COLOR);
        clearAddButton.setPreferredSize(new Dimension(120, 40));
        clearAddButton.addActionListener(e -> clearAddForm());
        
        buttonPanel.add(addEquipmentButton);
        buttonPanel.add(clearAddButton);
        fieldsPanel.add(buttonPanel);
        
        formCard.add(formTitle, BorderLayout.NORTH);
        formCard.add(fieldsPanel, BorderLayout.CENTER);
        
        // Info panel
        JPanel infoCard = new JPanel(new BorderLayout(10, 10));
        infoCard.setBackground(CARD_COLOR);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel infoTitle = new JLabel("ℹ️ Information");
        infoTitle.setFont(new Font("Arial", Font.BOLD, 20));
        infoTitle.setForeground(new Color(52, 152, 219));
        
        JTextArea infoText = new JTextArea();
        infoText.setText(
            "Adding New Equipment:\n\n" +
            "• Equipment ID will be automatically assigned\n\n" +
            "• Equipment will be added to: " + currentWarehouse + "\n\n" +
            "• New equipment status is automatically set to 'Available'\n\n" +
            "• Link to an approved order to fulfill it and notify the requester\n\n" +
            "• Requester will be notified when their order is fulfilled\n\n" +
            "• Equipment can be checked out immediately after being added\n\n" +
            "• Select certification if equipment requires special training to operate"
        );
        infoText.setFont(new Font("Arial", Font.PLAIN, 14));
        infoText.setEditable(false);
        infoText.setOpaque(false);
        infoText.setWrapStyleWord(true);
        infoText.setLineWrap(true);
        
        infoCard.add(infoTitle, BorderLayout.NORTH);
        infoCard.add(infoText, BorderLayout.CENTER);
        
        addPanel.add(formCard);
        addPanel.add(infoCard);
        
        return addPanel;
    }
    
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(44, 62, 80));
        footerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setHorizontalAlignment(JLabel.CENTER);
        
        footerPanel.add(statusLabel, BorderLayout.CENTER);
        
        return footerPanel;
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(new Color(52, 73, 94));
        return label;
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
    
    private void performSearch() {
        tableModel.setRowCount(0);
        
        String searchTerm = searchField.getText().trim();
        String searchBy = (String) searchTypeComboBox.getSelectedItem();
        String statusFilter = (String) statusFilterComboBox.getSelectedItem();
        String warehouseFilter = (String) warehouseFilterComboBox.getSelectedItem();
        
        StringBuilder query = new StringBuilder("SELECT equipmentID, name, status, location, requiresCertificationNames FROM Equipment WHERE 1=1");
        
        if (!searchTerm.isEmpty()) {
            switch (searchBy) {
                case "Name":
                    query.append(" AND name LIKE '%").append(searchTerm).append("%'");
                    break;
                case "ID":
                    query.append(" AND equipmentID = ").append(searchTerm);
                    break;
                case "Type":
                    query.append(" AND name LIKE '%").append(searchTerm).append("%'");
                    break;
            }
        }
        
        if (!statusFilter.equals("All")) {
            query.append(" AND status = '").append(statusFilter).append("'");
        }
        
        if (!warehouseFilter.equals("All Warehouses")) {
            query.append(" AND location = '").append(warehouseFilter).append("'");
        }
        
        try (Connection conn = DBConnect.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query.toString())) {
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("equipmentID"),
                    rs.getString("name"),
                    rs.getString("status"),
                    rs.getString("location"),
                    rs.getString("requiresCertificationNames")
                });
            }
            
            updateStatus("Found " + tableModel.getRowCount() + " equipment items", PRIMARY_COLOR);
            
        } catch (SQLException e) {
            e.printStackTrace();
            updateStatus("Error searching: " + e.getMessage(), DANGER_COLOR);
        }
    }
    
    private void clearSearchFilters() {
        searchField.setText("");
        searchTypeComboBox.setSelectedIndex(0);
        statusFilterComboBox.setSelectedIndex(0);
        warehouseFilterComboBox.setSelectedIndex(0);
        tableModel.setRowCount(0);
        updateStatus("Search cleared", WARNING_COLOR);
    }
    
    private void loadPendingOrders() {
        try {
            String query = "SELECT orderID, equipmentName, quantity FROM Orders " +
                          "WHERE warehouse = ? AND status = 'Approved' ORDER BY orderDate DESC";
            
            try (Connection conn = DBConnect.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                
                pstmt.setString(1, currentWarehouse);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    int orderID = rs.getInt("orderID");
                    String equipmentName = rs.getString("equipmentName");
                    int qty = rs.getInt("quantity");
                    orderCombo.addItem("Order #" + orderID + " - " + equipmentName + " (Qty: " + qty + ")");
                }
                
            }
        } catch (Exception e) {
            System.err.println("Error loading pending orders: " + e.getMessage());
            e.printStackTrace();
            // Don't fail - just continue with no orders available
        }
    }
    
    private void addEquipment() {
        // Validate
        String equipmentType = (String) equipmentTypeCombo.getSelectedItem();
        if (equipmentType == null || equipmentType.equals("-- Select Type --")) {
            updateStatus("Please select equipment type", DANGER_COLOR);
            JOptionPane.showMessageDialog(this, "Please select an equipment type.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String equipmentName = equipmentNameField.getText().trim();
        if (equipmentName.isEmpty()) {
            updateStatus("Please enter equipment name", DANGER_COLOR);
            JOptionPane.showMessageDialog(this, "Please enter equipment name/model.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String fullName = equipmentType + " - " + equipmentName;
        String certification = (String) certificationCombo.getSelectedItem();
        if (certification.startsWith("-- None")) {
            certification = null;
        }

        String selectedOrder = (String) orderCombo.getSelectedItem();
        
        // Insert equipment with auto-generated ID - always Available status
        String insertQuery = "INSERT INTO Equipment (name, status, location, requiresCertificationNames) " +
                           "VALUES (?, 'Available', ?, ?)";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, fullName);
            pstmt.setString(2, currentWarehouse);
            pstmt.setString(3, certification);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                int newEquipmentID = 0;
                if (rs.next()) {
                    newEquipmentID = rs.getInt(1);
                }
                
                // If linked to order, update order status and notify
                if (selectedOrder != null && !selectedOrder.startsWith("-- None")) {
                    String orderIDStr = selectedOrder.substring(selectedOrder.indexOf("#") + 1, selectedOrder.indexOf(" -"));
                    int orderID = Integer.parseInt(orderIDStr);
                    
                    updateOrderAndNotify(orderID, newEquipmentID, fullName);
                }
                
                updateStatus("✓ Equipment added successfully! ID: " + newEquipmentID, SUCCESS_COLOR);
                JOptionPane.showMessageDialog(this,
                    "Equipment added to inventory!\n" +
                    "Equipment ID: " + newEquipmentID + "\n" +
                    "Name: " + fullName + "\n" +
                    "Status: Available" +
                    (selectedOrder != null && !selectedOrder.startsWith("-- None") ? "\n\nOrder fulfilled and requester notified!" : ""),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                clearAddForm();
                // Reload orders in case we fulfilled one
                orderCombo.removeAllItems();
                orderCombo.addItem("-- None / Not linked to order --");
                loadPendingOrders();
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            updateStatus("Error adding equipment: " + e.getMessage(), DANGER_COLOR);
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateOrderAndNotify(int orderID, int equipmentID, String equipmentName) {
        try (Connection conn = DBConnect.getConnection()) {
            // Update order
            String updateQuery = "UPDATE Orders SET status = 'Fulfilled', equipmentID = ? WHERE orderID = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                pstmt.setInt(1, equipmentID);
                pstmt.setInt(2, orderID);
                pstmt.executeUpdate();
            }
            
            // Get requester and warehouse to notify
            String getRequesterQuery = "SELECT requestedBy, warehouse FROM Orders WHERE orderID = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(getRequesterQuery)) {
                pstmt.setInt(1, orderID);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    String requester = rs.getString("requestedBy");
                    
                    // Only notify if requester is NOT warehouse staff
                    // Warehouse staff don't need notifications for orders they placed themselves
                    if (!requester.startsWith("Warehouse Staff")) {
                        NotificationService ns = new NotificationService();
                        
                        // Notify maintenance employee or other non-warehouse requester
                        // For now, send to maintenance employee if it matches that pattern
                        // You could enhance this to extract employee ID from requester string
                        ns.createNotification(
                            "MaintenanceEmployee",
                            "ALL",
                            "OrderFulfilled",
                            "Your Order is Ready!",
                            "Order #" + orderID + " for " + equipmentName + " has been fulfilled and is now available at the warehouse (Equipment ID: " + equipmentID + ").",
                            "High",
                            "Order",
                            orderID
                        );
                    }
                    // If warehouse staff ordered it, no notification needed - they're managing it
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void clearAddForm() {
        equipmentTypeCombo.setSelectedIndex(0);
        equipmentNameField.setText("");
        certificationCombo.setSelectedIndex(0);
        orderCombo.setSelectedIndex(0);
        notesArea.setText("");
        updateStatus("Form cleared", WARNING_COLOR);
    }
    
    private void updateStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.getParent().setBackground(color.darker());
    }
}
