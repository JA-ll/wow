import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.regex.Pattern;

public class Ui {

    public static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static void error(Component p, String m) {
        JOptionPane.showMessageDialog(p, m, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component p, String m) {
        JOptionPane.showMessageDialog(p, m, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component p, String m) {
        return JOptionPane.showConfirmDialog(p, m, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    public static void dbError(Component p, SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException) {
            error(p, "Duplicate value, or this record is used by other records.");
        } else {
            error(p, "Database error: " + e.getMessage());
        }
    }

    // Adds a live search box that filters the table
    public static JPanel searchBar(JTable table) {
        JTextField field = new JTextField(20);
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);
        field.getDocument().addDocumentListener(new DocumentListener() {
            private void apply() {
                String x = field.getText().trim();
                sorter.setRowFilter(x.isEmpty() ? null
                        : RowFilter.regexFilter("(?i)" + Pattern.quote(x)));
            }
            public void insertUpdate(DocumentEvent e) { apply(); }
            public void removeUpdate(DocumentEvent e) { apply(); }
            public void changedUpdate(DocumentEvent e) { apply(); }
        });
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel("Search:"));
        p.add(field);
        return p;
    }

    // Returns the ID (column 0) of the selected row, or -1
    public static int selectedId(JTable table) {
        int r = table.getSelectedRow();
        if (r < 0) return -1;
        return (Integer) table.getModel().getValueAt(table.convertRowIndexToModel(r), 0);
    }

    public static Object cell(JTable table, int col) {
        int r = table.getSelectedRow();
        return table.getModel().getValueAt(table.convertRowIndexToModel(r), col);
    }
}