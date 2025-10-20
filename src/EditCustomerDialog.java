import javax.swing.*;
import java.awt.*;

public class EditCustomerDialog extends JDialog {
    private JTextField fnField, lnField, addrField, contactField;
    private boolean saved = false;
    private Customer customer;

    public EditCustomerDialog(Frame parent, Customer c){
        super(parent, "Edit Customer", true);
        this.customer = c;
        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0,2,8,8));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        fnField = new JTextField(c.getFirstName());
        lnField = new JTextField(c.getLastName());
        addrField = new JTextField(c.getAddress());
        contactField = new JTextField(c.getContact());

        form.add(new JLabel("First Name:")); form.add(fnField);
        form.add(new JLabel("Last Name:")); form.add(lnField);
        form.add(new JLabel("Address:")); form.add(addrField);
        form.add(new JLabel("Contact:")); form.add(contactField);

        JPanel buttons = new JPanel();
        JButton save = new JButton("Savess");
        JButton cancel = new JButton("Cancel");
        buttons.add(save); buttons.add(cancel);

        save.addActionListener(e -> {
            customer.setFirstName(fnField.getText().trim());
            customer.setLastName(lnField.getText().trim());
            customer.setAddress(addrField.getText().trim());
            customer.setContact(contactField.getText().trim());
            saved = true;
            dispose();
        });
        cancel.addActionListener(e -> dispose());

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isSaved(){ return saved; }
}