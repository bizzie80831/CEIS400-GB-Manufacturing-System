import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderService Class
 * Business logic for equipment ordering (UC4: Order Equipment)
 */
public class OrderService {
    
    /**
     * Creates a new equipment order
     * @param order The order to create
     * @return Success/error message
     */
    public String createOrder(Order order) {
        String sql = "INSERT INTO Orders (equipmentID, equipmentName, quantity, requestedBy, " +
                    "warehouse, status, orderDate, expectedDeliveryDate, notes) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, order.getEquipmentID());
            pstmt.setString(2, order.getEquipmentName());
            pstmt.setInt(3, order.getQuantity());
            pstmt.setString(4, order.getRequestedBy());
            pstmt.setString(5, order.getWarehouse());
            pstmt.setString(6, order.getStatus());
            pstmt.setDate(7, order.getOrderDate());
            pstmt.setDate(8, order.getExpectedDeliveryDate());
            pstmt.setString(9, order.getNotes());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int orderID = rs.getInt(1);
                    order.setOrderID(orderID);
                    
                    // Create notification for upper management
                    NotificationService notifService = new NotificationService();
                    notifService.createOrderNotification(orderID, "New equipment order #" + orderID + 
                        " for " + order.getEquipmentName() + " (Qty: " + order.getQuantity() + ")");
                    
                    return "Order #" + orderID + " created successfully";
                }
            }
            
            return "Failed to create order";
        } catch (SQLException e) {
            return "Error creating order: " + e.getMessage();
        }
    }
    
    /**
     * Gets all orders for a specific warehouse
     * @param warehouse The warehouse location
     * @return List of orders
     */
    public List<Order> getOrdersByWarehouse(String warehouse) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM Orders WHERE warehouse = ? ORDER BY orderDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, warehouse);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                orders.add(createOrderFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting orders: " + e.getMessage());
        }
        
        return orders;
    }
    
    /**
     * Gets all pending orders
     * @return List of pending orders
     */
    public List<Order> getPendingOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM Orders WHERE status = 'Pending' ORDER BY orderDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                orders.add(createOrderFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting pending orders: " + e.getMessage());
        }
        
        return orders;
    }
    
    /**
     * Gets order by ID
     * @param orderID The order ID
     * @return Order object or null
     */
    public Order getOrderByID(int orderID) {
        String sql = "SELECT * FROM Orders WHERE orderID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, orderID);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return createOrderFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting order: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Approves an order
     * @param orderID The order ID
     * @param approvedBy The person approving
     * @return Success/error message
     */
    public String approveOrder(int orderID, String approvedBy) {
        String sql = "UPDATE Orders SET status = 'Approved', approvedBy = ?, approvalDate = ? " +
                    "WHERE orderID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, approvedBy);
            pstmt.setDate(2, new Date(System.currentTimeMillis()));
            pstmt.setInt(3, orderID);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get order details for notification
                Order order = getOrderByID(orderID);
                if (order != null) {
                    NotificationService notifService = new NotificationService();
                    notifService.createNotification(
                        "DepotStaff",
                        "ALL",
                        "OrderApproved",
                        "Order #" + orderID + " Approved",
                        "Equipment order for " + order.getEquipmentName() + " has been approved.",
                        "Medium",
                        "Order",
                        orderID
                    );
                }
                return "Order #" + orderID + " approved successfully";
            }
            
            return "Failed to approve order";
        } catch (SQLException e) {
            return "Error approving order: " + e.getMessage();
        }
    }
    
    /**
     * Rejects an order
     * @param orderID The order ID
     * @param rejectedBy The person rejecting
     * @return Success/error message
     */
    public String rejectOrder(int orderID, String rejectedBy) {
        String sql = "UPDATE Orders SET status = 'Rejected', approvedBy = ?, approvalDate = ? " +
                    "WHERE orderID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, rejectedBy);
            pstmt.setDate(2, new Date(System.currentTimeMillis()));
            pstmt.setInt(3, orderID);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                return "Order #" + orderID + " rejected";
            }
            
            return "Failed to reject order";
        } catch (SQLException e) {
            return "Error rejecting order: " + e.getMessage();
        }
    }
    
    /**
     * Marks an order as fulfilled
     * @param orderID The order ID
     * @return Success/error message
     */
    public String fulfillOrder(int orderID) {
        String sql = "UPDATE Orders SET status = 'Fulfilled' WHERE orderID = ?";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, orderID);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                return "Order #" + orderID + " marked as fulfilled";
            }
            
            return "Failed to fulfill order";
        } catch (SQLException e) {
            return "Error fulfilling order: " + e.getMessage();
        }
    }
    
    /**
     * Deletes an order (only if pending)
     * @param orderID The order ID
     * @return Success/error message
     */
    public String deleteOrder(int orderID) {
        // First check if order is pending
        Order order = getOrderByID(orderID);
        if (order != null && !order.isPending()) {
            return "Can only delete pending orders";
        }
        
        String sql = "DELETE FROM Orders WHERE orderID = ? AND status = 'Pending'";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, orderID);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                return "Order #" + orderID + " deleted successfully";
            }
            
            return "Failed to delete order";
        } catch (SQLException e) {
            return "Error deleting order: " + e.getMessage();
        }
    }
    
    /**
     * Gets all orders
     * @return List of all orders
     */
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM Orders ORDER BY orderDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                orders.add(createOrderFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all orders: " + e.getMessage());
        }
        
        return orders;
    }
    
    /**
     * Helper method to create Order object from ResultSet
     */
    private Order createOrderFromResultSet(ResultSet rs) throws SQLException {
        return new Order(
            rs.getInt("orderID"),
            rs.getInt("equipmentID"),
            rs.getString("equipmentName"),
            rs.getInt("quantity"),
            rs.getString("requestedBy"),
            rs.getString("warehouse"),
            rs.getString("status"),
            rs.getDate("orderDate"),
            rs.getDate("expectedDeliveryDate"),
            rs.getString("notes"),
            rs.getString("approvedBy"),
            rs.getDate("approvalDate")
        );
    }
}
