import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    private Connection connection;

    public ClientDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean insert(Client client) throws SQLException {
        String sql = "INSERT INTO clients (user_id, first_name, last_name, middle_name, email, phone_number, status, address) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setObject(1, client.getUserId(), java.sql.Types.INTEGER);
            stmt.setString(2, client.getFirstName());
            stmt.setString(3, client.getLastName());
            stmt.setString(4, client.getMiddleName());
            stmt.setString(5, client.getEmail());
            stmt.setString(6, client.getPhoneNumber());
            stmt.setString(7, client.getStatus());
            stmt.setString(8, client.getAddress());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    client.setClientId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(Client client) throws SQLException {
        String sql = "UPDATE clients SET first_name=?, last_name=?, middle_name=?, email=?, phone_number=?, status=?, address=? " +
                "WHERE client_id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, client.getFirstName());
            stmt.setString(2, client.getLastName());
            stmt.setString(3, client.getMiddleName());
            stmt.setString(4, client.getEmail());
            stmt.setString(5, client.getPhoneNumber());
            stmt.setString(6, client.getStatus());
            stmt.setString(7, client.getAddress());
            stmt.setInt(8, client.getClientId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int clientId) throws SQLException {
        String sql = "DELETE FROM clients WHERE client_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            return stmt.executeUpdate() > 0;
        }
    }

    public Client findById(int clientId) throws SQLException {
        String sql = "SELECT * FROM clients WHERE client_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        }
    }

    public Client findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM clients WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        }
    }

    // ===== НОВЫЙ МЕТОД: Поиск клиента по телефону =====
    public Client findByPhone(String phone) throws SQLException {
        String sql = "SELECT * FROM clients WHERE phone_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, phone);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        }
    }

    // ===== НОВЫЙ МЕТОД: Поиск клиента по email =====
    public Client findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM clients WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        }
    }

    public List<Client> findAll() throws SQLException {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ===== ИСПРАВЛЕННЫЙ МЕТОД updateStatus =====
    public void updateStatus(int clientId, String status) throws SQLException {
        String sql = "UPDATE clients SET status = ? WHERE client_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, clientId);
            stmt.executeUpdate();
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setClientId(rs.getInt("client_id"));
        int uid = rs.getInt("user_id");
        c.setUserId(rs.wasNull() ? null : uid);
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setMiddleName(rs.getString("middle_name"));
        c.setEmail(rs.getString("email"));
        c.setPhoneNumber(rs.getString("phone_number"));
        c.setStatus(rs.getString("status"));
        c.setAddress(rs.getString("address"));
        return c;
    }
}