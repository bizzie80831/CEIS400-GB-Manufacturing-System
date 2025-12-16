import java.sql.Date;

/**
 * Order Entity Class
 * Represents equipment orders in the GB Manufacturing System
 * Used for UC4: Order Equipment from Upper Management
 */
public class Order {
    private int orderID;
    private int equipmentID;
    private String equipmentName;
    private int quantity;
    private String requestedBy;
    private String warehouse;
    private String status; // "Pending", "Approved", "Rejected", "Fulfilled"
    private Date orderDate;
    private Date expectedDeliveryDate;
    private String notes;
    private String approvedBy;
    private Date approvalDate;

    // Constructor for new orders
    public Order(int equipmentID, String equipmentName, int quantity, String requestedBy, 
                 String warehouse, Date expectedDeliveryDate, String notes) {
        this.equipmentID = equipmentID;
        this.equipmentName = equipmentName;
        this.quantity = quantity;
        this.requestedBy = requestedBy;
        this.warehouse = warehouse;
        this.status = "Pending";
        this.orderDate = new Date(System.currentTimeMillis());
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.notes = notes;
    }

    // Constructor for existing orders (from database)
    public Order(int orderID, int equipmentID, String equipmentName, int quantity, String requestedBy,
                 String warehouse, String status, Date orderDate, Date expectedDeliveryDate, 
                 String notes, String approvedBy, Date approvalDate) {
        this.orderID = orderID;
        this.equipmentID = equipmentID;
        this.equipmentName = equipmentName;
        this.quantity = quantity;
        this.requestedBy = requestedBy;
        this.warehouse = warehouse;
        this.status = status;
        this.orderDate = orderDate;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.notes = notes;
        this.approvedBy = approvedBy;
        this.approvalDate = approvalDate;
    }

    // Getters
    public int getOrderID() {
        return orderID;
    }

    public int getEquipmentID() {
        return equipmentID;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public String getStatus() {
        return status;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public Date getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public String getNotes() {
        return notes;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public Date getApprovalDate() {
        return approvalDate;
    }

    // Setters
    public void setOrderID(int orderID) {
        this.orderID = orderID;
    }

    public void setEquipmentID(int equipmentID) {
        this.equipmentID = equipmentID;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public void setWarehouse(String warehouse) {
        this.warehouse = warehouse;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public void setExpectedDeliveryDate(Date expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public void setApprovalDate(Date approvalDate) {
        this.approvalDate = approvalDate;
    }

    // Helper methods
    public boolean isPending() {
        return "Pending".equals(status);
    }

    public boolean isApproved() {
        return "Approved".equals(status);
    }

    public boolean isRejected() {
        return "Rejected".equals(status);
    }

    public boolean isFulfilled() {
        return "Fulfilled".equals(status);
    }

    public void approve(String approvedBy) {
        this.status = "Approved";
        this.approvedBy = approvedBy;
        this.approvalDate = new Date(System.currentTimeMillis());
    }

    public void reject(String rejectedBy) {
        this.status = "Rejected";
        this.approvedBy = rejectedBy;
        this.approvalDate = new Date(System.currentTimeMillis());
    }

    public void fulfill() {
        this.status = "Fulfilled";
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderID=" + orderID +
                ", equipmentName='" + equipmentName + '\'' +
                ", quantity=" + quantity +
                ", requestedBy='" + requestedBy + '\'' +
                ", warehouse='" + warehouse + '\'' +
                ", status='" + status + '\'' +
                ", orderDate=" + orderDate +
                '}';
    }
}
