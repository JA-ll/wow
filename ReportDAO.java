import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    // {total units, available, in use}
    public int[] unitCounts() throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(status='AVAILABLE'),0), " +
                     "COALESCE(SUM(status='IN_USE'),0) FROM computer_units";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            rs.next();
            return new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(3)};
        }
    }

    public int customerCount() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT COUNT(*) FROM customers");
             ResultSet rs = pst.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // {sessions started, minutes used, revenue collected}
    public double[] summary(LocalDate day) throws SQLException {
        double[] result = new double[3];
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement pst = conn.prepareStatement(
                    "SELECT COUNT(*), COALESCE(SUM(minutes_used),0) FROM sessions WHERE DATE(start_time)=?")) {
                pst.setDate(1, Date.valueOf(day));
                try (ResultSet rs = pst.executeQuery()) {
                    rs.next();
                    result[0] = rs.getInt(1);
                    result[1] = rs.getInt(2);
                }
            }
            try (PreparedStatement pst = conn.prepareStatement(
                    "SELECT COALESCE(SUM(amount_paid),0) FROM payments WHERE DATE(paid_at)=?")) {
                pst.setDate(1, Date.valueOf(day));
                try (ResultSet rs = pst.executeQuery()) {
                    rs.next();
                    result[2] = rs.getDouble(1);
                }
            }
        }
        return result;
    }

    public List<Object[]> sessionsOn(LocalDate day) throws SQLException {
        String sql = "SELECT s.id, c.unit_name, cu.full_name, s.start_time, s.end_time, " +
                     "s.minutes_used, s.amount, s.status FROM sessions s " +
                     "JOIN computer_units c ON s.computer_id = c.id " +
                     "JOIN customers cu ON s.customer_id = cu.id " +
                     "WHERE DATE(s.start_time)=? ORDER BY s.start_time";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDate(1, Date.valueOf(day));
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getTimestamp(4), rs.getTimestamp(5), rs.getInt(6),
                            rs.getDouble(7), rs.getString(8)});
                }
            }
        }
        return rows;
    }
}