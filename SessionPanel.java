import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class SessionPanel extends JPanel implements Refreshable {
    private final SessionDAO dao = new SessionDAO();
    private final ComputerDAO computerDao = new ComputerDAO();
    private final CustomerDAO customerDao = new CustomerDAO();
    private final DefaultTableModel model = Ui.model("ID", "Computer", "Customer", "Start",
            "End", "Minutes", "Amount", "Status");
    private final JTable table = new JTable(model);
    private final JComboBox<Computer> cbComputer = new JComboBox<>();
    private final JComboBox<Customer> cbCustomer = new JComboBox<>();

    public SessionPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Computer:")); form.add(cbComputer);
        form.add(new JLabel("Customer:")); form.add(cbCustomer);
        JButton btnStart = new JButton("Start Session"), btnEnd = new JButton("End Selected Session"),
                btnDel = new JButton("Delete"), btnRef = new JButton("Refresh");
        form.add(btnStart); form.add(btnEnd); form.add(btnDel); form.add(btnRef);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(Ui.searchBar(table), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnStart.addActionListener(e -> start());
        btnEnd.addActionListener(e -> end());
        btnDel.addActionListener(e -> delete());
        btnRef.addActionListener(e -> refresh());
        refresh();
    }

    private void start() {
        Computer c = (Computer) cbComputer.getSelectedItem();
        Customer cu = (Customer) cbCustomer.getSelectedItem();
        if (c == null || cu == null) {
            Ui.error(this, "Select an available computer and a customer.");
            return;
        }
        if (!Ui.confirm(this, "Start session for " + cu.getFullName() + " on " + c.getUnitName() + "?")) return;
        try {
            dao.insert(new Session(c.getId(), cu.getId()));
            Ui.info(this, "Session started.");
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    private void end() {
        int id = Ui.selectedId(table);
        if (id < 0) { Ui.error(this, "Select a session first."); return; }
        if (!"ACTIVE".equals(Ui.cell(table, 7))) {
            Ui.error(this, "This session has already ended.");
            return;
        }
        if (!Ui.confirm(this, "End this session and compute the bill?")) return;
        try {
            Session s = new Session(0, 0);
            s.setId(id);
            dao.update(s);
            Ui.info(this, "Session ended. Go to Billing to record the payment.");
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    private void delete() {
        int id = Ui.selectedId(table);
        if (id < 0) { Ui.error(this, "Select a session first."); return; }
        if (!Ui.confirm(this, "Delete this session record?")) return;
        try {
            dao.delete(id);
            Ui.info(this, "Session deleted.");
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (Session s : dao.findAll()) {
                model.addRow(new Object[]{s.getId(), s.getUnitName(), s.getCustomerName(),
                        s.getStartTime(), s.getEndTime(), s.getMinutes(), s.getAmount(), s.getStatus()});
            }
            cbComputer.removeAllItems();
            for (Computer c : computerDao.findAvailable()) cbComputer.addItem(c);
            cbCustomer.removeAllItems();
            for (Customer c : customerDao.findAll()) cbCustomer.addItem(c);
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }
}