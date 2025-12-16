public class MaintenanceEmployee {
    private int employeeID;
    private String name;
    private String email;
    private String credentials;

    public MaintenanceEmployee(int employeeID, String name, String email, String credentials) {
        this.employeeID = employeeID;
        this.name = name;
        this.email = email;
        this.credentials = credentials;
    }

    // Getters and setters
    public int getEmployeeID() {
        return employeeID;
    }

    public void setEmployeeID(int employeeID) {
        this.employeeID = employeeID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCredentials() {
        return credentials;
    }

    public void setCredentials(String credentials) {
        this.credentials = credentials;
    }
}
