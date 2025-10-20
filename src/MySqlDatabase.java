import java.sql.*;

public class MySqlDatabase {
    
    // 🚨 Configuration details for your MySQL Server 🚨
    private static final String URL = "jdbc:mysql://localhost:3306/merchant_system"; // Replace 'localhost' and 'merchant_system_mysql'
    private static final String USER = "root"; // e.g., "root"
    private static final String PASSWORD = ""; // e.g., "secret"
    
    private static Connection conn;

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            try {
                // Load the MySQL JDBC Driver
                Class.forName("com.mysql.cj.jdbc.Driver"); 
            } catch (ClassNotFoundException e) {
                // You must have the MySQL Connector/J JAR file in your classpath
                throw new SQLException("MySQL JDBC driver not found.", e);
            }
            // Establish the connection
            conn = DriverManager.getConnection(URL, USER, PASSWORD); 
            initializeSchema(conn);
        }
        return conn;
    }

    private static void initializeSchema(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // MySQL-specific table creation statement
            String sql = """
                CREATE TABLE IF NOT EXISTS users (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(255) UNIQUE NOT NULL,
                    password_hash VARCHAR(255) NOT NULL,
                    role VARCHAR(50) NOT NULL
                );
                """;
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error initializing MySQL schema: " + e.getMessage());
        }
    }

    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing MySQL database: " + e.getMessage());
        }
    }
}