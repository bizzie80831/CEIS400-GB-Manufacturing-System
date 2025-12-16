import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReportGenerationWindow extends JFrame {
    // Color scheme matching other screens
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(243, 156, 18);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    
    private JComboBox<String> reportTypeComboBox;
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JButton generateReportButton;
    private JButton exportButton;
    private JButton backButton;
    private JLabel statusLabel;
    private String warehouse;
    private String userRole;
    private String userName;

    public ReportGenerationWindow(String warehouse, String userRole, String userName) {
        this.warehouse = warehouse;
        this.userRole = userRole;
        this.userName = userName;
        setTitle("GB Manufacturing - Report Generation");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Main panel with background color
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Add components
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createControlPanel(), BorderLayout.WEST);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainPanel.add(createStatusPanel(), BorderLayout.SOUTH);
        
        add(mainPanel);
        setupActionListeners();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("📊 REPORT GENERATION");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel warehouseLabel = new JLabel("Warehouse: " + warehouse);
        warehouseLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        warehouseLabel.setForeground(Color.WHITE);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(warehouseLabel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBackground(CARD_COLOR);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        controlPanel.setPreferredSize(new Dimension(280, 0));
        
        // Title
        JLabel titleLabel = new JLabel("Report Options");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(titleLabel);
        controlPanel.add(Box.createVerticalStrut(20));
        
        // Report type selection
        JLabel reportTypeLabel = new JLabel("Select Report Type:");
        reportTypeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        reportTypeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(reportTypeLabel);
        controlPanel.add(Box.createVerticalStrut(10));
        
        String[] reportTypes = {
            "Currently Checked Out",
            "Equipment Usage History",
            "Overdue Equipment",
            "Damaged Equipment Report",
            "Employee Equipment Report",
            "Equipment by Location",
            "Equipment Status Summary",
            "Checkout Duration Analysis",
            "Transfer Activity Report",
            "Termination Report"
        };
        
        reportTypeComboBox = new JComboBox<>(reportTypes);
        reportTypeComboBox.setFont(new Font("Arial", Font.PLAIN, 13));
        reportTypeComboBox.setMaximumSize(new Dimension(240, 35));
        reportTypeComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(reportTypeComboBox);
        controlPanel.add(Box.createVerticalStrut(30));
        
        // Buttons
        generateReportButton = createStyledButton("📊 Generate Report", PRIMARY_COLOR);
        generateReportButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(generateReportButton);
        controlPanel.add(Box.createVerticalStrut(10));
        
        exportButton = createStyledButton("💾 Export to CSV", SUCCESS_COLOR);
        exportButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        exportButton.setEnabled(false);
        controlPanel.add(exportButton);
        controlPanel.add(Box.createVerticalStrut(10));
        
        backButton = createStyledButton("← Back to Main", new Color(52, 73, 94));
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(backButton);
        
        controlPanel.add(Box.createVerticalGlue());
        
        return controlPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(BACKGROUND_COLOR);
        
        // Card panel for table
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(CARD_COLOR);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // Title
        JLabel tableTitle = new JLabel("Report Data");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 16));
        tableTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        cardPanel.add(tableTitle, BorderLayout.NORTH);
        
        // Table
        String[] initialColumns = {"Select a report type to view data"};
        tableModel = new DefaultTableModel(initialColumns, 0);
        reportTable = new JTable(tableModel);
        reportTable.setFont(new Font("Arial", Font.PLAIN, 13));
        reportTable.setRowHeight(28);
        reportTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        reportTable.getTableHeader().setBackground(PRIMARY_COLOR);
        reportTable.getTableHeader().setForeground(Color.WHITE);
        reportTable.setSelectionBackground(new Color(52, 152, 219));
        reportTable.setSelectionForeground(Color.WHITE);
        
        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < reportTable.getColumnCount(); i++) {
            reportTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
        
        cardPanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.add(cardPanel, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(44, 62, 80));
        statusPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        statusLabel = new JLabel("Select a report type and click Generate Report");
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
        button.setMaximumSize(new Dimension(240, 40));
        button.setPreferredSize(new Dimension(240, 40));
        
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
        generateReportButton.addActionListener(e -> generateReport());
        exportButton.addActionListener(e -> exportToCSV());
        backButton.addActionListener(e -> {
            new GBMainWindow(warehouse, userRole, userName).setVisible(true);
            dispose();
        });
    }

    private void generateReport() {
        String reportType = (String) reportTypeComboBox.getSelectedItem();
        updateStatus("Generating " + reportType + "...", WARNING_COLOR);
        
        ReportService reportService = new ReportService();
        List<String[]> reportData = reportService.generateReport(reportType);

        // Define columns based on report type
        String[] columnNames = getColumnNames(reportType);

        // Update table
        tableModel.setColumnCount(0);
        for (String column : columnNames) {
            tableModel.addColumn(column);
        }
        
        tableModel.setRowCount(0);
        // Skip first row if it contains column headers (most reports include headers as first row)
        int startIndex = (reportData.size() > 0 && reportData.get(0)[0].equals("Equipment ID") || 
                         reportData.size() > 0 && reportData.get(0)[0].equals("Order ID") ||
                         reportData.size() > 0 && reportData.get(0)[0].equals("Employee ID") ||
                         reportData.size() > 0 && reportData.get(0)[0].equals("Status") ||
                         reportData.size() > 0 && reportData.get(0)[0].equals("Location/Warehouse")) ? 1 : 0;
        for (int i = startIndex; i < reportData.size(); i++) {
            tableModel.addRow(reportData.get(i));
        }
        
        // Center align all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < reportTable.getColumnCount(); i++) {
            reportTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        exportButton.setEnabled(reportData.size() > 0);
        updateStatus("✓ Generated " + reportData.size() + " records for " + reportType, SUCCESS_COLOR);
    }
    
    private String[] getColumnNames(String reportType) {
        switch (reportType) {
            case "Currently Checked Out":
                return new String[]{"Equipment ID", "Name", "Location", "Check Out Date"};
            case "Equipment Usage History":
                return new String[]{"Equipment ID", "Name", "Total Checkouts", "Total Days Used"};
            case "Overdue Equipment":
                return new String[]{"Equipment ID", "Name", "Location", "Check Out Date", "Days Overdue"};
            case "Employee Equipment Report":
                return new String[]{"Employee ID", "Employee Name", "Equipment Count", "Equipment IDs"};
            case "Equipment by Location":
                return new String[]{"Location", "Equipment ID", "Name", "Status"};
            case "Equipment Status Summary":
                return new String[]{"Status", "Count", "Percentage"};
            case "Checkout Duration Analysis":
                return new String[]{"Equipment ID", "Name", "Avg Duration (days)", "Max Duration (days)"};
            case "Transfer Activity Report":
                return new String[]{"Order ID", "Equipment", "From Location", "To Location", "Requested By", "Request Date", "Fulfilled Date", "Days to Fulfill"};
            case "Damaged Equipment Report":
                return new String[]{"Equipment ID", "Equipment Name", "Location", "Damage Details", "Last Used By", "Reported By", "Date"};
            case "Termination Report":
                return new String[]{"Employee ID", "Employee Name", "Equipment ID", "Equipment Name", "Status"};
            default:
                return new String[]{"Equipment ID", "Name", "Location"};
        }
    }
    
    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Report to CSV");
        fileChooser.setSelectedFile(new java.io.File("report_" + System.currentTimeMillis() + ".csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            try (java.io.PrintWriter writer = new java.io.PrintWriter(fileToSave)) {
                // Write headers
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    writer.print(tableModel.getColumnName(i));
                    if (i < tableModel.getColumnCount() - 1) writer.print(",");
                }
                writer.println();
                
                // Write data
                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    for (int col = 0; col < tableModel.getColumnCount(); col++) {
                        Object value = tableModel.getValueAt(row, col);
                        writer.print(value != null ? value.toString() : "");
                        if (col < tableModel.getColumnCount() - 1) writer.print(",");
                    }
                    writer.println();
                }
                
                updateStatus("✓ Report exported successfully to " + fileToSave.getName(), SUCCESS_COLOR);
            } catch (Exception ex) {
                updateStatus("✗ Error exporting report: " + ex.getMessage(), DANGER_COLOR);
            }
        }
    }
    
    private void updateStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.getParent().setBackground(color.darker());
    }
}
