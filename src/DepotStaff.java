public class DepotStaff {
    private int staffID;
    private String username;
    private String password;
    private String name;
    private String warehouse;
    private String role;

    // Full constructor
    public DepotStaff(int staffID, String username, String password, String name, String warehouse, String role) {
        this.staffID = staffID;
        this.username = username;
        this.password = password;
        this.name = name;
        this.warehouse = warehouse;
        this.role = role;
    }

    // Constructor without password (for display purposes after authentication)
    public DepotStaff(int staffID, String username, String name, String warehouse, String role) {
        this.staffID = staffID;
        this.username = username;
        this.password = null;
        this.name = name;
        this.warehouse = warehouse;
        this.role = role;
    }

    // Getters
    public int getStaffID() {
        return staffID;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public String getRole() {
        return role;
    }
    
    public boolean isUpperManagement() {
        return "UPPER_MANAGEMENT".equals(role);
    }
    
    public boolean isWarehouseStaff() {
        return "WAREHOUSE_STAFF".equals(role);
    }

    // Setters
    public void setStaffID(int staffID) {
        this.staffID = staffID;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setWarehouse(String warehouse) {
        this.warehouse = warehouse;
    }
    
    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "DepotStaff{" +
                "staffID=" + staffID +
                ", username='" + username + '\'' +
                ", name='" + name + '\'' +
                ", warehouse='" + warehouse + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
