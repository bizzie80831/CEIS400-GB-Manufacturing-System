import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {
    // Check-Out Method
    public void checkOutEquipment(int equipmentID, int employeeID, Date checkOutDate) throws SQLException {
        // Calculate return date (2 weeks after check-out date)
        LocalDate returnLocalDate = checkOutDate.toLocalDate().plusWeeks(2);
        Date returnDate = Date.valueOf(returnLocalDate);
        
        String sql = "UPDATE Equipment SET status = 'Checked Out', location = ?, checkOutDate = ?, returnDate = ? WHERE equipmentID = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, employeeID);
            stmt.setDate(2, checkOutDate);
            stmt.setDate(3, returnDate);
            stmt.setInt(4, equipmentID);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Equipment checked out successfully.");
            } else {
                System.out.println("Equipment not found or already checked out.");
            }
        }
    }

    // Check-In Method
    public void checkInEquipment(int equipmentID, int employeeID) throws SQLException {
        String sql = "UPDATE Equipment SET status = 'Available', location = NULL, checkOutDate = NULL, returnDate = NULL WHERE equipmentID = ? AND location = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, equipmentID);
            stmt.setInt(2, employeeID);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Equipment checked in successfully.");
            } else {
                System.out.println("No matching equipment found for check-in.");
            }
        }
    }

    // Search Inventory (UC3 requirement) - Search across all warehouses
    public List<Equipment> searchInventory(String query) throws SQLException {
        List<Equipment> results = new ArrayList<>();
        String sql = "SELECT equipmentID, name, status, location, requiresCertificationNames, checkOutDate, returnDate " +
                     "FROM Equipment WHERE name LIKE ? OR CAST(equipmentID AS VARCHAR) LIKE ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + query + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Equipment equipment = new Equipment(
                    rs.getInt("equipmentID"),
                    rs.getString("name"),
                    rs.getString("status"),
                    rs.getString("location"),
                    rs.getString("requiresCertificationNames"),
                    rs.getDate("checkOutDate"),
                    rs.getDate("returnDate")
                );
                results.add(equipment);
            }
        }
        return results;
    }

    // Get Equipment by ID
    public Equipment getEquipmentById(int equipmentID) throws SQLException {
        String sql = "SELECT equipmentID, name, status, location, requiresCertificationNames, checkOutDate, returnDate " +
                     "FROM Equipment WHERE equipmentID = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, equipmentID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Equipment(
                    rs.getInt("equipmentID"),
                    rs.getString("name"),
                    rs.getString("status"),
                    rs.getString("location"),
                    rs.getString("requiresCertificationNames"),
                    rs.getDate("checkOutDate"),
                    rs.getDate("returnDate")
                );
            }
        }
        return null;
    }

    // Get all equipment (for inventory display)
    public List<Equipment> getAllEquipment() throws SQLException {
        List<Equipment> equipmentList = new ArrayList<>();
        String sql = "SELECT equipmentID, name, status, location, requiresCertificationNames, checkOutDate, returnDate " +
                     "FROM Equipment";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Equipment equipment = new Equipment(
                    rs.getInt("equipmentID"),
                    rs.getString("name"),
                    rs.getString("status"),
                    rs.getString("location"),
                    rs.getString("requiresCertificationNames"),
                    rs.getDate("checkOutDate"),
                    rs.getDate("returnDate")
                );
                equipmentList.add(equipment);
            }
        }
        return equipmentList;
    }

    // Update Equipment Status (UC7 requirement)
    public void updateEquipmentStatus(int equipmentID, String newStatus) throws SQLException {
        String sql = "UPDATE Equipment SET status = ? WHERE equipmentID = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, equipmentID);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Equipment status updated successfully.");
            } else {
                System.out.println("Equipment not found.");
            }
        }
    }
    
    // Update Equipment Status with Location (overloaded for UC7)
    public String updateEquipmentStatus(int equipmentID, String newStatus, String newLocation) throws SQLException {
        String sql = "UPDATE Equipment SET status = ?, location = ? WHERE equipmentID = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setString(2, newLocation);
            stmt.setInt(3, equipmentID);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                return "Equipment status updated successfully";
            } else {
                return "Equipment not found";
            }
        }
    }
    
    // Advanced Search Inventory with multiple filters (for UC3)
    public List<Equipment> searchInventory(String searchText, String searchType, String statusFilter, String warehouseFilter) throws SQLException {
        List<Equipment> results = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT equipmentID, name, status, location, requiresCertificationNames, checkOutDate, returnDate " +
            "FROM Equipment WHERE 1=1"
        );
        
        // Build dynamic query based on filters
        if (searchText != null && !searchText.trim().isEmpty()) {
            switch (searchType) {
                case "Equipment Name":
                    sql.append(" AND name LIKE ?");
                    break;
                case "Equipment ID":
                    sql.append(" AND CAST(equipmentID AS VARCHAR) LIKE ?");
                    break;
                case "Location":
                    sql.append(" AND location LIKE ?");
                    break;
                case "Certification Required":
                    sql.append(" AND requiresCertificationNames LIKE ?");
                    break;
            }
        }
        
        if (!"All".equals(statusFilter)) {
            sql.append(" AND status = ?");
        }
        
        if (!"All".equals(warehouseFilter)) {
            sql.append(" AND location = ?");
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            
            // Set search text parameter
            if (searchText != null && !searchText.trim().isEmpty()) {
                stmt.setString(paramIndex++, "%" + searchText + "%");
            }
            
            // Set status filter
            if (!"All".equals(statusFilter)) {
                stmt.setString(paramIndex++, statusFilter);
            }
            
            // Set warehouse filter
            if (!"All".equals(warehouseFilter)) {
                stmt.setString(paramIndex++, warehouseFilter);
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Equipment equipment = new Equipment(
                    rs.getInt("equipmentID"),
                    rs.getString("name"),
                    rs.getString("status"),
                    rs.getString("location"),
                    rs.getString("requiresCertificationNames"),
                    rs.getDate("checkOutDate"),
                    rs.getDate("returnDate")
                );
                results.add(equipment);
            }
        }
        return results;
    }

    // Add new equipment to inventory
    public void addEquipment(Equipment equipment) throws SQLException {
        String sql = "INSERT INTO Equipment (equipmentID, name, status, location, requiresCertificationNames) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, equipment.getEquipmentID());
            stmt.setString(2, equipment.getName());
            stmt.setString(3, equipment.getStatus());
            stmt.setString(4, equipment.getLocation());
            stmt.setString(5, equipment.getRequiresCertificationNames());
            
            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("Equipment added successfully.");
            }
        }
    }

    // Remove equipment from inventory
    public void removeEquipment(int equipmentID) throws SQLException {
        String sql = "DELETE FROM Equipment WHERE equipmentID = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, equipmentID);
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                System.out.println("Equipment removed successfully.");
            } else {
                System.out.println("Equipment not found.");
            }
        }
    }

    // Get available equipment by location (warehouse)
    public List<Equipment> getEquipmentByLocation(String location) throws SQLException {
        List<Equipment> equipmentList = new ArrayList<>();
        String sql = "SELECT equipmentID, name, status, location, requiresCertificationNames, checkOutDate, returnDate " +
                     "FROM Equipment WHERE location = ? OR location IS NULL";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, location);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Equipment equipment = new Equipment(
                    rs.getInt("equipmentID"),
                    rs.getString("name"),
                    rs.getString("status"),
                    rs.getString("location"),
                    rs.getString("requiresCertificationNames"),
                    rs.getDate("checkOutDate"),
                    rs.getDate("returnDate")
                );
                equipmentList.add(equipment);
            }
        }
        return equipmentList;
    }
}
