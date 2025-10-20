import java.awt.*;
import javax.swing.*;

public class UserDialog extends JDialog {
    public UserDialog(Frame owner, User user, boolean isNew){
        super(owner, isNew? "Add User": "Edit User", true);
        setSize(360,230);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        JPanel p = new JPanel(new GridLayout(4,2,8,8));
        p.setBorder(new javax.swing.border.EmptyBorder(10,10,10,10));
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
                User u = new User(uname,pass,role, role);
                DashboardFrame outer = (DashboardFrame)owner;
                outer.users.add(u);
                UserDAO.save(u);
            } else {
                user.setUsername(uname); user.setPassword(pass); user.setRole(role);
                UserDAO.save(user);
            }
            dispose();
        });
        cancel.addActionListener(e -> dispose());
    }
}
