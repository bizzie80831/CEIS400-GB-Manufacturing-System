import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=GBManufacturingDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "user";
    private static final String PASSWORD = "1234";
    
    // Private constructor to prevent instantiation (utility class)
    private DBConnect() {
        throw new UnsupportedOperationException("Utility class");
    }

    // Method to establish the connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Method to close the connection (to avoid memory/resource leaks)
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Connection closed successfully");
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("Error closing the connection.");
            }
        }
    }

    // Method to test the connection
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("Connection established successfully");
                return true;
            } else {
                System.out.println("Failed to make connection");
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Could not connect to database.");
            return false;
        }
    }
}
