import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SessionDAO extends BaseDAO<Session> {

    private static final String BASE =
        "SELECT s.id, s.computer_id, s.customer_id, c.unit_name, cu.full_name, s.start_time, " +
        "s.end_time, s.minutes_used, s.amount, s.status FROM sessions s " +
        "JOIN computer_units c ON s.computer_id = c.id " +
        "JOIN customers cu ON s.customer_id = cu.id ";

    private List<Session> query(String sql) throws SQLException {
        List<Session> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                list.add(new Session(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4),
                        rs.getString(5), rs.getTimestamp(6), rs.getTimestamp(7),
                        rs.getInt(8), rs.getDouble(9), rs.getString(10)));
            }
        }
        return list;
    }

    @Override
    public List<Session> findAll() throws SQLException {
        return query(BASE + "ORDER BY s.id DESC");
    }

    // Ended sessions that have no payment yet (used by Billing)
    public List<Session> findUnpaid() throws SQLException {
        return query(BASE + "WHERE s.status='ENDED' AND s.id NOT IN (SELECT session_id FROM payments) ORDER BY s.id");
    }

    // CREATE = start a session (uses a transaction)
    @Override
    public void insert(Session s) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement chk = conn.prepareStatement(
                        "SELECT COUNT(*) FROM sessions WHERE customer_id=? AND status='ACTIVE'")) {
                    chk.setInt(1, s.getCustomerId());
                    try (ResultSet rs = chk.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) throw new SQLException("Customer already has an active session.");
                    }
                }
                try (PreparedStatement pst = conn.prepareStatement(
                        "UPDATE computer_units SET status='IN_USE' WHERE id=? AND status='AVAILABLE'")) {
                    pst.setInt(1, s.getComputerId());
                    if (pst.executeUpdate() == 0) throw new SQLException("Computer is not available.");
                }
                try (PreparedStatement pst = conn.prepareStatement(
                        "INSERT INTO sessions (computer_id, customer_id, start_time, status) VALUES (?,?,NOW(),'ACTIVE')")) {
                    pst.setInt(1, s.getComputerId());
                    pst.setInt(2, s.getCustomerId());
                    pst.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // UPDATE = end the session, compute minutes and bill (minimum 1 minute)
    @Override
    public void update(Session s) throws SQLException {
        String calc = "GREATEST(1, TIMESTAMPDIFF(MINUTE, s.start_time, NOW()))";
        String sql = "UPDATE sessions s JOIN computer_units c ON s.computer_id = c.id " +
                     "SET s.end_time = NOW(), s.minutes_used = " + calc + ", " +
                     "s.amount = ROUND(" + calc + " / 60 * c.hourly_rate, 2), s.status = 'ENDED' " +
                     "WHERE s.id = ? AND s.status = 'ACTIVE'";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pst = conn.prepareStatement(sql)) {
                    pst.setInt(1, s.getId());
                    if (pst.executeUpdate() == 0) throw new SQLException("Session is not active.");
                }
                try (PreparedStatement pst = conn.prepareStatement(
                        "UPDATE computer_units SET status='AVAILABLE' " +
                        "WHERE id = (SELECT computer_id FROM sessions WHERE id=?)")) {
                    pst.setInt(1, s.getId());
                    pst.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pst = conn.prepareStatement(
                        "UPDATE computer_units SET status='AVAILABLE' " +
                        "WHERE id = (SELECT computer_id FROM sessions WHERE id=? AND status='ACTIVE')")) {
                    pst.setInt(1, id);
                    pst.executeUpdate();
                }
                try (PreparedStatement pst = conn.prepareStatement("DELETE FROM sessions WHERE id=?")) {
                    pst.setInt(1, id);
                    pst.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}