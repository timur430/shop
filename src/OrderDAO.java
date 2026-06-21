import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    private Connection connection;

    public OrderDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean insert(Order order) throws SQLException {
        String sql = "INSERT INTO orders (client_id, discount_id, sale_date, delivery_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setObject(1, order.getClientId(), java.sql.Types.INTEGER);
            stmt.setObject(2, order.getDiscountId(), java.sql.Types.INTEGER);
            stmt.setDate(3, order.getSaleDate());
            stmt.setDate(4, order.getDeliveryDate());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    order.setOrderId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(Order order) throws SQLException {
        String sql = "UPDATE orders SET client_id=?, discount_id=?, sale_date=?, delivery_date=? WHERE order_id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, order.getClientId(), java.sql.Types.INTEGER);
            stmt.setObject(2, order.getDiscountId(), java.sql.Types.INTEGER);
            stmt.setDate(3, order.getSaleDate());
            stmt.setDate(4, order.getDeliveryDate());
            stmt.setInt(5, order.getOrderId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int orderId) throws SQLException {
        String sql = "DELETE FROM orders WHERE order_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            return stmt.executeUpdate() > 0;
        }
    }

    public Order findById(int orderId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
            return null;
        }
    }

    public List<Order> findByClient(int clientId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE client_id = ? ORDER BY sale_date DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Order> findAll() throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY sale_date DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        int cid = rs.getInt("client_id");
        o.setClientId(rs.wasNull() ? null : cid);
        int did = rs.getInt("discount_id");
        o.setDiscountId(rs.wasNull() ? null : did);
        o.setSaleDate(rs.getDate("sale_date"));
        o.setDeliveryDate(rs.getDate("delivery_date"));
        return o;
    }
}