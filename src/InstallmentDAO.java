import java.sql.*;
import java.util.*;

public class InstallmentDAO {

    // ✅ Get all active installments
    public static List<Installment> getAllMysql() {
        List<Installment> list = new ArrayList<>();
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM installments WHERE status='active'");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Integer> itemsMap = parseItems(rs.getString("items"));
                Installment inst = new Installment(
                    rs.getInt("installmentID"),
                    rs.getInt("customerID"),
                    itemsMap,
                    rs.getDouble("totalPrice"),
                    rs.getDouble("paidAmount"),
                    rs.getDouble("balance"),
                    rs.getString("dueDate"),
                    rs.getString("status")
                );
                list.add(inst);
            }

        } catch (Exception ex) {
            System.err.println("❌ InstallmentDAO.getAllMysql: " + ex.getMessage());
        }
        return list;
    }

    // ✅ Get all archived installments
    public static List<Installment> getArchivedMysql() {
        List<Installment> list = new ArrayList<>();
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM installments WHERE status='archived'");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Integer> itemsMap = parseItems(rs.getString("items"));
                Installment inst = new Installment(
                    rs.getInt("installmentID"),
                    rs.getInt("customerID"),
                    itemsMap,
                    rs.getDouble("totalPrice"),
                    rs.getDouble("paidAmount"),
                    rs.getDouble("balance"),
                    rs.getString("dueDate"),
                    rs.getString("status")
                );
                list.add(inst);
            }

        } catch (Exception ex) {
            System.err.println("❌ InstallmentDAO.getArchivedMysql: " + ex.getMessage());
        }
        return list;
    }

    // ✅ Save (Insert or Update)
    public static void saveMysql(Installment inst) {
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "REPLACE INTO installments(installmentID, customerID, items, totalPrice, paidAmount, balance, dueDate, status) VALUES(?,?,?,?,?,?,?,?)"
             )) {
            ps.setInt(1, inst.getInstallmentID());
            ps.setInt(2, inst.getCustomerID());
            ps.setString(3, stringifyItems(inst.getItems()));
            ps.setDouble(4, inst.getTotalPrice());
            ps.setDouble(5, inst.getPaidAmount());
            ps.setDouble(6, inst.getBalance());
            ps.setString(7, inst.getDueDate());
            ps.setString(8, inst.getStatus());
            ps.executeUpdate();
            System.out.println("💾 Installment saved successfully (ID: " + inst.getInstallmentID() + ")");
        } catch (Exception ex) {
            System.err.println("❌ InstallmentDAO.saveMysql: " + ex.getMessage());
        }
    }

    // ✅ Archive installment
    public static void archiveInstallment(int installmentId) {
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE installments SET status='archived' WHERE installmentID=?")) {
            ps.setInt(1, installmentId);
            ps.executeUpdate();
            System.out.println("📦 Installment archived (ID: " + installmentId + ")");
        } catch (Exception ex) {
            System.err.println("❌ InstallmentDAO.archiveInstallment: " + ex.getMessage());
        }
    }

    // ✅ Restore installment
    public static void restoreInstallment(int installmentId) {
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE installments SET status='active' WHERE installmentID=?")) {
            ps.setInt(1, installmentId);
            ps.executeUpdate();
            System.out.println("♻️ Installment restored (ID: " + installmentId + ")");
        } catch (Exception ex) {
            System.err.println("❌ InstallmentDAO.restoreInstallment: " + ex.getMessage());
        }
    }

    // ✅ Convert "item1:2,item2:3" → Map<String,Integer>
    private static Map<String, Integer> parseItems(String itemsString) {
        Map<String, Integer> map = new HashMap<>();
        if (itemsString == null || itemsString.trim().isEmpty()) return map;
        String[] pairs = itemsString.split(",");
        for (String p : pairs) {
            String[] kv = p.split(":");
            if (kv.length == 2) {
                try {
                    map.put(kv[0].trim(), Integer.parseInt(kv[1].trim()));
                } catch (NumberFormatException ignored) {}
            }
        }
        return map;
    }

    // ✅ Convert Map<String,Integer> → "item1:2,item2:3"
    private static String stringifyItems(Map<String, Integer> items) {
        if (items == null || items.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : items.entrySet()) {
            if (sb.length() > 0) sb.append(",");
            sb.append(e.getKey()).append(":").append(e.getValue());
        }
        return sb.toString();
    }
}
