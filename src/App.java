import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Проверяем подключение к БД
        try {
            DatabaseConnection.getInstance();
            System.out.println("База данных подключена");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка БД", "Не удалось подключиться к базе данных:\n" + e.getMessage());
            return;
        }

        // Создаём контроллер и показываем View
        LoginController controller = new LoginController();
        controller.showLoginView(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}