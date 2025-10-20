import javax.swing.*;
import java.awt.*;

public class EditUserDialog extends JDialog {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private boolean saved = false;
    private User user;

    public EditUserDialog(Frame parent, User u){
        super(parent, "Edit User", true);
        this.user = u;
        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0,2,8,8));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        usernameField = new JTextField(u.getUsername());
        passwordField = new JPasswordField(u.getPassword());
        roleCombo = new JComboBox<>(new String[]{"Admin","User"});
        roleCombo.setSelectedItem(u.getRole());

        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Role:"));
        form.add(roleCombo);

        JPanel buttons = new JPanel();
        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        buttons.add(save); buttons.add(cancel);

        save.addActionListener(e -> {
            user.setUsername(usernameField.getText().trim());
            user.setPassword(new String(passwordField.getPassword()));
            user.setRole((String)roleCombo.getSelectedItem());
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