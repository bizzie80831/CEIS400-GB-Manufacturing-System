import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CheckOutService {
    private MaintenanceEmployeeDAO maintenanceEmployeeDAO = new MaintenanceEmployeeDAO();

    public String processCheckOut(int employeeID, int equipmentID) {
        MaintenanceEmployee maintenanceEmployee = maintenanceEmployeeDAO.getMaintenanceEmployee(employeeID);
        if (maintenanceEmployee == null) {
            return "Employee not found.";
        }
        if (!isEquipmentAvailable(equipmentID)) {
            return "Equipment is not available for check-out.";
        }
        
        // UC1 requirement: "If the employee is not credentialed, system denies checkout and notifies employee"
        if (!hasRequiredCredentials(maintenanceEmployee.getCredentials(), equipmentID)) {
            return "Employee does not have the required credentials for this equipment.";
        }
        
        LocalDate checkOutDate = LocalDate.now();
        LocalDate returnDate = checkOutDate.plus(2, ChronoUnit.WEEKS);
        updateEquipmentStatus(equipmentID, "Checked Out", checkOutDate, returnDate, employeeID);
        return "Equipment checked out successfully.";
    }
    
    // Process multiple equipment checkout (shopping cart)
    public List<String> processMultipleCheckOut(int employeeID, List<Integer> equipmentIDs) {
        List<String> results = new ArrayList<>();
        MaintenanceEmployee maintenanceEmployee = maintenanceEmployeeDAO.getMaintenanceEmployee(employeeID);
        
        if (maintenanceEmployee == null) {
            results.add("ERROR: Employee not found.");
            return results;
        }
        
        for (int equipmentID : equipmentIDs) {
            String result = processCheckOut(employeeID, equipmentID);
            results.add("Equipment ID " + equipmentID + ": " + result);
        }
        
        return results;
    }

    public MaintenanceEmployee getMaintenanceEmployee(int employeeID) {
        return maintenanceEmployeeDAO.getMaintenanceEmployee(employeeID);
    }

    public boolean checkEmployeeCredentials(int employeeID, int equipmentID) {
        MaintenanceEmployee maintenanceEmployee = getMaintenanceEmployee(employeeID);
        if (maintenanceEmployee == null) {
            return false; // Employee not found
        }
        return hasRequiredCredentials(maintenanceEmployee.getCredentials(), equipmentID);
    }

    private boolean isEquipmentAvailable(int equipmentID) {
        String query = "SELECT status FROM Equipment WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, equipmentID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return "Available".equals(rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean hasRequiredCredentials(String employeeCredentials, int equipmentID) {
        String query = "SELECT requiresCertificationNames FROM Equipment WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, equipmentID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String requiredCredentials = rs.getString("requiresCertificationNames");
                if (requiredCredentials == null || requiredCredentials.isEmpty()) {
                    return true; // No specific credentials required
                }
                // Check if the employee's credentials include the required credentials
                for (String requiredCredential : requiredCredentials.split(",")) {
                    if (!employeeCredentials.contains(requiredCredential.trim())) {
                        return false; // Missing required credential
                    }
                }
                return true; // All required credentials are met
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false; // Unable to verify credentials
    }

    private void updateEquipmentStatus(int equipmentID, String status, LocalDate checkOutDate, LocalDate returnDate, int employeeID) {
        String query = "UPDATE Equipment SET status = ?, checkOutDate = ?, returnDate = ?, location = ? WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, status);
            stmt.setDate(2, java.sql.Date.valueOf(checkOutDate));
            stmt.setDate(3, java.sql.Date.valueOf(returnDate));
            stmt.setString(4, String.valueOf(employeeID)); // Store employee ID in location
            stmt.setInt(5, equipmentID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String[] getEquipmentDetails(int equipmentID) {
        String query = "SELECT name, requiresCertificationNames, location FROM Equipment WHERE equipmentID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, equipmentID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String description = rs.getString("name");
                String requiredCredentials = rs.getString("requiresCertificationNames");
                String location = rs.getString("location");
                return new String[]{description, requiredCredentials, location};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String[]{"N/A", "N/A", "N/A"};
    }
    
    // UC1 Alternate Flow: Check if equipment is available at other warehouses
    public List<String[]> checkOtherWarehouses(int equipmentID) {
        List<String[]> availableLocations = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.status, e.location " +
                       "FROM Equipment e WHERE e.name = (SELECT name FROM Equipment WHERE equipmentID = ?) " +
                       "AND e.status = 'Available' AND e.equipmentID != ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, equipmentID);
            stmt.setInt(2, equipmentID);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String[] location = {
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getString("status"),
                    rs.getString("location")
                };
                availableLocations.add(location);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return availableLocations;
    }
    
    // Get all available equipment
    public List<String[]> getAvailableEquipment() {
        List<String[]> equipmentList = new ArrayList<>();
        String query = "SELECT equipmentID, name, location, requiresCertificationNames FROM Equipment WHERE status = 'Available'";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String[] equipment = {
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getString("location") != null ? rs.getString("location") : "Warehouse",
                    rs.getString("requiresCertificationNames") != null ? rs.getString("requiresCertificationNames") : "None"
                };
                equipmentList.add(equipment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return equipmentList;
    }
}
