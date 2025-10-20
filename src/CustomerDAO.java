import java.sql.*;
import java.util.*;

public class CustomerDAO {
    // --- CustomerDAO.java ---

    // New MySQL Get All method
    public static List<Customer> getAllMysql(){
        List<Customer> list = new ArrayList<>();
        try (Connection c = MySqlDatabase.getConnection(); // 🚨 CHANGE
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id,first_name,last_name,email,contact_number,status FROM customers")){ // SELECT is compatible
            while (rs.next()) 
                list.add(new Customer(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6)));
        } catch(Exception ex){ 
            System.err.println("CustomerDAO.getAllMysql: "+ex.getMessage()); 
        }
        return list;
    }

    // New MySQL Save method
    public static void saveMysql(Customer cust){
        try (Connection c = MySqlDatabase.getConnection(); // 🚨 CHANGE
             // 🚨 CHANGE: Use REPLACE INTO for MySQL
            PreparedStatement ps = c.prepareStatement("REPLACE INTO customers(id,first_name,last_name,email,contact_number,status) VALUES(?,?,?,?,?,?)")){ 
            ps.setInt(1, cust.getId()); 
            ps.setString(2, cust.getFirstName()); 
            ps.setString(3, cust.getLastName()); 
            ps.setString(4, cust.getAddress()); 
            ps.setString(5, cust.getContact()); 
            ps.setString(6, cust.getStatus());
            ps.executeUpdate();
            System.out.println("✅ Customer saved successfully to MySQL.");
        } catch(Exception ex){ 
            System.err.println("❌ CustomerDAO.saveMysql: "+ex.getMessage()); 
        }
    }
    
    public static void save (Customer cust){
        saveMysql(cust);
    }
}
