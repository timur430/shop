import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductCategoryDAO {
    private Connection connection;

    public ProductCategoryDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean insert(ProductCategory cat) throws SQLException {
        String sql = "INSERT INTO product_categories (category_name) VALUES (?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, cat.getCategoryName());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) cat.setCategoryId(rs.getInt(1));
                return true;
            }
            return false;
        }
    }

    public boolean update(ProductCategory cat) throws SQLException {
        String sql = "UPDATE product_categories SET category_name = ? WHERE category_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, cat.getCategoryName());
            stmt.setInt(2, cat.getCategoryId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM product_categories WHERE category_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<ProductCategory> findAll() throws SQLException {
        List<ProductCategory> list = new ArrayList<>();
        String sql = "SELECT * FROM product_categories";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ProductCategory c = new ProductCategory();
                c.setCategoryId(rs.getInt("category_id"));
                c.setCategoryName(rs.getString("category_name"));
                list.add(c);
            }
        }
        return list;
    }

    public ProductCategory findById(int id) throws SQLException {
        String sql = "SELECT * FROM product_categories WHERE category_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                ProductCategory c = new ProductCategory();
                c.setCategoryId(rs.getInt("category_id"));
                c.setCategoryName(rs.getString("category_name"));
                return c;
            }
            return null;
        }
    }
}