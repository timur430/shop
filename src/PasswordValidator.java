public class PasswordValidator {
    private static final String PATTERN =
            "^(?=.*[0-9])(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,}$";

    public static boolean isValid(String password) {
        if (password == null) return false;
        return password.matches(PATTERN);
    }
}