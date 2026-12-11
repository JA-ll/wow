import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

public class HomePanel extends JPanel implements Refreshable {
    private final ReportDAO dao = new ReportDAO();
    private final JLabel lblTotal = card(), lblAvail = card(), lblUse = card(),
                         lblCust = card(), lblRev = card();

    public HomePanel() {
        setLayout(new GridLayout(2, 3, 15, 15));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        add(wrap("Total Computers", lblTotal));
        add(wrap("Available", lblAvail));
        add(wrap("In Use", lblUse));
        add(wrap("Customers", lblCust));
        add(wrap("Today's Revenue", lblRev));
        refresh();
    }

    private static JLabel card() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 32));
        return l;
    }

    private JPanel wrap(String title, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
        try {
            int[] u = dao.unitCounts();
            lblTotal.setText(String.valueOf(u[0]));
            lblAvail.setText(String.valueOf(u[1]));
            lblUse.setText(String.valueOf(u[2]));
            lblCust.setText(String.valueOf(dao.customerCount()));
            lblRev.setText("PHP " + String.format("%.2f", dao.summary(LocalDate.now())[2]));
        } catch (SQLException e) {
            Ui.error(this, "Database error: " + e.getMessage());
        }
    }
}