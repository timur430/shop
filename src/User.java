import java.util.List;

public class User {
    private int userId;
    private String email;
    private String passwordHash;
    private String login;
    private List<Role> roles;

    public User() {}

    public User(int userId, String email, String passwordHash, String login) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.login = login;
    }

    // геттеры и сеттеры
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public List<Role> getRoles() { return roles; }
    public void setRoles(List<Role> roles) { this.roles = roles; }
}