import java.sql.*;

public class Database {
    private static final String URL = "jdbc:sqlite:merchant_system.db";
    private static Connection conn;

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            try {
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                System.err.println("SQLite JDBC driver not found: " + e.getMessage());
            }
            conn = DriverManager.getConnection(URL);
            initializeSchema(conn);
        }
        return conn;
    }

    private static void initializeSchema(Connection conn) {
    try (Statement stmt = conn.createStatement()) {
        String sql = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                role TEXT NOT NULL
            );
        """;
        stmt.execute(sql);
    } catch (SQLException e) {
        System.err.println("Error initializing schema: " + e.getMessage());
    }
}

    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e.getMessage());
        }
    }
}
