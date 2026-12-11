import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComputerDAO extends BaseDAO<Computer> {

    private List<Computer> query(String sql) throws SQLException {
        List<Computer> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Computer c = new Computer(rs.getString("unit_name"), rs.getString("specs"),
                        rs.getDouble("hourly_rate"), rs.getString("status"));
                c.setId(rs.getInt("id"));
                list.add(c);
            }
        }
        return list;
    }

    @Override
    public List<Computer> findAll() throws SQLException {
        return query("SELECT * FROM computer_units ORDER BY unit_name");
    }

    public List<Computer> findAvailable() throws SQLException {
        return query("SELECT * FROM computer_units WHERE status='AVAILABLE' ORDER BY unit_name");
    }

    @Override
    public void insert(Computer c) throws SQLException {
        String sql = "INSERT INTO computer_units (unit_name, specs, hourly_rate, status) VALUES (?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, c.getUnitName());
            pst.setString(2, c.getSpecs());
            pst.setDouble(3, c.getHourlyRate());
            pst.setString(4, c.getStatus());
            pst.executeUpdate();
        }
    }

    @Override
    public void update(Computer c) throws SQLException {
        String sql = "UPDATE computer_units SET unit_name=?, specs=?, hourly_rate=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, c.getUnitName());
            pst.setString(2, c.getSpecs());
            pst.setDouble(3, c.getHourlyRate());
            pst.setString(4, c.getStatus());
            pst.setInt(5, c.getId());
            pst.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM computer_units WHERE id=?")) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }
}