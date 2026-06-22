import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class LoginView {
    private Stage stage;
    private LoginController controller;

    private TextField loginField;
    private TextField passwordField;
    private Label statusLabel;

    public LoginView(Stage stage, LoginController controller) {
        this.stage = stage;
        this.controller = controller;
    }

    public void show() {
        Label titleLabel = new Label("Интернет-магазин");
        titleLabel.setFont(new Font("System Bold", 28));

        Label subtitleLabel = new Label("Авторизация");
        subtitleLabel.setFont(new Font(18));

        loginField = new TextField();
        loginField.setPromptText("Логин");
        loginField.setPrefWidth(280);
        loginField.setPrefHeight(40);

        passwordField = new TextField();
        passwordField.setPromptText("Пароль");
        passwordField.setPrefWidth(280);
        passwordField.setPrefHeight(40);

        Button loginButton = new Button("Войти");
        loginButton.setPrefWidth(280);
        loginButton.setPrefHeight(40);
        loginButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        loginButton.setOnAction(e -> controller.handleLogin(
                loginField.getText().trim(),
                passwordField.getText().trim()
        ));

        Button registerButton = new Button("Регистрация");
        registerButton.setPrefWidth(280);
        registerButton.setPrefHeight(40);
        registerButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        registerButton.setOnAction(e -> controller.openRegister());

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: red;");

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f4f8;");
        root.getChildren().addAll(titleLabel, subtitleLabel, loginField, passwordField,
                loginButton, registerButton, statusLabel);

        Scene scene = new Scene(root, 400, 450);
        stage.setTitle("Авторизация");
        stage.setScene(scene);
        stage.show();
    }

    public Stage getStage() {
        return stage;
    }

    public void showError(String message) {
        statusLabel.setText(message);
    }
}