import java.sql.*;
import java.util.*;

public class UserDAO {
    public static List<User> getAll() {
    List<User> list = new ArrayList<>();
    try (Connection c = Database.getConnection();
         Statement st = c.createStatement();
         ResultSet rs = st.executeQuery("SELECT id, username, password, role FROM users")) {
        while (rs.next()) {
            list.add(new User(
                rs.getString("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role")
            ));
        }
    } catch (Exception ex) {
        System.err.println("UserDAO.getAll: " + ex.getMessage());
    }
    return list;
}
    
    public static List<User> getAllMysql() {
        List<User> list = new ArrayList<>();
        
        // 🚨 CHANGE: Use the MySQL connection class
        try (Connection c = MySqlDatabase.getConnection(); 
             Statement st = c.createStatement();
             
             // ✅ NO CHANGE NEEDED TO SQL: This SELECT statement is standard
             ResultSet rs = st.executeQuery("SELECT id, username, password_hash, role FROM users")) { 
            
            while (rs.next()) {
                list.add(new User(
                    rs.getString("id"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    rs.getString("role")
                ));
            }
        } catch (Exception ex) {
            System.err.println("UserDAO.getAllMysql: " + ex.getMessage());
        }
        return list;
    }
    
    // 1. Original SQLite Save (using the original Database.getConnection())
    public static void saveSqlite(User u){
        // Uses the SQLite-specific "INSERT OR REPLACE INTO"
        try (Connection c = Database.getConnection(); 
             PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO users(username,password,role) VALUES(?,?,?)")){
            ps.setString(1,u.getUsername()); 
            ps.setString(2,u.getPassword()); 
            ps.setString(3,u.getRole()); 
            ps.executeUpdate();
            System.out.println("✅ User saved successfully to SQLite.");
        } catch(Exception ex){ 
            System.err.println("❌ UserDAO.saveSqlite failed: " + ex.getMessage()); 
        }
    }

    // 2. NEW MySQL Save (using the MySqlDatabase.getConnection())
    public static void saveMysql(User u){
        // Uses the MySQL-specific "REPLACE INTO"
        try (Connection c = MySqlDatabase.getConnection(); 
             PreparedStatement ps = c.prepareStatement("REPLACE INTO users(username,password_hash,role) VALUES(?,?,?)")){
            ps.setString(1,u.getUsername()); 
            ps.setString(2,u.getPassword()); 
            ps.setString(3,u.getRole()); 
            ps.executeUpdate();
            System.out.println("✅ User saved successfully to MySQL.");
        } catch(Exception ex){ 
            System.err.println("❌ UserDAO.saveMysql failed: " + ex.getMessage()); 
        }
    }
    
    public static void deleteMysql(String id) {
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
            System.out.println("✅ User deleted successfully (ID: " + id + ")");
        } catch (Exception ex) {
            System.err.println("❌ UserDAO.deleteMysql failed: " + ex.getMessage());
        }
    }
    
    // 3. Wrapper function (optional, but convenient)
    public static void save(User u) {
        // Save to SQLite first
//        saveSqlite(u); 
        
        // Then attempt to save to MySQL
        saveMysql(u);
    }

//    public static void save(User u){
//        try (Connection c = Database.getConnection();
//             PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO users(username,password,role) VALUES(?,?,?)")){
//            ps.setString(1,u.getUsername()); ps.setString(2,u.getPassword()); ps.setString(3,u.getRole()); ps.executeUpdate();
//        } catch(Exception ex){ System.err.println("UserDAO.save: "+ex.getMessage()); }
//    }
}
