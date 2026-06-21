import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DiscountDAO {
    private Connection connection;

    public DiscountDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean insert(Discount discount) throws SQLException {
        String sql = "INSERT INTO discounts (name, amount) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, discount.getName());
            stmt.setDouble(2, discount.getAmount());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) discount.setDiscountId(rs.getInt(1));
                return true;
            }
            return false;
        }
    }

    public boolean update(Discount discount) throws SQLException {
        String sql = "UPDATE discounts SET name=?, amount=? WHERE discount_id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, discount.getName());
            stmt.setDouble(2, discount.getAmount());
            stmt.setInt(3, discount.getDiscountId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM discounts WHERE discount_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Discount> findAll() throws SQLException {
        List<Discount> list = new ArrayList<>();
        String sql = "SELECT * FROM discounts";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Discount d = new Discount();
                d.setDiscountId(rs.getInt("discount_id"));
                d.setName(rs.getString("name"));
                d.setAmount(rs.getDouble("amount"));
                list.add(d);
            }
        }
        return list;
    }

    public Discount findById(int id) throws SQLException {
        String sql = "SELECT * FROM discounts WHERE discount_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Discount d = new Discount();
                d.setDiscountId(rs.getInt("discount_id"));
                d.setName(rs.getString("name"));
                d.setAmount(rs.getDouble("amount"));
                return d;
            }
            return null;
        }
    }
}