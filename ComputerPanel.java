import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class ComputerPanel extends JPanel implements Refreshable {
    private final ComputerDAO dao = new ComputerDAO();
    private final DefaultTableModel model = Ui.model("ID", "Unit Name", "Specs", "Rate/Hour", "Status");
    private final JTable table = new JTable(model);
    private final JTextField txtName = new JTextField(18), txtSpecs = new JTextField(18),
                             txtRate = new JTextField(6);
    private final JComboBox<String> cbStatus =
            new JComboBox<>(new String[]{"AVAILABLE", "MAINTENANCE", "IN_USE"});
    private int selectedId = -1;

    public ComputerPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Unit Name:")); form.add(txtName);
        form.add(new JLabel("Specs:")); form.add(txtSpecs);
        form.add(new JLabel("Rate/Hour:")); form.add(txtRate);
        form.add(new JLabel("Status:")); form.add(cbStatus);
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
        txtName.setText(Ui.cell(table, 1).toString());
        txtSpecs.setText(Ui.cell(table, 2).toString());
        txtRate.setText(Ui.cell(table, 3).toString());
        cbStatus.setSelectedItem(Ui.cell(table, 4).toString());
    }

    private void clear() {
        selectedId = -1;
        txtName.setText(""); txtSpecs.setText(""); txtRate.setText("");
        cbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private void save(boolean update) {
        String name = txtName.getText().trim(), specs = txtSpecs.getText().trim(),
               rateText = txtRate.getText().trim();
        if (name.isEmpty() || specs.isEmpty() || rateText.isEmpty()) {
            Ui.error(this, "All fields are required.");
            return;
        }
        double rate = 0;
        try {
            rate = Double.parseDouble(rateText);
            if (rate <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            Ui.error(this, "Rate must be a positive number.");
            return;
        }
        Computer c = new Computer(name, specs, rate, (String) cbStatus.getSelectedItem());
        try {
            if (update) {
                if (selectedId < 0) { Ui.error(this, "Select a record first."); return; }
                if (!Ui.confirm(this, "Update this computer unit?")) return;
                c.setId(selectedId);
                dao.update(c);
            } else {
                dao.insert(c);
            }
            Ui.info(this, "Computer unit saved.");
            clear();
            refresh();
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }

    private void delete() {
        if (selectedId < 0) { Ui.error(this, "Select a record first."); return; }
        if (!Ui.confirm(this, "Delete this computer unit?")) return;
        try {
            dao.delete(selectedId);
            Ui.info(this, "Computer unit deleted.");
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
            for (Computer c : dao.findAll()) {
                model.addRow(new Object[]{c.getId(), c.getUnitName(), c.getSpecs(),
                        c.getHourlyRate(), c.getStatus()});
            }
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }
}