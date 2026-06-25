public class SessionManager {
    private static User currentUser;

    public static User getCurrentUser() { return currentUser; }
    public static void setCurrentUser(User user) { currentUser = user; }

    public static boolean hasRole(String roleName) {
        if (currentUser == null) return false;
        return currentUser.getRoles().stream().anyMatch(r -> r.getRoleName().equals(roleName));
    }
}