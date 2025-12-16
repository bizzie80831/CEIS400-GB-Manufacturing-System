import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * NotificationsWindow - Desktop notification center for Warehouse Staff and Upper Management
 */
public class NotificationsWindow extends JFrame {
    
    private String recipientType;  // "WarehouseStaff" or "UpperManagement"
    private String recipientID;    // warehouse location or "ALL"
    private String warehouse;
    private String userRole;
    private String userName;
    private NotificationService notificationService;
    
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private final Color UNREAD_COLOR = new Color(230, 245, 255);
    private final Color READ_COLOR = new Color(250, 250, 250);
    
    public NotificationsWindow(String warehouse, String userRole, String userName) {
        this.warehouse = warehouse;
        this.userRole = userRole;
        this.userName = userName;
        this.notificationService = new NotificationService();
        
        // Set recipient type and ID based on role
        if ("UPPER_MANAGEMENT".equals(userRole)) {
            this.recipientType = "UpperManagement";
            this.recipientID = "ALL";
        } else {
            this.recipientType = "WarehouseStaff";
            this.recipientID = warehouse;
        }
        
        setTitle("Notifications - GB Manufacturing");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createNotificationsPanel(), BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        // Back button
        JButton backButton = new JButton("← Back to Main");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(Color.WHITE);
        backButton.setBackground(new Color(52, 152, 219));
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setOpaque(true);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(140, 40));
        
        backButton.addActionListener(e -> {
            dispose();
            new GBMainWindow(warehouse, userRole, userName).setVisible(true);
        });
        
        // Title
        JLabel titleLabel = new JLabel("🔔 Notifications");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        
        // Button panel for action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        
        // Mark all as read button
        JButton markAllButton = new JButton("✓ Mark All Read");
        markAllButton.setFont(new Font("Arial", Font.BOLD, 13));
        markAllButton.setForeground(Color.WHITE);
        markAllButton.setBackground(new Color(39, 174, 96));
        markAllButton.setFocusPainted(false);
        markAllButton.setBorderPainted(false);
        markAllButton.setOpaque(true);
        markAllButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        markAllButton.setPreferredSize(new Dimension(150, 40));
        
        markAllButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                markAllButton.setBackground(new Color(46, 204, 113));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                markAllButton.setBackground(new Color(39, 174, 96));
            }
        });
        
        markAllButton.addActionListener(e -> {
            notificationService.markAllAsRead(recipientType, recipientID);
            JOptionPane.showMessageDialog(this, "All notifications marked as read!");
            refreshNotifications();
        });
        
        // Delete all button
        JButton deleteAllButton = new JButton("🗑️ Delete All");
        deleteAllButton.setFont(new Font("Arial", Font.BOLD, 13));
        deleteAllButton.setForeground(Color.WHITE);
        deleteAllButton.setBackground(new Color(231, 76, 60));
        deleteAllButton.setFocusPainted(false);
        deleteAllButton.setBorderPainted(false);
        deleteAllButton.setOpaque(true);
        deleteAllButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteAllButton.setPreferredSize(new Dimension(130, 40));
        
        deleteAllButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                deleteAllButton.setBackground(new Color(192, 57, 43));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                deleteAllButton.setBackground(new Color(231, 76, 60));
            }
        });
        
        deleteAllButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete all notifications? This cannot be undone.",
                "Delete All",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                deleteAllNotifications();
                JOptionPane.showMessageDialog(this, "All notifications deleted!");
                refreshNotifications();
            }
        });
        
        buttonPanel.add(markAllButton);
        buttonPanel.add(deleteAllButton);
        
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createNotificationsPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(BACKGROUND_COLOR);
        wrapperPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        List<Notification> notifications = notificationService.getNotificationsForRecipient(
            recipientType,
            recipientID
        );
        
        if (notifications.isEmpty()) {
            JLabel emptyLabel = new JLabel("<html><div style='text-align: center;'>" +
                "📭<br><br>" +
                "<span style='font-size: 20px;'>No notifications yet</span><br><br>" +
                "<span style='font-size: 14px; color: gray;'>" +
                "You'll be notified about orders, approvals, and equipment updates" +
                "</span></div></html>");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 18));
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
                notifListPanel.add(Box.createRigidArea(new Dimension(0, 15)));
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
                g2d.setColor(new Color(0, 0, 0, 20));
                g2d.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 12, 12);
                
                // Background (different color for unread)
                if (!notif.isRead()) {
                    g2d.setColor(UNREAD_COLOR);
                } else {
                    g2d.setColor(READ_COLOR);
                }
                g2d.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 12, 12);
                
                // Left border indicator for unread
                if (!notif.isRead()) {
                    g2d.setColor(PRIMARY_COLOR);
                    g2d.fillRoundRect(0, 0, 5, getHeight() - 3, 12, 12);
                }
                
                g2d.dispose();
            }
        };
        
        card.setLayout(new BorderLayout(15, 10));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(840, 140));
        card.setPreferredSize(new Dimension(840, 120));
        
        // Icon based on notification type
        String icon = getNotificationIcon(notif.getNotificationType());
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setVerticalAlignment(JLabel.TOP);
        
        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        // Title with priority badge
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(notif.getTitle());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(44, 62, 80));
        
        // Priority badge
        if ("High".equals(notif.getPriority())) {
            JLabel priorityLabel = new JLabel(" HIGH ");
            priorityLabel.setFont(new Font("Arial", Font.BOLD, 10));
            priorityLabel.setForeground(Color.WHITE);
            priorityLabel.setBackground(new Color(231, 76, 60));
            priorityLabel.setOpaque(true);
            titlePanel.add(priorityLabel);
        }
        
        titlePanel.add(titleLabel);
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel messageLabel = new JLabel("<html><div style='width: 600px;'>" + notif.getMessage() + "</div></html>");
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        messageLabel.setForeground(new Color(52, 73, 94));
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy  hh:mm a");
        JLabel timeLabel = new JLabel("📅 " + sdf.format(notif.getCreatedDate()));
        timeLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        timeLabel.setForeground(new Color(127, 140, 141));
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        contentPanel.add(titlePanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        contentPanel.add(messageLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        contentPanel.add(timeLabel);
        
        // Action buttons panel
        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setOpaque(false);
        
        if (!notif.isRead()) {
            JButton markReadButton = createActionButton("✓", new Color(39, 174, 96));
            markReadButton.setToolTipText("Mark as read");
            markReadButton.addActionListener(e -> {
                notificationService.markAsRead(notif.getNotificationID());
                refreshNotifications();
            });
            actionsPanel.add(markReadButton);
            actionsPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        }
        
        JButton deleteButton = createActionButton("🗑️", new Color(231, 76, 60));
        deleteButton.setToolTipText("Delete notification");
        deleteButton.addActionListener(e -> {
            deleteNotification(notif.getNotificationID());
            refreshNotifications();
        });
        actionsPanel.add(deleteButton);
        
        card.add(iconLabel, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);
        card.add(actionsPanel, BorderLayout.EAST);
        
        return card;
    }
    
    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(45, 45));
        button.setMaximumSize(new Dimension(45, 45));
        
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
    
    private String getNotificationIcon(String type) {
        switch (type) {
            case "OrderApproved":
            case "OrderFulfilled":
                return "✅";
            case "OrderRejected":
                return "❌";
            case "OrderPending":
                return "📦";
            case "EquipmentAvailable":
                return "🔧";
            case "TransferRequest":
            case "TransferApproved":
                return "🚚";
            case "EquipmentDamaged":
                return "⚠️";
            default:
                return "ℹ️";
        }
    }
    
    private void deleteNotification(int notificationID) {
        try (java.sql.Connection conn = DBConnect.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(
                 "DELETE FROM Notifications WHERE notificationID = ?")) {
            pstmt.setInt(1, notificationID);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting notification: " + e.getMessage());
        }
    }
    
    private void deleteAllNotifications() {
        try (java.sql.Connection conn = DBConnect.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(
                 "DELETE FROM Notifications WHERE recipientType = ? AND recipientID = ?")) {
            pstmt.setString(1, recipientType);
            pstmt.setString(2, recipientID);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting notifications: " + e.getMessage());
        }
    }
    
    private void refreshNotifications() {
        dispose();
        new NotificationsWindow(warehouse, userRole, userName).setVisible(true);
    }
}
