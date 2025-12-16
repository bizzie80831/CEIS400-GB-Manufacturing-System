import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MyEquipmentWindow - Display equipment currently checked out to maintenance employee
 */
public class MyEquipmentWindow extends JFrame {
    private int employeeID;
    private String employeeName;

    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color OVERDUE_COLOR = new Color(248, 215, 218);
    private final Color DUE_SOON_COLOR = new Color(255, 243, 205);

    public MyEquipmentWindow(int employeeID, String employeeName) {
        this.employeeID = employeeID;
        this.employeeName = employeeName;

        setTitle("My Equipment");
        setSize(420, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createContentPanel(), BorderLayout.CENTER);
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel titleLabel = new JLabel("🔧 My Equipment");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(JLabel.LEFT);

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

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(backButton, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        List<EquipmentData> equipmentList = getMyEquipment();
        if (equipmentList.isEmpty()) {
            JLabel emptyLabel = new JLabel("<html><div style='text-align: center;'>📭<br><br>No equipment checked out<br><span style='font-size: 12px; color: gray;'>Checked out equipment will appear here</span></div></html>");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyLabel.setForeground(new Color(127, 140, 141));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(emptyLabel);
        } else {
            for (EquipmentData eq : equipmentList) {
                JPanel card = createEquipmentCard(eq);
                contentPanel.add(card);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));
            }
        }
        return contentPanel;
    }

    private List<EquipmentData> getMyEquipment() {
        List<EquipmentData> list = new ArrayList<>();
        String query = "SELECT equipmentID, name, status, checkoutDate, location FROM Equipment WHERE lastEmployeeWithEquipment = ? AND status = 'Checked Out' ORDER BY checkoutDate DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, employeeID);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                EquipmentData eq = new EquipmentData();
                eq.equipmentID = rs.getInt("equipmentID");
                eq.name = rs.getString("name");
                eq.status = rs.getString("status");
                eq.checkoutDate = rs.getTimestamp("checkoutDate");
                eq.location = rs.getString("location");
                list.add(eq);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private JPanel createEquipmentCard(EquipmentData eq) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 15, 15);
                g2d.setColor(CARD_COLOR);
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 15, 15);
                g2d.dispose();
            }
        };
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(390, 120));
        card.setPreferredSize(new Dimension(390, 100));

        JLabel iconLabel = new JLabel("🔧");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setVerticalAlignment(JLabel.TOP);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(eq.name);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 15));
        nameLabel.setForeground(new Color(44, 62, 80));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detailsLabel = new JLabel("ID: " + eq.equipmentID + " | Location: " + eq.location);
        detailsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        detailsLabel.setForeground(new Color(52, 73, 94));
        detailsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel statusLabel = new JLabel("Status: " + eq.status);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 13));
        statusLabel.setForeground(new Color(39, 174, 96));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dateLabel = new JLabel("Checked out: " + (eq.checkoutDate != null ? eq.checkoutDate.toString() : "N/A"));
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

        card.add(iconLabel, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);
        return card;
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

    // Data class for equipment
    private static class EquipmentData {
        int equipmentID;
        String name;
        String status;
        java.sql.Timestamp checkoutDate;
        String location;
    }
}


