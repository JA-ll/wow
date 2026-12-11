import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginForm extends JFrame {
    private final JTextField txtUser = new JTextField(15);
    private final JPasswordField txtPass = new JPasswordField(15);

    public LoginForm() {
        setTitle("Internet Cafe - Login");
        setSize(380, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        form.add(new JLabel("Username:"));
        form.add(txtUser);
        form.add(new JLabel("Password:"));
        form.add(txtPass);
        JButton btn = new JButton("Login");
        form.add(new JLabel());
        form.add(btn);

        JLabel title = new JLabel("INTERNET CAFE SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        btn.addActionListener(e -> login());
        getRootPane().setDefaultButton(btn);
    }

    private void login() {
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());
        if (u.isEmpty() || p.isEmpty()) {
            Ui.error(this, "Username and password are required.");
            return;
        }
        try {
            User user = new UserDAO().login(u, p);
            if (user == null) {
                Ui.error(this, "Invalid username or password.");
                return;
            }
            new Dashboard(user).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            Ui.error(this, "Database error: " + ex.getMessage());
        }
    }
}