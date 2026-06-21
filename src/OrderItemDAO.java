import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderItemDAO {
    private Connection connection;

    public OrderItemDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // Добавление позиции в заказ
    public boolean insert(OrderItem item) throws SQLException {
        String sql = "INSERT INTO orders_products (order_id, product_id, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, item.getOrderId());
            stmt.setInt(2, item.getProductId());
            stmt.setInt(3, item.getQuantity());
            return stmt.executeUpdate() > 0;
        }
    }

    // Получить все позиции заказа
    public List<OrderItem> findByOrder(int orderId) throws SQLException {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT * FROM orders_products WHERE order_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setOrderId(rs.getInt("order_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setQuantity(rs.getInt("quantity"));
                list.add(item);
            }
        }
        return list;
    }

    // Удаление позиции (если нужно)
    public boolean delete(int orderId, int productId) throws SQLException {
        String sql = "DELETE FROM orders_products WHERE order_id = ? AND product_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            stmt.setInt(2, productId);
            return stmt.executeUpdate() > 0;
        }
    }
}