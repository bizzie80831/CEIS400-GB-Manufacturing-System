import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    // UC5 - Generate various reports based on report type
    public List<String[]> generateReport(String reportType) {
        List<String[]> reportData = new ArrayList<>();

        switch (reportType) {
            case "Currently Checked Out":
                reportData = generateCurrentlyCheckedOutReport();
                break;
            case "Equipment Usage":
                reportData = generateEquipmentUsageReport();
                break;
            case "Overdue Equipment":
                reportData = generateOverdueEquipmentReport();
                break;
            case "Damaged Equipment Report":
                reportData = generateDamagedEquipmentReport();
                break;
            case "Employee Equipment":
                reportData = generateEmployeeEquipmentReport();
                break;
            case "Equipment by Location":
                reportData = generateEquipmentByLocationReport();
                break;
            case "Equipment Status Summary":
                reportData = generateEquipmentStatusSummary();
                break;
            case "Checkout Duration":
                reportData = generateCheckoutDurationReport();
                break;
            case "Transfer Activity Report":
                reportData = generateTransferActivityReport();
                break;
            default:
                reportData.add(new String[]{"Invalid report type selected."});
        }

        return reportData;
    }

    // Report 1: Currently Checked Out Equipment
    private List<String[]> generateCurrentlyCheckedOutReport() {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.location, e.checkOutDate, e.returnDate, m.name as employeeName " +
                       "FROM Equipment e LEFT JOIN MaintenanceEmployee m ON e.location = CAST(m.employeeID AS VARCHAR) " +
                       "WHERE e.status = 'Checked Out' ORDER BY e.checkOutDate DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            reportData.add(new String[]{"Equipment ID", "Equipment Name", "Employee ID", "Employee Name", "Check-Out Date", "Return Date"});

            while (rs.next()) {
                reportData.add(new String[]{
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getString("location") != null ? rs.getString("location") : "N/A",
                    rs.getString("employeeName") != null ? rs.getString("employeeName") : "Unknown",
                    rs.getDate("checkOutDate") != null ? rs.getDate("checkOutDate").toString() : "N/A",
                    rs.getDate("returnDate") != null ? rs.getDate("returnDate").toString() : "N/A"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating report."});
        }
        return reportData;
    }

    // Report 2: Equipment Usage Report (UC5 - monitor equipment usage)
    private List<String[]> generateEquipmentUsageReport() {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.status, " +
                       "CASE WHEN e.checkOutDate IS NOT NULL THEN DATEDIFF(day, e.checkOutDate, GETDATE()) ELSE 0 END as daysCheckedOut " +
                       "FROM Equipment e ORDER BY daysCheckedOut DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            reportData.add(new String[]{"Equipment ID", "Equipment Name", "Status", "Days Checked Out"});

            while (rs.next()) {
                reportData.add(new String[]{
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getString("status"),
                    String.valueOf(rs.getInt("daysCheckedOut"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating report."});
        }
        return reportData;
    }

    // Report 3: Overdue Equipment (UC5 - patterns of non-returned equipment)
    private List<String[]> generateOverdueEquipmentReport() {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.location, e.checkOutDate, e.returnDate, " +
                       "DATEDIFF(day, e.returnDate, GETDATE()) as daysOverdue, m.name as employeeName, m.email " +
                       "FROM Equipment e LEFT JOIN MaintenanceEmployee m ON e.location = CAST(m.employeeID AS VARCHAR) " +
                       "WHERE e.status = 'Checked Out' AND e.returnDate < GETDATE() ORDER BY daysOverdue DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            reportData.add(new String[]{"Equipment ID", "Equipment Name", "Employee", "Email", "Check-Out Date", "Expected Return", "Days Overdue"});

            while (rs.next()) {
                reportData.add(new String[]{
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getString("employeeName") != null ? rs.getString("employeeName") : "Unknown",
                    rs.getString("email") != null ? rs.getString("email") : "N/A",
                    rs.getDate("checkOutDate").toString(),
                    rs.getDate("returnDate").toString(),
                    String.valueOf(rs.getInt("daysOverdue"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating report."});
        }
        return reportData;
    }

    // Report 4: Equipment by Employee (UC5 - employee termination list)
    private List<String[]> generateEmployeeEquipmentReport() {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT m.employeeID, m.name, m.email, e.equipmentID, e.name as equipmentName, e.checkOutDate, e.returnDate " +
                       "FROM MaintenanceEmployee m LEFT JOIN Equipment e ON CAST(m.employeeID AS VARCHAR) = e.location " +
                       "WHERE e.status = 'Checked Out' ORDER BY m.name, e.checkOutDate";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            reportData.add(new String[]{"Employee ID", "Employee Name", "Email", "Equipment ID", "Equipment Name", "Check-Out Date", "Expected Return"});

            while (rs.next()) {
                reportData.add(new String[]{
                    String.valueOf(rs.getInt("employeeID")),
                    rs.getString("name"),
                    rs.getString("email"),
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("equipmentName"),
                    rs.getDate("checkOutDate") != null ? rs.getDate("checkOutDate").toString() : "N/A",
                    rs.getDate("returnDate") != null ? rs.getDate("returnDate").toString() : "N/A"
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating report."});
        }
        return reportData;
    }

    // Report 5: Equipment by Location/Warehouse
    private List<String[]> generateEquipmentByLocationReport() {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT e.location, COUNT(*) as totalEquipment, " +
                       "SUM(CASE WHEN e.status = 'Available' THEN 1 ELSE 0 END) as available, " +
                       "SUM(CASE WHEN e.status = 'Checked Out' THEN 1 ELSE 0 END) as checkedOut, " +
                       "SUM(CASE WHEN e.status = 'Under Maintenance' THEN 1 ELSE 0 END) as maintenance " +
                       "FROM Equipment e GROUP BY e.location";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            reportData.add(new String[]{"Location/Warehouse", "Total Equipment", "Available", "Checked Out", "Under Maintenance"});

            while (rs.next()) {
                reportData.add(new String[]{
                    rs.getString("location") != null ? rs.getString("location") : "Unassigned",
                    String.valueOf(rs.getInt("totalEquipment")),
                    String.valueOf(rs.getInt("available")),
                    String.valueOf(rs.getInt("checkedOut")),
                    String.valueOf(rs.getInt("maintenance"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating report."});
        }
        return reportData;
    }

    // Report 6: Equipment Status Summary
    private List<String[]> generateEquipmentStatusSummary() {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT status, COUNT(*) as count FROM Equipment GROUP BY status";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            reportData.add(new String[]{"Status", "Count"});

            while (rs.next()) {
                reportData.add(new String[]{
                    rs.getString("status"),
                    String.valueOf(rs.getInt("count"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating report."});
        }
        return reportData;
    }

    // Report 7: Checkout Duration Report (UC5 - monitor check-out durations)
    private List<String[]> generateCheckoutDurationReport() {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.checkOutDate, e.returnDate, " +
                       "DATEDIFF(day, e.checkOutDate, COALESCE(e.returnDate, GETDATE())) as duration, " +
                       "m.name as employeeName " +
                       "FROM Equipment e LEFT JOIN MaintenanceEmployee m ON e.location = CAST(m.employeeID AS VARCHAR) " +
                       "WHERE e.checkOutDate IS NOT NULL ORDER BY duration DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            reportData.add(new String[]{"Equipment ID", "Equipment Name", "Employee", "Check-Out Date", "Return Date", "Duration (Days)"});

            while (rs.next()) {
                reportData.add(new String[]{
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getString("employeeName") != null ? rs.getString("employeeName") : "Unknown",
                    rs.getDate("checkOutDate").toString(),
                    rs.getDate("returnDate") != null ? rs.getDate("returnDate").toString() : "Still Out",
                    String.valueOf(rs.getInt("duration"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating report."});
        }
        return reportData;
    }

    // Transfer Activity Report - Shows completed equipment transfers between locations
    private List<String[]> generateTransferActivityReport() {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT o.orderID, o.equipmentName, o.availableLocation as fromLocation, " +
                       "o.warehouse as toLocation, o.requestedBy, o.orderDate as requestDate, " +
                       "o.expectedDeliveryDate as fulfilledDate, " +
                       "CASE WHEN o.expectedDeliveryDate IS NOT NULL AND o.orderDate IS NOT NULL " +
                       "THEN DATEDIFF(day, o.orderDate, o.expectedDeliveryDate) ELSE 0 END as daysToFulfill " +
                       "FROM Orders o " +
                       "WHERE o.availableLocation IS NOT NULL AND o.availableLocation != o.warehouse " +
                       "AND o.isTransferRequested = 0 " +
                       "ORDER BY o.expectedDeliveryDate DESC";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                reportData.add(new String[]{
                    String.valueOf(rs.getInt("orderID")),
                    rs.getString("equipmentName"),
                    rs.getString("fromLocation") != null ? rs.getString("fromLocation") : "N/A",
                    rs.getString("toLocation"),
                    rs.getString("requestedBy"),
                    rs.getDate("requestDate") != null ? rs.getDate("requestDate").toString() : "N/A",
                    rs.getDate("fulfilledDate") != null ? rs.getDate("fulfilledDate").toString() : "Pending",
                    String.valueOf(rs.getInt("daysToFulfill"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error", "generating", "transfer", "activity", "report", "", "", ""});
        }
        return reportData;
    }

    // Report: Damaged Equipment
    private List<String[]> generateDamagedEquipmentReport() {
        List<String[]> reportData = new ArrayList<>();
        // Look for equipment in Maintenance status with damage notes (indicates damage reported)
        String query = "SELECT e.equipmentID, e.name, e.location, e.damageNotes, e.damagedBy, e.lastEmployeeWithEquipment, " +
                       "CONVERT(VARCHAR, e.damageDate, 107) as damageDate " +
                       "FROM Equipment e WHERE e.status = 'Maintenance' AND e.damageNotes IS NOT NULL ORDER BY e.damageDate DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            reportData.add(new String[]{"Equipment ID", "Equipment Name", "Location", "Damage Details", "Last Used By", "Reported By", "Date"});

            while (rs.next()) {
                String damageNotes = rs.getString("damageNotes");
                if (damageNotes == null || damageNotes.isEmpty()) {
                    damageNotes = "No details provided";
                }
                
                String lastEmployee = rs.getString("lastEmployeeWithEquipment");
                if (lastEmployee == null || lastEmployee.isEmpty()) {
                    lastEmployee = "Unknown";
                }
                
                String damagedBy = rs.getString("damagedBy");
                if (damagedBy == null || damagedBy.isEmpty()) {
                    damagedBy = "Unknown";
                }
                
                String damageDate = rs.getString("damageDate");
                if (damageDate == null) {
                    damageDate = "Unknown";
                }
                
                reportData.add(new String[]{
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getString("location"),
                    damageNotes,
                    lastEmployee,
                    damagedBy,
                    damageDate
                });
            }
            
            if (reportData.size() == 1) {
                reportData.add(new String[]{"No damaged equipment found", "", "", "", "", "", ""});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating damaged equipment report: " + e.getMessage(), "", "", "", "", "", ""});
        }
        return reportData;
    }

    // Get equipment checked out by specific employee (for termination - UC5)
    public List<String[]> generateTerminationReport(int employeeID) {
        List<String[]> reportData = new ArrayList<>();
        String query = "SELECT e.equipmentID, e.name, e.checkOutDate, e.returnDate " +
                       "FROM Equipment e WHERE e.location = ? AND e.status = 'Checked Out'";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, String.valueOf(employeeID));
            ResultSet rs = stmt.executeQuery();

            reportData.add(new String[]{"Equipment ID", "Equipment Name", "Check-Out Date", "Expected Return"});

            while (rs.next()) {
                reportData.add(new String[]{
                    String.valueOf(rs.getInt("equipmentID")),
                    rs.getString("name"),
                    rs.getDate("checkOutDate").toString(),
                    rs.getDate("returnDate").toString()
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            reportData.add(new String[]{"Error generating report."});
        }
        return reportData;
    }
}
