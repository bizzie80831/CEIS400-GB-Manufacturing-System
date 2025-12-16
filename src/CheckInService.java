import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CheckInService {

    // Process check-in and clear location (employeeID)
    public String processCheckIn(int equipmentID) {
        if (!isEquipmentCheckedOut(equipmentID)) {
            return "Equipment is not currently checked out.";
        }
        
        // Clear status, dates, and location (employee assignment)
        updateEquipmentStatus(equipmentID, "Available", null, null);
        clearEquipmentLocation(equipmentID);
        
        // TODO: UC6 - Trigger notification to waiting employees if any requested this equipment
        
        return "Equipment checked in successfully.";
    }
    
    // Check if equipment is damaged during check-in (UC2 requirement)
    public String processCheckInWithCondition(int equipmentID, boolean isDamaged) {
        if (!isEquipmentCheckedOut(equipmentID)) {
            return "Equipment is not currently checked out.";
        }
        
        if (isDamaged) {
            // UC2 Alternate Flow: "If the equipment is damaged, the system alerts and flags for maintenance"
            updateEquipmentStatus(equipmentID, "Under Maintenance", null, null);
            clearEquipmentLocation(equipmentID);
            return "Equipment flagged for maintenance due to damage.";
        } else {
            updateEquipmentStatus(equipmentID, "Available", null, null);
            clearEquipmentLocation(equipmentID);
            return "Equipment checked in successfully.";
        }
    }
    
    // Clear equipment location (unassign from employee)
    private void clearEquipmentLocation(int equipmentID) {
        String query = "UPDATE Equipment SET location = NULL WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, equipmentID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean isEquipmentCheckedOut(int equipmentID) {
        String query = "SELECT status FROM Equipment WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, equipmentID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return "Checked Out".equals(rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void updateEquipmentStatus(int equipmentID, String status, LocalDate checkOutDate, LocalDate returnDate) {
        String query = "UPDATE Equipment SET status = ?, checkOutDate = ?, returnDate = ? WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, status);
            stmt.setDate(2, checkOutDate != null ? java.sql.Date.valueOf(checkOutDate) : null);
            stmt.setDate(3, returnDate != null ? java.sql.Date.valueOf(returnDate) : null);
            stmt.setInt(4, equipmentID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public String[] getEquipmentDetails(int equipmentID) {
        String query = "SELECT name, status, location FROM Equipment WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, equipmentID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String name = rs.getString("name");
                String status = rs.getString("status");
                String location = rs.getString("location");
                return new String[]{name, status, location};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String[]{"N/A", "N/A", "N/A"};
    }
    
    public List<String[]> getCheckedOutEquipment(String warehouse) {
        List<String[]> checkedOutList = new ArrayList<>();
        // Show all checked out equipment - location now shows employee name
        String query = "SELECT e.equipmentID, e.name, COALESCE(m.name, e.location) as checkedOutTo, e.status, e.checkOutDate " +
                       "FROM Equipment e " +
                       "LEFT JOIN MaintenanceEmployee m ON TRY_CAST(e.location AS INT) = m.employeeID " +
                       "WHERE e.status = 'Checked Out'";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String[] equipment = new String[5];
                equipment[0] = String.valueOf(rs.getInt("equipmentID"));
                equipment[1] = rs.getString("name");
                equipment[2] = rs.getString("checkedOutTo"); // Employee name or location
                equipment[3] = rs.getString("status");
                equipment[4] = rs.getDate("checkOutDate") != null ? rs.getDate("checkOutDate").toString() : "N/A";
                checkedOutList.add(equipment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return checkedOutList;
    }
    
    // Get all checked out equipment (for reporting)
    public List<String[]> getAllCheckedOutEquipment() {
        List<String[]> checkedOutList = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.location, e.checkOutDate, e.returnDate, m.name as employeeName " +
                       "FROM Equipment e LEFT JOIN MaintenanceEmployee m ON e.location = CAST(m.employeeID AS VARCHAR) " +
                       "WHERE e.status = 'Checked Out'";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String[] equipment = new String[6];
                equipment[0] = String.valueOf(rs.getInt("equipmentID"));
                equipment[1] = rs.getString("name");
                equipment[2] = rs.getString("location");
                equipment[3] = rs.getDate("checkOutDate") != null ? rs.getDate("checkOutDate").toString() : "N/A";
                equipment[4] = rs.getDate("returnDate") != null ? rs.getDate("returnDate").toString() : "N/A";
                equipment[5] = rs.getString("employeeName") != null ? rs.getString("employeeName") : "Unknown";
                checkedOutList.add(equipment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return checkedOutList;
    }
    
    // Get overdue equipment (UC5 requirement - monitor check-out durations)
    public List<String[]> getOverdueEquipment() {
        List<String[]> overdueList = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.location, e.checkOutDate, e.returnDate, m.name as employeeName " +
                       "FROM Equipment e LEFT JOIN MaintenanceEmployee m ON e.location = CAST(m.employeeID AS VARCHAR) " +
                       "WHERE e.status = 'Checked Out' AND e.returnDate < GETDATE()";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String[] equipment = new String[6];
                equipment[0] = String.valueOf(rs.getInt("equipmentID"));
                equipment[1] = rs.getString("name");
                equipment[2] = rs.getString("location");
                equipment[3] = rs.getDate("checkOutDate") != null ? rs.getDate("checkOutDate").toString() : "N/A";
                equipment[4] = rs.getDate("returnDate") != null ? rs.getDate("returnDate").toString() : "N/A";
                equipment[5] = rs.getString("employeeName") != null ? rs.getString("employeeName") : "Unknown";
                overdueList.add(equipment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return overdueList;
    }
}
