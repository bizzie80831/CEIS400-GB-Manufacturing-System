import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceEmployeeDAO {

    public MaintenanceEmployee getMaintenanceEmployee(int employeeID) {
        String query = "SELECT * FROM MaintenanceEmployee WHERE employeeID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new MaintenanceEmployee(
                    rs.getInt("employeeID"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("credentials")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean saveMaintenanceEmployee(MaintenanceEmployee maintenanceEmployee) {
        String query = "INSERT INTO MaintenanceEmployee (employeeID, name, email, credentials) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, maintenanceEmployee.getEmployeeID());
            stmt.setString(2, maintenanceEmployee.getName());
            stmt.setString(3, maintenanceEmployee.getEmail());
            stmt.setString(4, maintenanceEmployee.getCredentials());
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update existing employee
    public boolean updateMaintenanceEmployee(MaintenanceEmployee maintenanceEmployee) {
        String query = "UPDATE MaintenanceEmployee SET name = ?, email = ?, credentials = ? WHERE employeeID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, maintenanceEmployee.getName());
            stmt.setString(2, maintenanceEmployee.getEmail());
            stmt.setString(3, maintenanceEmployee.getCredentials());
            stmt.setInt(4, maintenanceEmployee.getEmployeeID());
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete employee
    public boolean deleteMaintenanceEmployee(int employeeID) {
        String query = "DELETE FROM MaintenanceEmployee WHERE employeeID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, employeeID);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all employees
    public List<MaintenanceEmployee> getAllEmployees() {
        List<MaintenanceEmployee> employees = new ArrayList<>();
        String query = "SELECT * FROM MaintenanceEmployee";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                employees.add(new MaintenanceEmployee(
                    rs.getInt("employeeID"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("credentials")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    // Get employees by name (search functionality)
    public List<MaintenanceEmployee> searchEmployeesByName(String name) {
        List<MaintenanceEmployee> employees = new ArrayList<>();
        String query = "SELECT * FROM MaintenanceEmployee WHERE name LIKE ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                employees.add(new MaintenanceEmployee(
                    rs.getInt("employeeID"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("credentials")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    // Check if employee exists
    public boolean employeeExists(int employeeID) {
        String query = "SELECT COUNT(*) FROM MaintenanceEmployee WHERE employeeID = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get equipment checked out by specific employee (for termination report - UC5 requirement)
    public List<String[]> getEquipmentCheckedOutByEmployee(int employeeID) {
        List<String[]> equipmentList = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.checkOutDate, e.returnDate " +
                       "FROM Equipment e WHERE e.location = ? AND e.status = 'Checked Out'";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String[] equipment = {
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getDate("checkOutDate").toString(),
                    rs.getDate("returnDate").toString()
                };
                equipmentList.add(equipment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return equipmentList;
    }
}
