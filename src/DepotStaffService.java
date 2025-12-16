import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepotStaffService {

    // Authenticate depot staff login
    public DepotStaff authenticate(String username, String password) {
        String query = "SELECT username, name, warehouse, role FROM DepotStaff WHERE username = ? AND password = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String user = rs.getString("username");
                String name = rs.getString("name");
                String warehouse = rs.getString("warehouse");
                String role = rs.getString("role");
                // Don't return password after authentication
                return new DepotStaff(0, user, name, warehouse, role);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Database error during authentication: " + e.getMessage());
        }
        return null;
    }

    // Get depot staff by username
    public DepotStaff getDepotStaffByUsername(String username) {
        String query = "SELECT username, name, warehouse, role FROM DepotStaff WHERE username = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new DepotStaff(
                    0,
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("warehouse"),
                    rs.getString("role")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get all depot staff
    public List<DepotStaff> getAllDepotStaff() {
        List<DepotStaff> staffList = new ArrayList<>();
        String query = "SELECT username, name, warehouse, role FROM DepotStaff";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                staffList.add(new DepotStaff(
                    0,
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("warehouse"),
                    rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return staffList;
    }

    // Get staff by warehouse
    public List<DepotStaff> getStaffByWarehouse(String warehouse) {
        List<DepotStaff> staffList = new ArrayList<>();
        String query = "SELECT username, name, warehouse, role FROM DepotStaff WHERE warehouse = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, warehouse);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                staffList.add(new DepotStaff(
                    0,
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("warehouse"),
                    rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return staffList;
    }

    // Add new depot staff
    public boolean addDepotStaff(DepotStaff staff) {
        String query = "INSERT INTO DepotStaff (staffID, username, password, name, warehouse) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, staff.getStaffID());
            stmt.setString(2, staff.getUsername());
            stmt.setString(3, staff.getPassword());
            stmt.setString(4, staff.getName());
            stmt.setString(5, staff.getWarehouse());
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update depot staff
    public boolean updateDepotStaff(DepotStaff staff) {
        String query = "UPDATE DepotStaff SET username = ?, name = ?, warehouse = ? WHERE staffID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, staff.getUsername());
            stmt.setString(2, staff.getName());
            stmt.setString(3, staff.getWarehouse());
            stmt.setInt(4, staff.getStaffID());
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update password
    public boolean updatePassword(int staffID, String newPassword) {
        String query = "UPDATE DepotStaff SET password = ? WHERE staffID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, newPassword);
            stmt.setInt(2, staffID);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete depot staff
    public boolean deleteDepotStaff(int staffID) {
        String query = "DELETE FROM DepotStaff WHERE staffID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, staffID);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check if username exists
    public boolean usernameExists(String username) {
        String query = "SELECT COUNT(*) FROM DepotStaff WHERE username = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
