
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.util.List;
import javax.management.relation.Role;

/**
 * Enhanced DashboardFrame - table-based UI with full dialogs, archive storage,
 * automatic customer archiving when installments are paid, styled tables,
 * and improved Add Installment flow (date picker + dropdowns).
 *
 * Note: this file assumes model classes exist: User, Customer, Item, Installment, Payment.
 */
public class DashboardFrame extends JFrame {
    private JPanel mainPanel;
    
    private DefaultTableModel customersTableModel;
    
    // data stores
    final ArrayList<User> users = new ArrayList<>();
    public final ArrayList<Customer> customers = new ArrayList<>();
    public final ArrayList<Customer> archivedCustomers = new ArrayList<>();
    public final ArrayList<Item> items = new ArrayList<>();
    public final ArrayList<Item> archivedItems = new ArrayList<>();
    public final ArrayList<Installment> installments = new ArrayList<>();
    public final ArrayList<Payment> payments = new ArrayList<>();

//    private User currentUser = new User("admin","admin","admin", ""); // default for demo

    public DashboardFrame(User currentUser) {
        setTitle("Merchant System - Dashboard");
        setSize(1100,760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initData();
        initUI(currentUser);
        setLocationRelativeTo(null);
    }

    private void initData(){
        // attempt to load data from SQLite DB; if unavailable, fall back to in-memory preload
        try {
//            List<User> dbUsers = UserDAO.getAll();
            List<User> dbUsers = UserDAO.getAllMysql();
            if (!dbUsers.isEmpty()){
                users.addAll(dbUsers);
            } else {
                users.add(new User("admin1","admin","admin", "admin"));
                users.add(new User("user1","user1","user","user"));
            }
//            List<Customer> dbCust = CustomerDAO.getAll();
            List<Customer> dbCust = CustomerDAO.getAllMysql();
            if (!dbCust.isEmpty()) {
                customers.clear();
                archivedCustomers.clear();
                for (Customer c : dbCust) {
                    if ("Active".equalsIgnoreCase(c.getStatus())) {
                        customers.add(c);
                    } else {
                        archivedCustomers.add(c);
                    }
                }
            }
//            List<Item> dbItems = ItemDAO.getAll();
            List<Item> dbItems = ItemDAO.getAllMysql();
            if (!dbItems.isEmpty()) items.addAll(dbItems);
            else {
                items.add(new Item("I001","Laptop","Dell Inspiron",35000, 1));
                items.add(new Item("I002","Phone","Samsung Galaxy",15000,1));
                items.add(new Item("I003","Headset","Wireless",2500,1));
            }
//            List<Installment> dbIns = InstallmentDAO.getAll();
            List<Installment> dbIns = InstallmentDAO.getAllMysql();
            if (!dbIns.isEmpty()) installments.addAll(dbIns);
            List<Payment> dbPays = PaymentDAO.getAll();
            if (!dbPays.isEmpty()) payments.addAll(dbPays);
        } catch(Exception ex){
            // fallback to in-memory if DB not accessible
//            users.add(new User("admin","admin","admin","admin"));
//            users.add(new User("user1","user1","user","user"));
////            customers.add(new Customer("C001","Alice","Smith","alice@example.com","09123456789","", "active"));
//            items.add(new Item("I001","Laptop","Dell Inspiron",5,35000));
//            items.add(new Item("I002","Phone","Samsung Galaxy",10,15000));
//            items.add(new Item("I003","Headset","Wireless",8,2500));
//            Map<String,Integer> map1 = new HashMap<String,Integer>();
//            map1.put("I001",1);
//            installments.add(new Installment("INST001","C001",map1,35000,10000,25000,"2025-12-01"));
//            Map<String,Integer> map2 = new HashMap<String,Integer>();
//            map2.put("I002",1);
//            installments.add(new Installment("INST002","C002",map2,15000,5000,10000,"2025-10-15"));
//            payments.add(new Payment("P001","INST001","2025-09-01",5000));
//            payments.add(new Payment("P002","INST002","2025-09-10",2000));
        }
    }

    private void initUI(User currentUser){
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(10,94,175)); // blue theme background
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Users", usersPanel(currentUser));
        tabs.addTab("Customers", customersPanel());
        tabs.addTab("Inventory", inventoryPanel());
        tabs.addTab("Installments", installmentsPanel());
        tabs.addTab("Payments", paymentsPanel());

        mainPanel.add(tabs, BorderLayout.CENTER);
        add(mainPanel);
    }

    // -------------------- USERS --------------------
    private JPanel usersPanel(User currentUser){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Color.WHITE);
        JButton addUserBtn = new JButton("➕ Add User (admin)");
        top.add(addUserBtn);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"UserID","UserName","Role","Update","Delete"};
        DefaultTableModel tm = new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){ return c>=3; }
        };
        JTable table = new JTable(tm);
        styleTable(table);
        table.setRowHeight(30);

        refreshUsersTable(tm);

        addButtonToTable(table, 3, "Update", (row)->{
            User u = users.get(row);
            UserDialog d = new UserDialog(this, u, false);
            d.setVisible(true);
            refreshUsersTable(tm);
        });
        addButtonToTable(table, 4, "Delete", (row) -> {
            if (!"admin".equalsIgnoreCase(currentUser.getRole())) {
                JOptionPane.showMessageDialog(this, "Only admin can delete users.");
                return;
            }
            int conf = JOptionPane.showConfirmDialog(this, "Delete user?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                User u = users.get(row); // ✅ get the selected user
                UserDAO.deleteMysql(u.getId()); // ✅ delete from MySQL
                users.remove(row); // ✅ remove from list (optional)
                refreshUsersTable(tm); // ✅ refresh display
            }
        });


        addUserBtn.addActionListener(e -> {
            if (!"admin".equals(currentUser.getRole())){
                JOptionPane.showMessageDialog(this, "Only admin can add users.");
                return;
            }
            UserDialog d = new UserDialog(this, null, true);
            d.setVisible(true);
            refreshUsersTable(tm);
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshUsersTable(DefaultTableModel tm){
        tm.setRowCount(0);
        int id = 1;
        for (User u: users){
            tm.addRow(new Object[]{ "U"+String.format("%03d",id++), u.getUsername(), u.getRole(), "Update", "Delete" });
        }
    }

    // -------------------- CUSTOMERS --------------------
    private JPanel customersPanel(){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // --- Top buttons ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Color.WHITE);
        JButton addCust = new JButton("➕ Add Customer");
        JButton viewArchive = new JButton("📂 Archive History");
        top.add(addCust); top.add(viewArchive);
        panel.add(top, BorderLayout.NORTH);

        // --- Table setup ---
        String[] cols = {"CustomerID","FirstName","LastName","Status","View Details","Update","Archive"};

        // This replaces the local 'tm'
        customersTableModel = new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){ return c>=4; }
        };

        JTable table = new JTable(customersTableModel);
        styleTable(table);
        table.setRowHeight(30);

        // Populate the table with active customers
        refreshCustomersTable(customersTableModel);

        // --- Add buttons in table ---
        addButtonToTable(table,4,"View",(row)->{
            Customer c = customers.get(row);
            showCustomerDetailsDialog(c);
        });
        addButtonToTable(table,5,"Update",(row)->{
            Customer c = customers.get(row);
            CustomerDialog d = new CustomerDialog(this, c, false);
            d.setVisible(true);
            refreshCustomersTable(customersTableModel);
        });
        addButtonToTable(table, 6, "Archive", (row) -> {
            Customer c = customers.get(row);
            int conf = JOptionPane.showConfirmDialog(this, "Archive this customer?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                archiveCustomer(c);
                refreshCustomersTable(customersTableModel);
            }
        });

        // --- Top button actions ---
        addCust.addActionListener(e -> {
            CustomerDialog d = new CustomerDialog(this, null, true);
            d.setVisible(true);
            refreshCustomersTable(customersTableModel);
        });

        viewArchive.addActionListener(e -> {
            showCustomerArchiveDialog();
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshCustomersTable(DefaultTableModel tm){
        tm.setRowCount(0);
        for (Customer c: customers){
            // Only show active customers
            if ("Active".equals(c.getStatus())) {
                tm.addRow(new Object[]{ c.getId(), c.getFirstName(), c.getLastName(), c.getStatus(), "View", "Update", "Archive" });
            }
        }
    }

    private void showCustomerDetailsDialog(Customer c) {
        StringBuilder info = new StringBuilder();
        info.append("First Name: ").append(c.getFirstName())
            .append("\nLast Name: ").append(c.getLastName())
            .append("\nEmail: ").append(c.getAddress())
            .append("\nContact Number: ").append(c.getContact());

        StringBuilder activeInst = new StringBuilder();
        for (Installment ins : installments) {
            if (ins.getCustomerID() == c.getId()) {  // use == for int
                activeInst.append(ins.getInstallmentID()).append(", ");
            }
        }

        String recentPay = "None";
        for (int i = payments.size() - 1; i >= 0; i--) {
            Payment p = payments.get(i);
            for (Installment ins : installments) {
                if (ins.getInstallmentID() == p.getInstallmentID() &&
                    ins.getCustomerID() == c.getId()) {  // use == for int
                    recentPay = p.getPaymentID() + " - " + p.getAmountPaid();
                    break;
                }
            }
            if (!recentPay.equals("None")) break;
        }

        info.append("\nActive Installment: ")
            .append(activeInst.length() == 0 ? "None" : activeInst.substring(0, activeInst.length() - 2))
            .append("\nRecent Payment: ").append(recentPay);

        JOptionPane.showMessageDialog(this, info.toString(), "Customer Details", JOptionPane.INFORMATION_MESSAGE);
    }

    public void archiveCustomer(Customer c){
        c.setStatus("Inactive");
        customers.remove(c);
        archivedCustomers.add(c);
        System.err.println(c);
        CustomerDAO.save(c);
        JOptionPane.showMessageDialog(this, "Customer moved to archive.");
    }

    private void showCustomerArchiveDialog(){
        JDialog d = new JDialog(this, "Archived Customers", true);
        d.setSize(600,400);
        d.setLocationRelativeTo(this);
        String[] cols = {"CustomerID","FirstName","LastName","Restore"};
        DefaultTableModel tm = new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){ return c>=3; }
        };
        JTable table = new JTable(tm);
        styleTable(table);
        for (Customer c: archivedCustomers) tm.addRow(new Object[]{ c.getId(), c.getFirstName(), c.getLastName(), "Restore" });
        
        addButtonToTable(table, 3, "Restore", (row) -> {
            Customer rc = archivedCustomers.get(row);
            rc.setStatus("Active");
            archivedCustomers.remove(rc);
            customers.add(rc);
            CustomerDAO.save(rc);

            // Refresh active customers table
            refreshCustomersTable(customersTableModel);

            // Remove row from archive table
            ((DefaultTableModel)table.getModel()).removeRow(row);
            JOptionPane.showMessageDialog(d, "Customer restored.");
        });

        d.add(new JScrollPane(table));
        d.setVisible(true);
    }

    // -------------------- INVENTORY --------------------
    private JPanel inventoryPanel(){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Color.WHITE);
        JButton addItem = new JButton("➕ Add Item");
        JButton history = new JButton("📜 History");
        JButton archive = new JButton("📂 Archive");
        top.add(addItem); top.add(history); top.add(archive);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Item ID","ItemName","Price","View Details","Update","Archive"};
        DefaultTableModel tm = new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){ return c>=3; }
        };
        JTable table = new JTable(tm);
        styleTable(table);
        table.setRowHeight(30);
        refreshItemsTable(tm);

        addButtonToTable(table,3,"View",(row)->{
            Item it = items.get(row);
            String info = "ItemID: "+it.getItemID()+"\nItemName: "+it.getName()+"\nDescription: "+it.getDescription()+"\nQuantity: "+it.getStock()+"\nPrice: "+it.getPrice();
            JOptionPane.showMessageDialog(this, info, "Item Details", JOptionPane.INFORMATION_MESSAGE);
        });
        addButtonToTable(table,4,"Update",(row)->{
            Item it = items.get(row);
            ItemDialog d = new ItemDialog(this, it, false);
            d.setVisible(true);
            refreshItemsTable(tm);
        });
        addButtonToTable(table,5,"Archive",(row)->{
            Item it = items.get(row);
            archiveItem(it);
            refreshItemsTable(tm);
        });

        addItem.addActionListener(e -> {
            ItemDialog d = new ItemDialog(this, null, true);
            d.setVisible(true);
            refreshItemsTable(tm);
        });

        archive.addActionListener(e -> showItemArchiveDialog());
        history.addActionListener(e -> {
            // Simple history: list item names and qty
            StringBuilder sb = new StringBuilder();
            for (Item it: items) sb.append(it.getItemID()).append(" - ").append(it.getName()).append(" (Qty: ").append(it.getStock()).append(")\n");
            JOptionPane.showMessageDialog(this, sb.length()==0? "No items.": sb.toString(), "Inventory History", JOptionPane.INFORMATION_MESSAGE);
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }
    
    private void archiveItem(Item it){
        ItemDAO.archiveItem(it.getItemID());
        items.clear();
        items.addAll(ItemDAO.getAllMysql());
        JOptionPane.showMessageDialog(this, "Item archived (status set to 'archived').");
    }
    
    private void refreshItemsTable(DefaultTableModel tm){
        tm.setRowCount(0);
        for (Item it: items){
            tm.addRow(new Object[]{ it.getItemID(), it.getName(), it.getPrice(), "View", "Update", "Archive" });
        }
    }

    private void showItemArchiveDialog(){
        JDialog d = new JDialog(this, "Archived Items", true);
        d.setSize(600,400);
        d.setLocationRelativeTo(this);

        String[] cols = {"ItemID","ItemName","Restore"};
        DefaultTableModel tm = new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){ return c>=2; }
        };
        JTable table = new JTable(tm);
        styleTable(table);

        List<Item> archived = ItemDAO.getArchivedMysql();
        for (Item it : archived)
            tm.addRow(new Object[]{ it.getItemID(), it.getName(), "Restore" });

        addButtonToTable(table, 2, "Restore", (row) -> {
            String id = (String) table.getValueAt(row, 0);
            ItemDAO.restoreItem(id);
            tm.removeRow(row);
            items.clear();
            items.addAll(ItemDAO.getAllMysql());
            JOptionPane.showMessageDialog(d, "Item restored (status set to 'active').");
        });

        d.add(new JScrollPane(table));
        d.setVisible(true);
    }


    // -------------------- INSTALLMENTS --------------------
    private JPanel installmentsPanel(){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Color.WHITE);
        JButton addInst = new JButton("➕ Add Installment");
        JButton archiveHist = new JButton("📂 Archive History");
        top.add(addInst); top.add(archiveHist);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"InstallmentID","CustomerID","FirstName","View Details","Update","Delete"};
        DefaultTableModel tm = new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){ return c>=3; }
        };
        JTable table = new JTable(tm);
        styleTable(table);
        table.setRowHeight(30);
        refreshInstallmentsTable(tm);

        addButtonToTable(table,3,"View",(row)->{
            Installment inst = installments.get(row);
            showInstallmentDetailsDialog(inst);
        });
        addButtonToTable(table,4,"Update",(row)->{
            Installment inst = installments.get(row);
            // redirect to payments tab by opening PaymentDialog prefilled
            PaymentDialog pd = new PaymentDialog(this, inst);
            pd.setVisible(true);
            // after payment maybe archive customer
        });
        addButtonToTable(table,5,"Archive",(row)->{
            int conf = JOptionPane.showConfirmDialog(this, 
                "Archive this installment?", 
                "Confirm Archive", 
                JOptionPane.YES_NO_OPTION);

            if (conf == JOptionPane.YES_OPTION) {
                Installment inst = installments.get(row);

                // ✅ Restock item quantities if needed
                for (Map.Entry<String,Integer> en : inst.getItems().entrySet()) {
                    for (Item it : items) {
                        if (it.getItemID().equals(en.getKey())) {
                            it.setStock(it.getStock() + en.getValue());
                            ItemDAO.saveMysql(it); // ✅ save updated stock
                            break;
                        }
                    }
                }

                // ✅ Mark installment as archived in DB
                InstallmentDAO.archiveInstallment(inst.getInstallmentID());

                // ✅ Remove from current list
                installments.remove(row);
                refreshInstallmentsTable(tm);

                JOptionPane.showMessageDialog(this, "Installment archived successfully.");
            }
        });

        addInst.addActionListener(e -> {
            AddInstallmentDialog d = new AddInstallmentDialog(this);
            d.setVisible(true);
            refreshInstallmentsTable(tm);
        });

        archiveHist.addActionListener(e -> {
            List<Installment> archived = InstallmentDAO.getArchivedMysql();
            if (archived.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No archived installments found.", "Installment Archive History", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (Installment ins : archived) {
                sb.append(ins.getInstallmentID())
                  .append(" - ")
                  .append(ins.getCustomerID())
                  .append(" | Balance: ").append(ins.getBalance())
                  .append(" | Status: Archived\n");
            }

            JOptionPane.showMessageDialog(this, sb.toString(), "Installment Archive History", JOptionPane.INFORMATION_MESSAGE);
        });


        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshInstallmentsTable(DefaultTableModel tm){
        tm.setRowCount(0);

        for (Installment ins : installments) {
            String fname = "";

            // Check active customers
            for (Customer c : customers) {
                if (c.getId() == ins.getCustomerID()) {
                    fname = c.getFirstName();
                    break;
                }
            }

            // If not found in active, check archived
            if (fname.isEmpty()) {
                for (Customer c : archivedCustomers) {
                    if (c.getId() == ins.getCustomerID()) {
                        fname = c.getFirstName();
                        break;
                    }
                }
            }

            tm.addRow(new Object[]{ ins.getInstallmentID(), ins.getCustomerID(), fname, "View", "Update", "Delete" });
        }
    }


    private void showInstallmentDetailsDialog(Installment inst){
        StringBuilder sb = new StringBuilder();
        sb.append("Installment ID: ").append(inst.getInstallmentID()).append("\n");

        // Find customer in active first, then archived
        String fname = "";
        Customer matchedCust = null;
        for (Customer c : customers){
            if (c.getId() == inst.getCustomerID()){
                matchedCust = c;
                break;
            }
        }
        if (matchedCust == null){
            for (Customer c : archivedCustomers){
                if (c.getId() == inst.getCustomerID()){
                    matchedCust = c;
                    break;
                }
            }
        }
        if (matchedCust != null){
            fname = matchedCust.getFirstName() + " " + matchedCust.getLastName();
            // Optionally, mark inactive
            if ("Inactive".equalsIgnoreCase(matchedCust.getStatus())) {
                fname += " (Inactive)";
            }
        }

        sb.append("FirstName: ").append(fname).append("\n");

        sb.append("ItemName: ");
        for (Map.Entry<String,Integer> en : inst.getItems().entrySet()){
            for (Item it : items) 
                if (it.getItemID().equals(en.getKey())) 
                    sb.append(it.getName()).append("(x").append(en.getValue()).append(") ");
        }

        sb.append("\nTotalPrice: ").append(inst.getTotalPrice())
          .append("\nPaidAmount: ").append(inst.getPaidAmount())
          .append("\nBalance: ").append(inst.getBalance())
          .append("\nDueDate: ").append(inst.getDueDate());

        JOptionPane.showMessageDialog(this, sb.toString(), "Installment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    // -------------------- PAYMENTS --------------------
    private JPanel paymentsPanel(){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Color.WHITE);
        JButton addPay = new JButton("➕ Add Payment");
        JButton viewRecent = new JButton("🕘 View Recent Payment");
        JButton report = new JButton("📄 Report");
        top.add(addPay); top.add(viewRecent); top.add(report);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"PaymentID","FirstName","InstallmentID","View Details","View History"};
        DefaultTableModel tm = new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){ return c>=3; }
        };
        JTable table = new JTable(tm);
        styleTable(table);
        table.setRowHeight(30);
        refreshPaymentsTable(tm);

        addButtonToTable(table,3,"View",(row)->{
            Payment p = payments.get(row);
            showPaymentDetailsDialog(p);
        });
        addButtonToTable(table,4,"History",(row)->{
            Payment p = payments.get(row);
            showPaymentHistory(p.getInstallmentID());
        });

        addPay.addActionListener(e -> {
            PaymentDialog d = new PaymentDialog(this, null);
            d.setVisible(true);
            refreshPaymentsTable(tm);
        });

        viewRecent.addActionListener(e -> {
            if (payments.isEmpty()) { JOptionPane.showMessageDialog(this, "No payments yet."); return; }
            Payment p = payments.get(payments.size()-1);
            showPaymentDetailsDialog(p);
        });

        report.addActionListener(e -> {
            // reuse report generator
            StringBuilder sb = new StringBuilder();
            sb.append("Payments Summary:\\n");
            for (Payment p: payments) sb.append(p.getPaymentID()).append(" | ").append(p.getInstallmentID()).append(" | ").append(p.getAmountPaid()).append("\\n");
            JOptionPane.showMessageDialog(this, sb.length()==0? "No payments.": sb.toString(), "Payments Report", JOptionPane.INFORMATION_MESSAGE);
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshPaymentsTable(DefaultTableModel tm){
        tm.setRowCount(0);
        payments.clear();

        // Load from DB instead of memory (if DAO exists)
        payments.addAll(PaymentDAO.getAll());

        for (Payment p : payments){
            String fname = "";

            // Find the installment
            Installment matchedInst = null;
            for (Installment ins : installments){
                if (ins.getInstallmentID() == p.getInstallmentID()){
                    matchedInst = ins;
                    break;
                }
            }

            if (matchedInst != null){
                for (Customer c : customers){
                    if (c.getId() == matchedInst.getCustomerID()){
                        fname = c.getFirstName();
                        break;
                    }
                }

                if (fname.isEmpty()){
                    for (Customer c : archivedCustomers){
                        if (c.getId() == matchedInst.getCustomerID()){
                            fname = c.getFirstName();
                            break;
                        }
                    }
                }
            }

            tm.addRow(new Object[]{ p.getPaymentID(), fname, p.getInstallmentID(), "View", "History" });
        }
    }


    private void showPaymentDetailsDialog(Payment p){
        Installment inst = null;
        for (Installment i: installments) 
            if (i.getInstallmentID() == p.getInstallmentID()) { inst = i; break; }

        if (inst == null) {
            JOptionPane.showMessageDialog(this, "Installment not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String fname = "";
        for (Customer c: customers) 
            if (c.getId() == inst.getCustomerID()) { 
                fname = c.getFirstName() + " " + c.getLastName(); 
                break;
            }

        String info = "FirstName: " + fname +
                      "\nInstallmentID: " + inst.getInstallmentID() + 
                      "\nItemName: ";

        for (Map.Entry<String,Integer> en: inst.getItems().entrySet()){
            for (Item it: items) 
                if (it.getItemID().equals(en.getKey())) 
                    info += it.getName() + "(x" + en.getValue() + ") ";
        }

        info += "\nTotalPrice: " + inst.getTotalPrice() +
                "\nPaidAmount: " + inst.getPaidAmount() +
                "\nBalance: " + inst.getBalance() +
                "\nDueDate: " + inst.getDueDate();

        JOptionPane.showMessageDialog(this, info, "Payment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showPaymentHistory(int installmentID){
        StringBuilder sb = new StringBuilder();
        sb.append("Payment History for Installment ").append(installmentID).append("\n\n");
        sb.append(String.format("%-10s %-12s %-10s %-10s\n", "PaymentID", "InstallmentID", "AmountPaid", "Date"));

        boolean hasPayments = false;
        for (Payment p : payments) {
            if (p.getInstallmentID() == installmentID) {
                sb.append(String.format("%-10s %-12s %-10.2f %-10s\n",
                         p.getPaymentID(), p.getInstallmentID(), p.getAmountPaid(), p.getDate()));
                hasPayments = true;
            }
        }

        JOptionPane.showMessageDialog(this,
            hasPayments ? sb.toString() : "No payments found.",
            "Payment History",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // -------------------- UTILITIES --------------------
    private void addButtonToTable(JTable table, int colIndex, String label, java.util.function.IntConsumer onClick){
        table.getColumnModel().getColumn(colIndex).setCellRenderer(new ButtonRenderer(label));
        table.getColumnModel().getColumn(colIndex).setCellEditor(new ButtonEditor(new JCheckBox(), label, onClick));
    }

    // Table styling
    private void styleTable(JTable table){
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(10,94,175));
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 14f));
        table.setSelectionBackground(new Color(200,230,255));
        table.setFillsViewportHeight(true);
        // center cells vertically
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);
    }

    // Renderers and Editors for buttons in JTable
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer(String text){ setText(text); setOpaque(true); }
        public Component getTableCellRendererComponent(JTable table,Object value, boolean isSelected, boolean hasFocus, int row, int column){
            setText((value==null)? "": value.toString());
            return this;
        }
    }
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean clicked;
        private java.util.function.IntConsumer onClick;
        private JTable tableRef;
        public ButtonEditor(JCheckBox checkBox, String label, java.util.function.IntConsumer onClick){
            super(checkBox);
            this.label = label;
            this.onClick = onClick;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        public Component getTableCellEditorComponent(JTable table,Object value, boolean isSelected, int row, int column){
            button.setText(label);
            clicked = true;
            this.tableRef = table;
            return button;
        }
        public Object getCellEditorValue(){
            if (clicked){
                int row = tableRef.getSelectedRow();
                onClick.accept(row);
            }
            clicked = false;
            return label;
        }
        public boolean stopCellEditing(){ clicked=false; return super.stopCellEditing(); }
    }

    // -------------------- DIALOG CLASSES --------------------

    // User Dialog (Add / Edit)
    class UserDialog extends JDialog {
        public UserDialog(Frame owner, User user, boolean isNew){
            super(owner, isNew? "Add User": "Edit User", true);
            setSize(360,230);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());
            JPanel p = new JPanel(new GridLayout(4,2,8,8));
            p.setBorder(new EmptyBorder(10,10,10,10));
            p.add(new JLabel("Username:")); JTextField tfUser = new JTextField(user==null? "": user.getUsername());
            p.add(tfUser);
            p.add(new JLabel("Password:")); JTextField tfPass = new JTextField(user==null? "": user.getPassword());
            p.add(tfPass);
            p.add(new JLabel("Role:")); JComboBox<String> cbRole = new JComboBox<>(new String[]{"user","admin"});
            if (user!=null) cbRole.setSelectedItem(user.getRole());
            p.add(cbRole);
            add(p, BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton ok = new JButton("Save");
            JButton cancel = new JButton("Cancel");
            btns.add(ok); btns.add(cancel);
            add(btns, BorderLayout.SOUTH);
            ok.addActionListener(e -> {
                String uname = tfUser.getText().trim();
                String pass = tfPass.getText();
                String role = (String)cbRole.getSelectedItem();
                if (uname.isEmpty()){ JOptionPane.showMessageDialog(this,"Username required"); return; }
                if (isNew){
                    User s = new User("U001",uname,pass,role);
                    users.add(s);
                    UserDAO.save(s);
                } else {
                    user.setUsername(uname); user.setPassword(pass); user.setRole(role);
                }
                dispose();
            });
            cancel.addActionListener(e -> dispose());
        }
    }

    // Customer Dialog
    class CustomerDialog extends JDialog {
        public CustomerDialog(Frame owner, Customer c, boolean isNew){
            super(owner, isNew? "Add Customer": "Edit Customer", true);
            setSize(420,300);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());
            JPanel p = new JPanel(new GridLayout(5,2,8,8));
            p.setBorder(new EmptyBorder(10,10,10,10));
            p.add(new JLabel("CustomerID:")); JTextField tfId = new JTextField(c==null? "": String.valueOf(c.getId()));
            p.add(tfId);
            p.add(new JLabel("First Name:")); JTextField tfFn = new JTextField(c==null? "": c.getFirstName());
            p.add(tfFn);
            p.add(new JLabel("Last Name:")); JTextField tfLn = new JTextField(c==null? "": c.getLastName());
            p.add(tfLn);
            p.add(new JLabel("Email Address:")); JTextField tfEmail = new JTextField(c==null? "": c.getAddress());
            p.add(tfEmail);
            p.add(new JLabel("Contact Number:")); JTextField tfContact = new JTextField(c==null? "": c.getContact());
            p.add(tfContact);
            add(p, BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton ok = new JButton("Save"); JButton cancel = new JButton("Cancel");
            btns.add(ok); btns.add(cancel);
            add(btns, BorderLayout.SOUTH);
            ok.addActionListener(e -> {
                String idText = tfId.getText().trim();
                if (idText.isEmpty()) {
                    JOptionPane.showMessageDialog(this,"CustomerID required");
                    return;
                }

                int id;
                try {
                    id = Integer.parseInt(idText); // parse String -> int
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,"CustomerID must be a number");
                    return;
                }

                if (isNew) {
                    Customer nc = new Customer(id, tfFn.getText(), tfLn.getText(), tfEmail.getText(), tfContact.getText(), "Active");
                    customers.add(nc);
                    CustomerDAO.save(nc);
                } else {
                    c.setId(id);
                    c.setFirstName(tfFn.getText());
                    c.setLastName(tfLn.getText());
                    c.setAddress(tfEmail.getText());
                    c.setContact(tfContact.getText());
                    customers.remove(c);
                    customers.add(c);
                    CustomerDAO.save(c);
                }

                dispose();
            });
            cancel.addActionListener(e -> dispose());
        }
    }

    // Item Dialog
    class ItemDialog extends JDialog {
        public ItemDialog(Frame owner, Item it, boolean isNew){
            super(owner, isNew? "Add Item": "Edit Item", true);
            setSize(420,320);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());
            JPanel p = new JPanel(new GridLayout(5,2,8,8));
            p.setBorder(new EmptyBorder(10,10,10,10));
            p.add(new JLabel("ItemID:")); JTextField tfId = new JTextField(it==null? "": it.getItemID());
            p.add(tfId);
            p.add(new JLabel("ItemName:")); JTextField tfName = new JTextField(it==null? "": it.getName());
            p.add(tfName);
            p.add(new JLabel("Description:")); JTextField tfDesc = new JTextField(it==null? "": it.getDescription());
            p.add(tfDesc);
            p.add(new JLabel("Price:")); JTextField tfPrice = new JTextField(it==null? "1": Integer.toString(it.getPrice()));
            p.add(tfPrice);
            p.add(new JLabel("Stock")); JTextField tfStock = new JTextField(it==null? "0": Double.toString(it.getStock()));
            p.add(tfStock);
            add(p, BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton ok = new JButton("Saves"); JButton cancel = new JButton("Cancel");
            btns.add(ok); btns.add(cancel);
            add(btns, BorderLayout.SOUTH);
            ok.addActionListener(e -> {
                String id = tfId.getText().trim(); if (id.isEmpty()){ JOptionPane.showMessageDialog(this,"ItemID required"); return; }
                if (isNew){
//                    items.add(new Item(id, tfName.getText(), tfDesc.getText(), Integer.parseInt(tfPrice.getText()), Double.parseDouble(tfStock.getText())));
//                    ItemDAO.save(newit);
                    
                    Item newit = new Item(id, tfName.getText(), tfDesc.getText(), Integer.parseInt(tfPrice.getText()), Double.parseDouble(tfStock.getText()));
                    items.add(newit);
                    ItemDAO.save(newit);
                } else {
                    it.setItemID(id); 
                    it.setName(tfName.getText()); 
                    it.setDescription(tfDesc.getText());
                    it.setPrice(Integer.parseInt(tfPrice.getText())); it.setStock(Double.parseDouble(tfStock.getText()));
                    
                    ItemDAO.save(it);
                }
                dispose();
            });
            cancel.addActionListener(e -> dispose());
        }
    }

    // Add Installment Dialog (with dropdowns and date picker)
    class AddInstallmentDialog extends JDialog {
        public AddInstallmentDialog(Frame owner){
            super(owner, "Add Installment", true);
            setSize(520,360);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());
            JPanel p = new JPanel(new GridLayout(6,2,8,8));
            p.setBorder(new EmptyBorder(10,10,10,10));
            p.add(new JLabel("CustomerID:"));
            JComboBox<String> cbCust = new JComboBox<>();
            for (Customer c: customers) cbCust.addItem(String.valueOf(c.getId()));
            p.add(cbCust);

            p.add(new JLabel("FirstName:"));
            JTextField tfFirst = new JTextField();
            tfFirst.setEditable(false);
            p.add(tfFirst);

            p.add(new JLabel("ItemID:"));
            JComboBox<String> cbItem = new JComboBox<>();
            for (Item it: items) cbItem.addItem(it.getItemID());
            p.add(cbItem);

            p.add(new JLabel("Quantity:"));
            JTextField tfQty = new JTextField("1");
            p.add(tfQty);

            p.add(new JLabel("TotalPrice:"));
            JTextField tfTotal = new JTextField();
            tfTotal.setEditable(false);
            p.add(tfTotal);

            p.add(new JLabel("DueDate (MM-dd-yyyy):"));
            SpinnerDateModel sdm = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
            JSpinner spinner = new JSpinner(sdm);
            JSpinner.DateEditor de = new JSpinner.DateEditor(spinner, "MM-dd-yyyy");
            spinner.setEditor(de);
            p.add(spinner);

            add(p, BorderLayout.CENTER);
            JPanel btns = new JPanel();
            JButton ok = new JButton("Create"); JButton cancel = new JButton("Cancel");
            btns.add(ok); btns.add(cancel);
            add(btns, BorderLayout.SOUTH);

            // listeners
            cbCust.addActionListener(e -> {
                String cid = (String)cbCust.getSelectedItem();
                for (Customer c: customers) if (c.getId().equals(cid)){ tfFirst.setText(c.getFirstName()); break; }
            });
            cbItem.addActionListener(e -> updateTotal(cbItem, tfQty, tfTotal));
            tfQty.getDocument().addDocumentListener(new DocumentListener(){
                public void insertUpdate(DocumentEvent e){ updateTotal(cbItem, tfQty, tfTotal); }
                public void removeUpdate(DocumentEvent e){ updateTotal(cbItem, tfQty, tfTotal); }
                public void changedUpdate(DocumentEvent e){ updateTotal(cbItem, tfQty, tfTotal); }
            });
            updateTotal(cbItem, tfQty, tfTotal);

            ok.addActionListener(e -> {
                String cid = (String)cbCust.getSelectedItem();

                String iid = (String)cbItem.getSelectedItem();
                int qty = 1;
                try { qty = Integer.parseInt(tfQty.getText()); } catch(Exception ex){ JOptionPane.showMessageDialog(this, "Invalid quantity"); return;}
                Item chosen = null; for (Item it: items) if (it.getItemID().equals(iid)) chosen=it;
                if (chosen==null){ JOptionPane.showMessageDialog(this,"Item not found"); return; }
                double total = chosen.getPrice()*qty;
                Date d = (Date)spinner.getValue();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String due = sdf.format(d);
                Map<String,Integer> map = new HashMap<>();
                map.put(iid, qty);
                String iidNew = String.format("%03d", installments.size()+1);
//                installments.add(new Installment(iidNew,cid,map,total,0,total,due));
                // decrement item quantity
                chosen.setStock(chosen.getStock()-qty);
                
                Installment inst = new Installment(iidNew,cid,map,total,0,total,due);
                installments.add(inst);
                InstallmentDAO.save(inst);
                
                JOptionPane.showMessageDialog(this, "Installment created: "+iidNew);
                dispose();
            });
            cancel.addActionListener(e -> dispose());
        }

        private void updateTotal(JComboBox<String> cbItem, JTextField tfQty, JTextField tfTotal){
            try {
                String iid = (String)cbItem.getSelectedItem();
                int qty = Integer.parseInt(tfQty.getText());
                double price = 0;
                for (Item it: items) if (it.getItemID().equals(iid)){ price=it.getPrice(); break; }
                tfTotal.setText(String.format("%.2f", price*qty));
            } catch(Exception ex){
                tfTotal.setText("0.00");
            }
        }
    }

    // Payment Dialog (Add payment and select installment(s))
    class PaymentDialog extends JDialog {
        public PaymentDialog(Frame owner, Installment preselected){
            super(owner, "Add Payment", true);
            setSize(600,420);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());
            JPanel top = new JPanel(new BorderLayout());
            top.setBorder(new EmptyBorder(8,8,8,8));
            String title = preselected==null? "Select Installment(s) to pay": "Pay Installment "+preselected.getInstallmentID();
            top.add(new JLabel(title), BorderLayout.NORTH);

            // list of installments with checkboxes
            JPanel listP = new JPanel();
            listP.setLayout(new BoxLayout(listP, BoxLayout.Y_AXIS));
            List<JCheckBox> checkboxes = new ArrayList<>();
            
            for (Installment ins : installments) {
                if (ins.getBalance() <= 0) continue; // skip fully paid
                String fname = "";
                for (Customer c : customers) {
                    if (c.getId() == ins.getCustomerID()) { // compare int with ==
                        fname = c.getFirstName();
                        break; // stop once found
                    }
                }
                JCheckBox cb = new JCheckBox(ins.getInstallmentID() + " | " + fname + " | Balance: " + ins.getBalance());
                cb.putClientProperty("inst", ins);
                checkboxes.add(cb);
                listP.add(cb);
            }

            if (preselected!=null){
                JCheckBox cb = new JCheckBox(preselected.getInstallmentID()+" | Preselected | Balance: "+preselected.getBalance());
                cb.putClientProperty("inst", preselected);
                cb.setSelected(true);
                checkboxes.clear();
                listP.removeAll();
                checkboxes.add(cb);
                listP.add(cb);
            }

            JScrollPane sp = new JScrollPane(listP);
            add(top, BorderLayout.NORTH);
            add(sp, BorderLayout.CENTER);

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
            bottom.setBorder(new EmptyBorder(8,8,8,8));
            bottom.add(new JLabel("Amount to pay:"));
            JTextField tfAmt = new JTextField(10);
            bottom.add(tfAmt);
            JButton payBtn = new JButton("Pay");
            JButton cancel = new JButton("Cancel");
            bottom.add(payBtn); bottom.add(cancel);
            add(bottom, BorderLayout.SOUTH);

            payBtn.addActionListener(e -> {
                List<Installment> toPay = new ArrayList<>();
                for (JCheckBox cb: checkboxes) if (cb.isSelected()) toPay.add((Installment)cb.getClientProperty("inst"));
                if (toPay.isEmpty()){ JOptionPane.showMessageDialog(this, "Select at least one installment to pay."); return; }
                double amt = 0;
                try { amt = Double.parseDouble(tfAmt.getText()); } catch(Exception ex){ JOptionPane.showMessageDialog(this,"Invalid amount"); return; }
                // allocate payment proportionally to installments' balances (simple approach)
                double remaining = amt;
                for (Installment ins: toPay){
                    if (remaining<=0) break;
                    double pay = Math.min(ins.getBalance(), remaining);
                    
                    // Create payment object (ID is auto-increment in DB)
                    Payment payment = new Payment(
                        0, // auto-generated ID
                        ins.getCustomerID(), // customer_id
                        ins.getInstallmentID(), // item_id (installment or product)
                        new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()),
                        pay
                    );
                    
                    // Save to MySQL
                    PaymentDAO.save(payment);
                    
                    // Update installment in memory
                    ins.setPaidAmount(ins.getPaidAmount() + pay);
                    ins.setBalance(ins.getTotalPrice() - ins.getPaidAmount());
                    remaining -= pay;
                    
                    // if installment finished, automatic archive customer
                    if (ins.getBalance() <= 0) {
                        Customer cust = null;
                        for (Customer c : customers) {
                            if (c.getId() == ins.getCustomerID()) { // fixed here
                                cust = c;
                                break;
                            }
                        }
                        if (cust != null) archiveCustomer(cust);
                    }

                }
                JOptionPane.showMessageDialog(this, "Payment recorded.");
                dispose();
            });

            cancel.addActionListener(e -> dispose());
        }
    }

    // -------------------- END DIALOG CLASSES --------------------

    // Utility: main
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> {
            User admin = new User("admin1", "admin", "admin", "admin");
            DashboardFrame f = new DashboardFrame(admin);
            f.setVisible(true);
        });
    }
}
