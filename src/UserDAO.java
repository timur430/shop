import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private Connection connection;

    public UserDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // ===== ХЕШИРОВАНИЕ ПАРОЛЯ (SHA-256) =====
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ===== РЕГИСТРАЦИЯ =====
    public boolean register(User user, String plainPassword) throws SQLException {
        String hash = hashPassword(plainPassword);
        String sql = "INSERT INTO users (email, password_hash, login) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getEmail());
            stmt.setString(2, hash);
            stmt.setString(3, user.getLogin());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setUserId(rs.getInt(1));
                }
                assignRole(user.getUserId(), 3);
                return true;
            }
            return false;
        }
    }

    public void assignRole(int userId, int roleId) throws SQLException {
        String sql = "INSERT INTO users_roles (user_id, role_id) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, roleId);
            stmt.executeUpdate();
        }
    }

    public void removeRole(int userId, int roleId) throws SQLException {
        String sql = "DELETE FROM users_roles WHERE user_id = ? AND role_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, roleId);
            stmt.executeUpdate();
        }
    }

    // ===== ПОИСК ПОЛЬЗОВАТЕЛЯ =====
    public User findByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM users WHERE login = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, login);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = mapRow(rs);
                user.setRoles(getRolesForUser(user.getUserId()));
                return user;
            }
            return null;
        }
    }

    // ===== НОВЫЙ МЕТОД: Поиск пользователя по email =====
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = mapRow(rs);
                user.setRoles(getRolesForUser(user.getUserId()));
                return user;
            }
            return null;
        }
    }

    public List<Role> getRolesForUser(int userId) throws SQLException {
        List<Role> roles = new ArrayList<>();
        String sql = "SELECT r.* FROM roles r JOIN users_roles ur ON r.role_id = ur.role_id WHERE ur.user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Role role = new Role();
                role.setRoleId(rs.getInt("role_id"));
                role.setRoleName(rs.getString("role_name"));
                roles.add(role);
            }
        }
        return roles;
    }

    // ===== ПРОВЕРКА ПАРОЛЯ =====
    public boolean checkPassword(String login, String plainPassword) throws SQLException {
        User user = findByLogin(login);
        if (user == null) {
            System.out.println("Пользователь не найден: " + login);
            return false;
        }

        String storedHash = user.getPasswordHash();
        String computedHash = hashPassword(plainPassword);

        return storedHash.equals(computedHash);
    }

    // ===== ОБНОВЛЕНИЕ ДАННЫХ =====
    public boolean update(User user) throws SQLException {
        String sql = "UPDATE users SET email = ?, login = ? WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getLogin());
            stmt.setInt(3, user.getUserId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean changePassword(int userId, String newPlainPassword) throws SQLException {
        String hash = hashPassword(newPlainPassword);
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, hash);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    // ===== ВСЕ ПОЛЬЗОВАТЕЛИ =====
    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User user = mapRow(rs);
                user.setRoles(getRolesForUser(user.getUserId()));
                list.add(user);
            }
        }
        return list;
    }

    public boolean delete(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setLogin(rs.getString("login"));
        return user;
    }
}