import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard(User user) {
        setTitle("Internet Cafe Management System");
        setSize(1150, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 60, 114));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel title = new JLabel("Internet Cafe Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel who = new JLabel("Logged in: " + user.getDisplayName() + "   ");
        who.setForeground(Color.WHITE);
        JButton logout = new JButton("Logout");
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(who);
        right.add(logout);
        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Home", new HomePanel());
        tabs.addTab("Computer Units", new ComputerPanel());
        tabs.addTab("Customers", new CustomerPanel());
        tabs.addTab("Sessions", new SessionPanel());
        tabs.addTab("Billing", new BillingPanel());
        tabs.addTab("Daily Reports", new ReportPanel());
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c instanceof Refreshable) ((Refreshable) c).refresh();   // polymorphism via interface
        });

        logout.addActionListener(e -> {
            if (Ui.confirm(this, "Log out?")) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}