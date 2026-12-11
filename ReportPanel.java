import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ReportPanel extends JPanel implements Refreshable {
    private final ReportDAO dao = new ReportDAO();
    private final DefaultTableModel model = Ui.model("Session ID", "Computer", "Customer",
            "Start", "End", "Minutes", "Amount", "Status");
    private final JTable table = new JTable(model);
    private final JTextField txtDate = new JTextField(LocalDate.now().toString(), 9);
    private final JLabel lblSummary = new JLabel(" ");

    public ReportPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Date (yyyy-mm-dd):"));
        form.add(txtDate);
        JButton btnGen = new JButton("Generate Report"), btnPrint = new JButton("Print");
        form.add(btnGen);
        form.add(btnPrint);

        lblSummary.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(lblSummary, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnGen.addActionListener(e -> refresh());
        btnPrint.addActionListener(e -> {
            try {
                table.print();
            } catch (PrinterException ex) {
                Ui.error(this, "Print failed: " + ex.getMessage());
            }
        });
        refresh();
    }

    @Override
    public void refresh() {
        LocalDate day;
        try {
            day = LocalDate.parse(txtDate.getText().trim());
        } catch (DateTimeParseException ex) {
            Ui.error(this, "Invalid date. Use the format yyyy-mm-dd.");
            return;
        }
        try {
            double[] s = dao.summary(day);
            lblSummary.setText(String.format("Sessions: %d   |   Minutes used: %d   |   Revenue collected: PHP %.2f",
                    (int) s[0], (int) s[1], s[2]));
            model.setRowCount(0);
            for (Object[] row : dao.sessionsOn(day)) model.addRow(row);
        } catch (SQLException ex) {
            Ui.dbError(this, ex);
        }
    }
}