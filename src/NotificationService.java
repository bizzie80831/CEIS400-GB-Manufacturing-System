import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * NotificationService Class
 * Business logic for system notifications (UC6: Receive Notifications)
 */
public class NotificationService {
    
    /**
     * Creates a new notification
     * @param recipientType The type of recipient
     * @param recipientID The recipient ID
     * @param notificationType The notification type
     * @param title The notification title
     * @param message The notification message
     * @param priority The priority level
     * @param relatedEntityType The related entity type
     * @param relatedEntityID The related entity ID
     * @return Success/error message
     */
    public String createNotification(String recipientType, String recipientID, String notificationType,
                                    String title, String message, String priority,
                                    String relatedEntityType, int relatedEntityID) {
        String sql = "INSERT INTO Notifications (recipientType, recipientID, notificationType, " +
                    "title, message, createdDate, isRead, priority, relatedEntityType, relatedEntityID) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, recipientType);
            pstmt.setString(2, recipientID);
            pstmt.setString(3, notificationType);
            pstmt.setString(4, title);
            pstmt.setString(5, message);
            pstmt.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
            pstmt.setBoolean(7, false);
            pstmt.setString(8, priority);
            pstmt.setString(9, relatedEntityType);
            pstmt.setInt(10, relatedEntityID);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                return "Notification created successfully";
            }
            
            return "Failed to create notification";
        } catch (SQLException e) {
            return "Error creating notification: " + e.getMessage();
        }
    }
    
    /**
     * Creates a simple notification with default values
     * @param recipientType The type of recipient
     * @param recipientID The recipient ID
     * @param message The notification message
     * @param title The notification title
     * @return Success/error message
     */
    public String createNotification(String recipientType, String recipientID, String message, String title) {
        return createNotification(recipientType, recipientID, "General", title, message, "Medium", null, 0);
    }
    
    /**
     * Gets all notifications for a specific recipient
     * @param recipientType The recipient type
     * @param recipientID The recipient ID
     * @return List of notifications
     */
    public List<Notification> getNotificationsForRecipient(String recipientType, String recipientID) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM Notifications " +
                    "WHERE (recipientType = ? AND (recipientID = ? OR recipientID = 'ALL')) " +
                    "ORDER BY createdDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, recipientType);
            pstmt.setString(2, recipientID);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                notifications.add(createNotificationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting notifications: " + e.getMessage());
        }
        
        return notifications;
    }
    
    /**
     * Gets unread notifications for a specific recipient
     * @param recipientType The recipient type
     * @param recipientID The recipient ID
     * @return List of unread notifications
     */
    public List<Notification> getUnreadNotifications(String recipientType, String recipientID) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM Notifications " +
                    "WHERE (recipientType = ? AND (recipientID = ? OR recipientID = 'ALL')) " +
                    "AND isRead = 0 " +
                    "ORDER BY createdDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, recipientType);
            pstmt.setString(2, recipientID);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                notifications.add(createNotificationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting unread notifications: " + e.getMessage());
        }
        
        return notifications;
    }
    
    /**
     * Gets count of unread notifications
     * @param recipientType The recipient type
     * @param recipientID The recipient ID
     * @return Count of unread notifications
     */
    public int getUnreadCount(String recipientType, String recipientID) {
        String sql = "SELECT COUNT(*) FROM Notifications " +
                    "WHERE (recipientType = ? AND (recipientID = ? OR recipientID = 'ALL')) " +
                    "AND isRead = 0";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, recipientType);
            pstmt.setString(2, recipientID);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting unread count: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Marks a notification as read
     * @param notificationID The notification ID
     * @return Success/error message
     */
    public String markAsRead(int notificationID) {
        String sql = "UPDATE Notifications SET isRead = 1 WHERE notificationID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, notificationID);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                return "Notification marked as read";
            }
            
            return "Failed to mark notification as read";
        } catch (SQLException e) {
            return "Error marking notification as read: " + e.getMessage();
        }
    }
    
    /**
     * Marks all notifications as read for a recipient
     * @param recipientType The recipient type
     * @param recipientID The recipient ID
     * @return Success/error message
     */
    public String markAllAsRead(String recipientType, String recipientID) {
        String sql = "UPDATE Notifications SET isRead = 1 " +
                    "WHERE recipientType = ? AND (recipientID = ? OR recipientID = 'ALL')";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, recipientType);
            pstmt.setString(2, recipientID);
            int rowsAffected = pstmt.executeUpdate();
            
            return rowsAffected + " notifications marked as read";
        } catch (SQLException e) {
            return "Error marking notifications as read: " + e.getMessage();
        }
    }
    
    /**
     * Deletes a notification
     * @param notificationID The notification ID
     * @return Success/error message
     */
    public String deleteNotification(int notificationID) {
        String sql = "DELETE FROM Notifications WHERE notificationID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, notificationID);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                return "Notification deleted successfully";
            }
            
            return "Failed to delete notification";
        } catch (SQLException e) {
            return "Error deleting notification: " + e.getMessage();
        }
    }
    
    /**
     * Creates notification when equipment becomes available from another warehouse
     * @param equipmentID The equipment ID
     * @param equipmentName The equipment name
     * @param warehouse The warehouse location
     */
    public void createEquipmentAvailableNotification(int equipmentID, String equipmentName, String warehouse) {
        createNotification(
            "DepotStaff",
            "ALL",
            "EquipmentAvailable",
            "Equipment Available: " + equipmentName,
            "Equipment " + equipmentName + " is now available at " + warehouse + " warehouse.",
            "Low",
            "Equipment",
            equipmentID
        );
    }
    
    /**
     * Creates notification when equipment is overdue
     * @param equipmentID The equipment ID
     * @param equipmentName The equipment name
     * @param daysOverdue Days overdue
     */
    public void createOverdueNotification(int equipmentID, String equipmentName, int daysOverdue) {
        createNotification(
            "DepotStaff",
            "ALL",
            "EquipmentOverdue",
            "Overdue Equipment: " + equipmentName,
            "Equipment " + equipmentName + " is " + daysOverdue + " days overdue for return.",
            "High",
            "Equipment",
            equipmentID
        );
    }
    
    /**
     * Creates notification for new order
     * @param orderID The order ID
     * @param orderDetails The order details
     */
    public void createOrderNotification(int orderID, String orderDetails) {
        createNotification(
            "UpperManagement",
            "ALL",
            "OrderPending",
            "New Order Requires Approval",
            orderDetails + " - Approval required.",
            "High",
            "Order",
            orderID
        );
    }
    
    /**
     * Creates notification when equipment needs maintenance
     * @param equipmentID The equipment ID
     * @param equipmentName The equipment name
     * @param reason The maintenance reason
     */
    public void createMaintenanceNotification(int equipmentID, String equipmentName, String reason) {
        createNotification(
            "DepotStaff",
            "ALL",
            "MaintenanceRequired",
            "Maintenance Required: " + equipmentName,
            "Equipment " + equipmentName + " requires maintenance. Reason: " + reason,
            "High",
            "Equipment",
            equipmentID
        );
    }
    
    /**
     * Helper method to create Notification object from ResultSet
     */
    private Notification createNotificationFromResultSet(ResultSet rs) throws SQLException {
        return new Notification(
            rs.getInt("notificationID"),
            rs.getString("recipientType"),
            rs.getString("recipientID"),
            rs.getString("notificationType"),
            rs.getString("title"),
            rs.getString("message"),
            rs.getTimestamp("createdDate"),
            rs.getBoolean("isRead"),
            rs.getString("priority"),
            rs.getString("relatedEntityType"),
            rs.getInt("relatedEntityID")
        );
    }
}
