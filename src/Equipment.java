import java.sql.Date;

public class Equipment {
    private int equipmentID;
    private String name;
    private String status;
    private String location;
    private String requiresCertificationNames; // Changed from boolean to String to store certification names
    private Date checkOutDate;
    private Date returnDate;

    // Full Constructor
    public Equipment(int equipmentID, String name, String status, String location, 
                     String requiresCertificationNames, Date checkOutDate, Date returnDate) {
        this.equipmentID = equipmentID;
        this.name = name;
        this.status = status;
        this.location = location;
        this.requiresCertificationNames = requiresCertificationNames;
        this.checkOutDate = checkOutDate;
        this.returnDate = returnDate;
    }
    
    // Constructor without dates (for new equipment)
    public Equipment(int equipmentID, String name, String status, String location, 
                     String requiresCertificationNames) {
        this(equipmentID, name, status, location, requiresCertificationNames, null, null);
    }

    // Getters and setters
    public int getEquipmentID() {
        return equipmentID;
    }

    public void setEquipmentID(int equipmentID) {
        this.equipmentID = equipmentID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getRequiresCertificationNames() {
        return requiresCertificationNames;
    }

    public void setRequiresCertificationNames(String requiresCertificationNames) {
        this.requiresCertificationNames = requiresCertificationNames;
    }

    public Date getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(Date checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }
    
    // Helper method to check if equipment requires certification
    public boolean requiresCertification() {
        return requiresCertificationNames != null && !requiresCertificationNames.trim().isEmpty();
    }
    
    // Helper method to check if equipment is checked out
    public boolean isCheckedOut() {
        return "Checked Out".equalsIgnoreCase(status);
    }
    
    // Helper method to check if equipment is available
    public boolean isAvailable() {
        return "Available".equalsIgnoreCase(status);
    }
}
