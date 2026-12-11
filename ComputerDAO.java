import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO extends BaseDAO<Customer> {

    @Override
    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("SELECT * FROM customers ORDER BY full_name");
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Customer c = new Customer(rs.getString("customer_code"),
                        rs.getString("full_name"), rs.getString("contact_no"));
                c.setId(rs.getInt("id"));
                list.add(c);
            }
        }
        return list;
    }

    @Override
    public void insert(Customer c) throws SQLException {
        String sql = "INSERT INTO customers (customer_code, full_name, contact_no) VALUES (?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, c.getCustomerCode());
            pst.setString(2, c.getFullName());
            pst.setString(3, c.getContactNo());
            pst.executeUpdate();
        }
    }

    @Override
    public void update(Customer c) throws SQLException {
        String sql = "UPDATE customers SET customer_code=?, full_name=?, contact_no=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, c.getCustomerCode());
            pst.setString(2, c.getFullName());
            pst.setString(3, c.getContactNo());
            pst.setInt(4, c.getId());
            pst.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM customers WHERE id=?")) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }
}