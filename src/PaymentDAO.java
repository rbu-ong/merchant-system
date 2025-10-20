import java.sql.*;
import java.util.*;

public class PaymentDAO {

    // Get all payments
    public static List<Payment> getAll() {
        List<Payment> list = new ArrayList<>();
        String query = "SELECT id, installment_id, customer_id, amount, payment_date FROM payments";

        try (Connection c = MySqlDatabase.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                Payment p = new Payment(
                    rs.getInt("id"),
                    rs.getInt("installment_id"),
                    rs.getInt("customer_id"),
                    rs.getTimestamp("payment_date").toString(),
                    rs.getDouble("amount")
                );
                list.add(p);
            }

        } catch (SQLException ex) {
            System.err.println("❌ PaymentDAO.getAll: " + ex.getMessage());
        }

        return list;
    }

    // Save new payment (id is auto-increment)
    public static boolean save(Payment p) {
        String query = "INSERT INTO payments (installment_id, customer_id, amount, payment_date) VALUES (?, ?, ?, ?)";

        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getInstallmentID());
            ps.setInt(2, p.getCustomerID());
            ps.setDouble(3, p.getAmountPaid());

            // Prefer using Timestamp instead of String for date storage
            ps.setTimestamp(4, Timestamp.valueOf(p.getDate())); // assumes p.getDate() is a valid "yyyy-MM-dd HH:mm:ss" string

            int affected = ps.executeUpdate();

            if (affected == 0) {
                System.err.println("❌ No rows inserted into payments.");
                return false;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    System.out.println("✅ Payment saved with ID: " + generatedId);
                }
            }

            return true;

        } catch (SQLException ex) {
            System.err.println("❌ PaymentDAO.save: " + ex.getMessage());
            return false;
        }
    }
}
