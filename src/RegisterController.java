import javafx.stage.Stage;

public class RegisterController {
    private RegisterView view;
    private UserDAO userDAO;
    private ClientDAO clientDAO;

    public RegisterController() {
        try {
            userDAO = new UserDAO();
            clientDAO = new ClientDAO();
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось подключиться к БД");
        }
    }

    public void showRegisterView(Stage primaryStage) {
        view = new RegisterView(primaryStage, this);
        view.show();
    }

    // ===== ОБРАБОТЧИК РЕГИСТРАЦИИ =====

    public void handleRegister(String login, String email, String password, String confirm,
                               String firstName, String lastName, String middleName,
                               String phone, String address) {

        // Проверка обязательных полей
        if (login.isEmpty() || email.isEmpty() || password.isEmpty() ||
                confirm.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            view.showError("Заполните все обязательные поля (*)");
            return;
        }

        // Проверка пароля
        if (!password.equals(confirm)) {
            view.showError("Пароли не совпадают");
            return;
        }

        if (!PasswordValidator.isValid(password)) {
            view.showError("Пароль должен содержать: мин. 8 символов, цифру, ЗАГЛАВНУЮ букву, спецсимвол");
            return;
        }

        try {
            // Проверка: логин уже существует
            if (userDAO.findByLogin(login) != null) {
                view.showError("Пользователь с таким логином уже существует");
                return;
            }

            // Проверка: email уже существует в users
            User userByEmail = userDAO.findByEmail(email);
            if (userByEmail != null) {
                view.showError("Пользователь с таким email уже существует");
                return;
            }

            // Проверка: email уже существует в clients
            Client clientByEmail = clientDAO.findByEmail(email);
            if (clientByEmail != null) {
                view.showError("Клиент с таким email уже существует");
                return;
            }

            // Проверка: телефон уже существует
            if (!phone.isEmpty()) {
                Client clientByPhone = clientDAO.findByPhone(phone);
                if (clientByPhone != null) {
                    view.showError("Клиент с таким номером телефона уже существует");
                    return;
                }
            }

            // Регистрация
            User user = new User();
            user.setLogin(login);
            user.setEmail(email);

            if (userDAO.register(user, password)) {
                Client client = new Client();
                client.setUserId(user.getUserId());
                client.setFirstName(firstName);
                client.setLastName(lastName);
                client.setMiddleName(middleName.isEmpty() ? null : middleName);
                client.setEmail(email);
                client.setPhoneNumber(phone.isEmpty() ? null : phone);
                client.setStatus("непостоянный");
                client.setAddress(address.isEmpty() ? null : address);
                clientDAO.insert(client);

                AlertUtils.showInfo("Успех", "Регистрация прошла успешно! Теперь вы можете войти.");
                goBack();
            } else {
                view.showError("Не удалось зарегистрировать пользователя");
            }

        } catch (Exception e) {
            view.showError("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void goBack() {
        LoginController loginController = new LoginController();
        loginController.showLoginView(view.getStage());
    }
}