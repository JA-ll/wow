import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO extends BaseDAO<Payment> {

    @Override
    public List<Payment> findAll() throws SQLException {
        String sql = "SELECT p.id, p.session_id, c.unit_name, cu.full_name, s.amount, " +
                     "p.amount_paid, p.payment_method, p.paid_at FROM payments p " +
                     "JOIN sessions s ON p.session_id = s.id " +
                     "JOIN computer_units c ON s.computer_id = c.id " +
                     "JOIN customers cu ON s.customer_id = cu.id ORDER BY p.id DESC";
        List<Payment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                list.add(new Payment(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                        rs.getDouble(5), rs.getDouble(6), rs.getString(7), rs.getTimestamp(8)));
            }
        }
        return list;
    }

    @Override
    public void insert(Payment p) throws SQLException {
        String sql = "INSERT INTO payments (session_id, amount_paid, payment_method) VALUES (?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, p.getSessionId());
            pst.setDouble(2, p.getAmountPaid());
            pst.setString(3, p.getMethod());
            pst.executeUpdate();
        }
    }

    @Override
    public void update(Payment p) throws SQLException {
        String sql = "UPDATE payments SET amount_paid=?, payment_method=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDouble(1, p.getAmountPaid());
            pst.setString(2, p.getMethod());
            pst.setInt(3, p.getId());
            pst.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM payments WHERE id=?")) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }
}