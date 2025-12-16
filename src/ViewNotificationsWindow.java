import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * ViewNotificationsWindow - Display notifications for maintenance employees
 */
public class ViewNotificationsWindow extends JFrame {
    
    private int employeeID;
    private String employeeName;
    private NotificationService notificationService;
    
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private final Color UNREAD_COLOR = new Color(230, 245, 255);
    private final Color READ_COLOR = new Color(250, 250, 250);
    
    public ViewNotificationsWindow(int employeeID, String employeeName) {
        this.employeeID = employeeID;
        this.employeeName = employeeName;
        this.notificationService = new NotificationService();
        
        setTitle("Notifications");
        setSize(420, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createNotificationsPanel(), BorderLayout.CENTER);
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
        JLabel titleLabel = new JLabel("🔔 Notifications");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        
        // Button panel for right side
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setOpaque(false);
        
        // Mark all as read button with gradient styling
        JButton markAllButton = new JButton("✓ Mark All Read");
        markAllButton.setFont(new Font("Arial", Font.BOLD, 12));
        markAllButton.setForeground(Color.WHITE);
        markAllButton.setBackground(new Color(39, 174, 96));
        markAllButton.setFocusPainted(false);
        markAllButton.setBorderPainted(false);
        markAllButton.setOpaque(true);
        markAllButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        markAllButton.setPreferredSize(new Dimension(130, 38));
        markAllButton.setToolTipText("Mark all as read");
        
        // Hover effect for mark all button
        markAllButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                markAllButton.setBackground(new Color(46, 204, 113));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                markAllButton.setBackground(new Color(39, 174, 96));
            }
        });
        
        markAllButton.addActionListener(e -> {
            notificationService.markAllAsRead("MaintenanceEmployee", String.valueOf(employeeID));
            JOptionPane.showMessageDialog(this, "All notifications marked as read!");
            dispose();
            new ViewNotificationsWindow(employeeID, employeeName);
        });
        
        // Clear all button with styling
        JButton clearAllButton = new JButton("🗑️ Delete All");
        clearAllButton.setFont(new Font("Arial", Font.BOLD, 12));
        clearAllButton.setForeground(Color.WHITE);
        clearAllButton.setBackground(new Color(231, 76, 60));
        clearAllButton.setFocusPainted(false);
        clearAllButton.setBorderPainted(false);
        clearAllButton.setOpaque(true);
        clearAllButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearAllButton.setPreferredSize(new Dimension(120, 38));
        clearAllButton.setToolTipText("Delete all notifications");
        
        // Hover effect for delete button
        clearAllButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                clearAllButton.setBackground(new Color(192, 57, 43));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                clearAllButton.setBackground(new Color(231, 76, 60));
            }
        });
        
        clearAllButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete all notifications? This cannot be undone.",
                "Clear All",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                deleteAllNotifications();
                JOptionPane.showMessageDialog(this, "All notifications deleted!");
                dispose();
                new ViewNotificationsWindow(employeeID, employeeName);
            }
        });
        
        buttonPanel.add(markAllButton);
        buttonPanel.add(clearAllButton);
        
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createNotificationsPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(BACKGROUND_COLOR);
        wrapperPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Get notifications
        List<Notification> notifications = notificationService.getNotificationsForRecipient(
            "MaintenanceEmployee",
            String.valueOf(employeeID)
        );
        
        if (notifications.isEmpty()) {
            JLabel emptyLabel = new JLabel("<html><div style='text-align: center;'>" +
                "📭<br><br>" +
                "No notifications yet<br>" +
                "<span style='font-size: 12px; color: gray;'>" +
                "You'll be notified when equipment becomes available" +
                "</span></div></html>");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyLabel.setForeground(new Color(127, 140, 141));
            emptyLabel.setHorizontalAlignment(JLabel.CENTER);
            wrapperPanel.add(emptyLabel, BorderLayout.CENTER);
        } else {
            JPanel notifListPanel = new JPanel();
            notifListPanel.setLayout(new BoxLayout(notifListPanel, BoxLayout.Y_AXIS));
            notifListPanel.setBackground(BACKGROUND_COLOR);
            
            for (Notification notif : notifications) {
                JPanel notifCard = createNotificationCard(notif);
                notifListPanel.add(notifCard);
                notifListPanel.add(Box.createRigidArea(new Dimension(0, 12)));
            }
            
            JScrollPane scrollPane = new JScrollPane(notifListPanel);
            scrollPane.setBorder(null);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setBackground(BACKGROUND_COLOR);
            wrapperPanel.add(scrollPane, BorderLayout.CENTER);
        }
        
        return wrapperPanel;
    }
    
    private JPanel createNotificationCard(Notification notif) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Shadow
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 15, 15);
                
                // Background (different color for unread)
                if (!notif.isRead()) {
                    g2d.setColor(UNREAD_COLOR);
                } else {
                    g2d.setColor(READ_COLOR);
                }
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 15, 15);
                
                g2d.dispose();
            }
        };
        
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(390, 150));
        card.setPreferredSize(new Dimension(390, 120));
        
        // Icon based on type
        String icon = getNotificationIcon(notif.getNotificationType());
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setVerticalAlignment(JLabel.TOP);
        
        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(notif.getTitle());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel messageLabel = new JLabel("<html>" + notif.getMessage() + "</html>");
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        messageLabel.setForeground(new Color(52, 73, 94));
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, hh:mm a");
        JLabel timeLabel = new JLabel(sdf.format(notif.getCreatedDate()));
        timeLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        timeLabel.setForeground(new Color(149, 165, 166));
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(messageLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        contentPanel.add(timeLabel);
        
        // Button panel for actions
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
        actionPanel.setOpaque(false);
        
        // Delete button (always shown)
        JButton deleteBtn = new JButton("🗑️");
        deleteBtn.setFont(new Font("Arial", Font.BOLD, 16));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(231, 76, 60));
        deleteBtn.setFocusPainted(false);
        deleteBtn.setBorderPainted(false);
        deleteBtn.setPreferredSize(new Dimension(40, 40));
        deleteBtn.setMaximumSize(new Dimension(40, 40));
        deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteBtn.setToolTipText("Delete notification");
        
        deleteBtn.addActionListener(e -> {
            notificationService.deleteNotification(notif.getNotificationID());
            dispose();
            new ViewNotificationsWindow(employeeID, employeeName);
        });
        
        actionPanel.add(deleteBtn);
        
        // Mark as read button (if unread)
        if (!notif.isRead()) {
            actionPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            
            JButton markReadBtn = new JButton("✓");
            markReadBtn.setFont(new Font("Arial", Font.BOLD, 16));
            markReadBtn.setForeground(Color.WHITE);
            markReadBtn.setBackground(new Color(39, 174, 96));
            markReadBtn.setFocusPainted(false);
            markReadBtn.setBorderPainted(false);
            markReadBtn.setPreferredSize(new Dimension(40, 40));
            markReadBtn.setMaximumSize(new Dimension(40, 40));
            markReadBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            markReadBtn.setToolTipText("Mark as read");
            
            markReadBtn.addActionListener(e -> {
                notificationService.markAsRead(notif.getNotificationID());
                dispose();
                new ViewNotificationsWindow(employeeID, employeeName);
            });
            
            actionPanel.add(markReadBtn);
        }
        
        card.add(iconLabel, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.EAST);
        
        return card;
    }
    
    private String getNotificationIcon(String type) {
        switch (type.toLowerCase()) {
            case "equipment_available":
                return "✅";
            case "order_approved":
                return "👍";
            case "order_rejected":
                return "❌";
            case "equipment_overdue":
                return "⚠️";
            default:
                return "📬";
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
    
    private void deleteAllNotifications() {
        String query = "DELETE FROM Notifications WHERE recipientType = 'MaintenanceEmployee' AND recipientID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, String.valueOf(employeeID));
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error deleting all notifications: " + e.getMessage());
        }
    }
}
