import java.sql.Timestamp;

/**
 * Notification Entity Class
 * Represents system notifications in the GB Manufacturing System
 * Used for UC6: Receive Notifications
 */
public class Notification {
    private int notificationID;
    private String recipientType; // "DepotStaff", "MaintenanceEmployee", "UpperManagement"
    private String recipientID; // Can be staffID, employeeID, or "ALL"
    private String notificationType; // "EquipmentAvailable", "OrderApproved", "EquipmentOverdue", "MaintenanceRequired"
    private String title;
    private String message;
    private Timestamp createdDate;
    private boolean isRead;
    private String priority; // "Low", "Medium", "High"
    private String relatedEntityType; // "Equipment", "Order", "Employee"
    private int relatedEntityID;

    // Constructor for new notifications
    public Notification(String recipientType, String recipientID, String notificationType,
                       String title, String message, String priority, 
                       String relatedEntityType, int relatedEntityID) {
        this.recipientType = recipientType;
        this.recipientID = recipientID;
        this.notificationType = notificationType;
        this.title = title;
        this.message = message;
        this.createdDate = new Timestamp(System.currentTimeMillis());
        this.isRead = false;
        this.priority = priority;
        this.relatedEntityType = relatedEntityType;
        this.relatedEntityID = relatedEntityID;
    }

    // Constructor for existing notifications (from database)
    public Notification(int notificationID, String recipientType, String recipientID,
                       String notificationType, String title, String message,
                       Timestamp createdDate, boolean isRead, String priority,
                       String relatedEntityType, int relatedEntityID) {
        this.notificationID = notificationID;
        this.recipientType = recipientType;
        this.recipientID = recipientID;
        this.notificationType = notificationType;
        this.title = title;
        this.message = message;
        this.createdDate = createdDate;
        this.isRead = isRead;
        this.priority = priority;
        this.relatedEntityType = relatedEntityType;
        this.relatedEntityID = relatedEntityID;
    }

    // Getters
    public int getNotificationID() {
        return notificationID;
    }

    public String getRecipientType() {
        return recipientType;
    }

    public String getRecipientID() {
        return recipientID;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public Timestamp getCreatedDate() {
        return createdDate;
    }

    public boolean isRead() {
        return isRead;
    }

    public String getPriority() {
        return priority;
    }

    public String getRelatedEntityType() {
        return relatedEntityType;
    }

    public int getRelatedEntityID() {
        return relatedEntityID;
    }

    // Setters
    public void setNotificationID(int notificationID) {
        this.notificationID = notificationID;
    }

    public void setRecipientType(String recipientType) {
        this.recipientType = recipientType;
    }

    public void setRecipientID(String recipientID) {
        this.recipientID = recipientID;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setCreatedDate(Timestamp createdDate) {
        this.createdDate = createdDate;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setRelatedEntityType(String relatedEntityType) {
        this.relatedEntityType = relatedEntityType;
    }

    public void setRelatedEntityID(int relatedEntityID) {
        this.relatedEntityID = relatedEntityID;
    }

    // Helper methods
    public void markAsRead() {
        this.isRead = true;
    }

    public boolean isHighPriority() {
        return "High".equals(priority);
    }

    public boolean isMediumPriority() {
        return "Medium".equals(priority);
    }

    public boolean isLowPriority() {
        return "Low".equals(priority);
    }

    public boolean isForAllRecipients() {
        return "ALL".equals(recipientID);
    }

    public String getFormattedDate() {
        if (createdDate == null) return "";
        return new java.text.SimpleDateFormat("MM/dd/yyyy HH:mm").format(createdDate);
    }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationID=" + notificationID +
                ", recipientType='" + recipientType + '\'' +
                ", title='" + title + '\'' +
                ", priority='" + priority + '\'' +
                ", isRead=" + isRead +
                ", createdDate=" + createdDate +
                '}';
    }
}
