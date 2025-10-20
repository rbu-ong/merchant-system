import java.sql.*;
import java.util.*;

public class ItemDAO {

    // ✅ Get all ACTIVE items
    public static List<Item> getAllMysql() {
        List<Item> list = new ArrayList<>();
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id,name,description,price,stock FROM items WHERE status='active'"
             );
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Item(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("price"),
                    rs.getDouble("stock")
                ));
            }
        } catch (Exception ex) {
            System.err.println("ItemDAO.getAllMysql: " + ex.getMessage());
        }
        return list;
    }

    // ✅ Save or update an item
    public static void saveMysql(Item it) {
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "REPLACE INTO items(id,name,description,price,stock,status) VALUES(?,?,?,?,?,'active')"
             )) {
            ps.setString(1, it.getItemID());
            ps.setString(2, it.getName());
            ps.setString(3, it.getDescription());
            ps.setInt(4, it.getPrice());
            ps.setDouble(5, it.getStock());
            ps.executeUpdate();
            System.out.println("✅ Item saved successfully (status=active).");
        } catch (Exception ex) {
            System.err.println("❌ ItemDAO.saveMysql: " + ex.getMessage());
        }
    }

    // ✅ Archive an item (mark as archived)
    public static void archiveItem(String itemId) {
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE items SET status='archived' WHERE id=?"
             )) {
            ps.setString(1, itemId);
            ps.executeUpdate();
            System.out.println("📦 Item archived (status=archived).");
        } catch (Exception ex) {
            System.err.println("❌ ItemDAO.archiveItem: " + ex.getMessage());
        }
    }

    // ✅ Get all archived items
    public static List<Item> getArchivedMysql() {
        List<Item> list = new ArrayList<>();
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id,name,description,price,stock FROM items WHERE status='archived'"
             );
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Item(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("price"),
                    rs.getDouble("stock")
                ));
            }
        } catch (Exception ex) {
            System.err.println("ItemDAO.getArchivedMysql: " + ex.getMessage());
        }
        return list;
    }

    // ✅ Restore an archived item (mark as active)
    public static void restoreItem(String itemId) {
        try (Connection c = MySqlDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE items SET status='active' WHERE id=?"
             )) {
            ps.setString(1, itemId);
            ps.executeUpdate();
            System.out.println("♻️ Item restored (status=active).");
        } catch (Exception ex) {
            System.err.println("❌ ItemDAO.restoreItem: " + ex.getMessage());
        }
    }
}
