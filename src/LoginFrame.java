import java.awt.*;
import java.io.*;
import java.util.List;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox rememberMeCheckBox;
    private UserDAO userDAO;

    public LoginFrame() {
        setTitle("Login - Installment System");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0, 51, 102));

        userDAO = new UserDAO();
        checkDefaultAdmin();

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(0, 51, 102));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("User Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        panel.add(userLabel, gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(15);
        usernameField.setText("admin"); // ✅ default dev username
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        panel.add(passLabel, gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(15);
        passwordField.setText("admin123"); // ✅ default dev password
        panel.add(passwordField, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        rememberMeCheckBox = new JCheckBox("Remember Me");
        rememberMeCheckBox.setForeground(Color.WHITE);
        rememberMeCheckBox.setBackground(new Color(0, 51, 102));
        panel.add(rememberMeCheckBox, gbc);

        JButton loginButton = new JButton("Login");
        JButton createUserButton = new JButton("Create New User");

        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(loginButton, gbc);
        gbc.gridx = 1;
        panel.add(createUserButton, gbc);

        loadRememberedUser();

        add(panel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> performLogin());
        createUserButton.addActionListener(e -> openCreateUserDialog());
    }

    private void checkDefaultAdmin() {
        List<User> users = userDAO.getAllMysql();
        if (users.isEmpty()) {
            User admin = new User("1", "admin", "admin123", "admin");
            userDAO.save(admin);
        }
    }

    private void performLogin() {
        // ✅ Get the text from input fields (not hardcoded)
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // If fields are empty
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Login Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (
            // ✅ Define the Connection here — this fixes your “cannot find symbol c” issue
            var c = MySqlDatabase.getConnection();
            var ps = c.prepareStatement(
                "SELECT id, username, password_hash, role FROM users WHERE username=? AND password_hash=?")
        ) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    // ✅ Build the logged-in user object
                    User u = new User(
                        rs.getString("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("role")
                    );

                    Session.currentUser = u;
                    
                    System.out.println("Logged in user: " + u.getUsername() + " | role=" + u.getRole());
                    JOptionPane.showMessageDialog(this, "Login successful! Welcome " + u.getUsername());

                    // ✅ Open dashboard with correct user role
                    new DashboardFrame(u).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }



    private void loadRememberedUser() {
        try (FileInputStream fis = new FileInputStream("remember_me.properties")) {
            java.util.Properties props = new java.util.Properties();
            props.load(fis);
            String savedUser = props.getProperty("username");
            if (savedUser != null) {
                usernameField.setText(savedUser);
                rememberMeCheckBox.setSelected(true);
            }
        } catch (IOException ignored) {}
    }

    private void saveRememberedUser(String username) {
        try (FileOutputStream fos = new FileOutputStream("remember_me.properties")) {
            java.util.Properties props = new java.util.Properties();
            props.setProperty("username", username);
            props.store(fos, null);
        } catch (IOException ignored) {}
    }

    private void clearRememberedUser() {
        File f = new File("remember_me.properties");
        if (f.exists()) f.delete();
    }

    private void openCreateUserDialog() {
        new CreateUserDialog(this).setVisible(true);
    }
}
