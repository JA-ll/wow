import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class BillingPanel extends JPanel implements Refreshable {
    private final PaymentDAO dao = new PaymentDAO();
    private final SessionDAO sessionDao = new SessionDAO();
    private final DefaultTableModel model = Ui.model("ID", "Session", "Computer", "Customer",
            "Amount Due", "Amount Paid", "Method", "Paid At");
    private final JTable table = new JTable(model);
    private final JComboBox<Session> cbSession = new JComboBox<>();
    private final JTextField txtAmount = new JTextField(7);
    private final JComboBox<String> cbMethod = new JComboBox<>(new String[]{"CASH", "GCASH", "CARD"});

    public BillingPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Unpaid Session:")); form.add(cbSession);
        form.add(new JLabel("Amount Paid:")); form.add(txtAmount);
        form.add(new JLabel("Method:")); form.add(cbMethod);
        JButton btnPay = new JButton("Record Payment"), btnUpd = new JButton("Update Selected"),
                btnDel = new JButton("Delete");
        form.add(btnPay); form.add(btnUpd); form.add(btnDel);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(Ui.searchBar(table), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        cbSession.addActionListener(e -> {
            Session s = (Session) cbSession.getSelectedItem();
            if (s != null) txtAmount.setText(String.valueOf(s.getAmount()));
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                txtAmount.setText(Ui.cell(table, 5).toString());
                cbMethod.setSelectedItem(Ui.cell(table, 6).toString());
            }
        });
        btnPay.addActionListener(e -> pay());
        btnUpd.addActionListener(e -> update());
        btnDel.addActionListener(e -> delete());
        refresh();
    }

    private Double parseAmount() {
        try {
            double a = Double.parseDouble(txtAmount.getText().trim());
            if (a <= 0) throw new NumberFormatException();
            return a;
        } catch (NumberFormatException ex) {
            Ui.error(this, "Enter a valid positive amount.");
            return null;
        }
    }

    private void pay() {
        Session s = (Session) cbSession.getSelectedItem();
        if (s == null) { Ui.error(this, "No unpaid session selected."); return; }
        Double amt = parseAmount();
        if (amt == null) return;
        if (amt < s.getAmount()) {
            Ui.error(this, "Amount paid is less than the amount due (PHP " + s.getAmount() + ").");
            return;
        }
        if (!Ui.confirm(this, "Record payment of PHP " + amt + "?")) return;
        try {
            dao.insert(new Payment(s.getId(), amt, (String) cbMethod.getSelectedItem()));
            Ui.info(this, "Payment recorded.");
            txtAmount.setText("");
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    private void update() {
        int id = Ui.selectedId(table);
        if (id < 0) { Ui.error(this, "Select a payment in the table first."); return; }
        Double amt = parseAmount();
        if (amt == null) return;
        double due = Double.parseDouble(Ui.cell(table, 4).toString());
        if (amt < due) { Ui.error(this, "Amount paid is less than the amount due."); return; }
        if (!Ui.confirm(this, "Update this payment?")) return;
        try {
            Payment p = new Payment(0, amt, (String) cbMethod.getSelectedItem());
            p.setId(id);
            dao.update(p);
            Ui.info(this, "Payment updated.");
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    private void delete() {
        int id = Ui.selectedId(table);
        if (id < 0) { Ui.error(this, "Select a payment first."); return; }
        if (!Ui.confirm(this, "Delete this payment record?")) return;
        try {
            dao.delete(id);
            Ui.info(this, "Payment deleted.");
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (Payment p : dao.findAll()) {
                model.addRow(new Object[]{p.getId(), p.getSessionId(), p.getUnitName(),
                        p.getCustomerName(), p.getAmountDue(), p.getAmountPaid(),
                        p.getMethod(), p.getPaidAt()});
            }
            cbSession.removeAllItems();
            for (Session s : sessionDao.findUnpaid()) cbSession.addItem(s);
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }
}