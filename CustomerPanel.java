import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class CustomerPanel extends JPanel implements Refreshable {
    private final CustomerDAO dao = new CustomerDAO();
    private final DefaultTableModel model = Ui.model("ID", "Customer Code", "Full Name", "Contact No.");
    private final JTable table = new JTable(model);
    private final JTextField txtCode = new JTextField(18), txtName = new JTextField(18),
                             txtContact = new JTextField(11);
    private int selectedId = -1;

    public CustomerPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Code:")); form.add(txtCode);
        form.add(new JLabel("Full Name:")); form.add(txtName);
        form.add(new JLabel("Contact:")); form.add(txtContact);
        JButton btnAdd = new JButton("Add"), btnUpd = new JButton("Update"),
                btnDel = new JButton("Delete"), btnClr = new JButton("Clear");
        form.add(btnAdd); form.add(btnUpd); form.add(btnDel); form.add(btnClr);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(Ui.searchBar(table), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> save(false));
        btnUpd.addActionListener(e -> save(true));
        btnDel.addActionListener(e -> delete());
        btnClr.addActionListener(e -> clear());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fill();
        });
        refresh();
    }

    private void fill() {
        if (table.getSelectedRow() < 0) return;
        selectedId = Ui.selectedId(table);
        txtCode.setText(Ui.cell(table, 1).toString());
        txtName.setText(Ui.cell(table, 2).toString());
        txtContact.setText(Ui.cell(table, 3).toString());
    }

    private void clear() {
        selectedId = -1;
        txtCode.setText(""); txtName.setText(""); txtContact.setText("");
        table.clearSelection();
    }

    private void save(boolean update) {
        String code = txtCode.getText().trim(), name = txtName.getText().trim(),
               contact = txtContact.getText().trim();
        if (code.isEmpty() || name.isEmpty() || contact.isEmpty()) {
            Ui.error(this, "All fields are required.");
            return;
        }
        if (!contact.matches("\\d{7,15}")) {
            Ui.error(this, "Contact number must contain 7 to 15 digits.");
            return;
        }
        Customer c = new Customer(code, name, contact);
        try {
            if (update) {
                if (selectedId < 0) { Ui.error(this, "Select a record first."); return; }
                if (!Ui.confirm(this, "Update this customer?")) return;
                c.setId(selectedId);
                dao.update(c);
            } else {
                dao.insert(c);
            }
            Ui.info(this, "Customer saved.");
            clear();
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    private void delete() {
        if (selectedId < 0) { Ui.error(this, "Select a record first."); return; }
        if (!Ui.confirm(this, "Delete this customer?")) return;
        try {
            dao.delete(selectedId);
            Ui.info(this, "Customer deleted.");
            clear();
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (Customer c : dao.findAll()) {
                model.addRow(new Object[]{c.getId(), c.getCustomerCode(), c.getFullName(), c.getContactNo()});
            }
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }
}