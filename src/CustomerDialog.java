import java.awt.*;
import javax.swing.*;

public class CustomerDialog extends JDialog {
    public CustomerDialog(Frame owner, Customer c, boolean isNew){
        super(owner, isNew? "Add Customer": "Edit Customer", true);
        setSize(420,300);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        JPanel p = new JPanel(new GridLayout(5,2,8,8));
        p.setBorder(new javax.swing.border.EmptyBorder(10,10,10,10));
        p.add(new JLabel("CustomerID:")); JTextField tfId = new JTextField(c==null? "": c.getId());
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
        JButton ok = new JButton("Saves"); JButton cancel = new JButton("Cancel");
        btns.add(ok); btns.add(cancel);
        add(btns, BorderLayout.SOUTH);
        ok.addActionListener(e -> {
            String id = tfId.getText().trim();
            if (id.isEmpty()){ JOptionPane.showMessageDialog(this,"CustomerID required"); return; }
            DashboardFrame outer = (DashboardFrame)owner;
            
            System.err.println("1"); 
            if (isNew){
                System.err.println("2"); 
                Customer nc = new Customer(id, tfFn.getText(), tfLn.getText(), tfEmail.getText(), tfContact.getText());
                outer.customers.add(nc);
                CustomerDAO.save(nc);
            } else {
                System.err.println("3"); 
                c.setId(id); c.setFirstName(tfFn.getText()); c.setLastName(tfLn.getText()); c.setAddress(tfEmail.getText()); c.setContact(tfContact.getText());
                CustomerDAO.save(c);
            }
            dispose();
        });
        cancel.addActionListener(e -> dispose());
    }
}
