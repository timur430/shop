import javafx.stage.Stage;

public class LoginController {
    private LoginView view;
    private UserDAO userDAO;

    public LoginController() {
        try {
            userDAO = new UserDAO();
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось подключиться к БД");
        }
    }

    public void showLoginView(Stage primaryStage) {
        view = new LoginView(primaryStage, this);
        view.show();
    }

    // ===== ОБРАБОТЧИКИ СОБЫТИЙ =====

    public void handleLogin(String login, String password) {
        if (login.isEmpty() || password.isEmpty()) {
            view.showError("Заполните все поля");
            return;
        }

        try {
            User user = userDAO.findByLogin(login);
            if (user != null && userDAO.checkPassword(login, password)) {
                SessionManager.setCurrentUser(user);
                openMainWindow(user);
            } else {
                view.showError("Неверный логин или пароль");
            }
        } catch (Exception e) {
            view.showError("Ошибка: " + e.getMessage());
        }
    }

    public void openRegister() {
        RegisterController registerController = new RegisterController();
        registerController.showRegisterView(view.getStage());
    }

    private void openMainWindow(User user) {
        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("Администратор"));

        if (isAdmin) {
            AdminController adminController = new AdminController();
            adminController.showAdminView(view.getStage());
        } else {
            UserController userController = new UserController();
            userController.showUserView(view.getStage());
        }
    }
}