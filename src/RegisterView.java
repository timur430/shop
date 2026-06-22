import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class RegisterView {
    private Stage stage;
    private RegisterController controller;

    private TextField loginField;
    private TextField emailField;
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField middleNameField;
    private TextField phoneField;
    private TextField addressField;
    private TextField passwordField;
    private TextField confirmPasswordField;
    private Label statusLabel;

    public RegisterView(Stage stage, RegisterController controller) {
        this.stage = stage;
        this.controller = controller;
    }

    public void show() {
        Label titleLabel = new Label("Регистрация");
        titleLabel.setFont(new Font("System Bold", 22));

        loginField = createTextField("Логин*");
        emailField = createTextField("Email*");
        passwordField = createTextField("Пароль*");
        confirmPasswordField = createTextField("Подтверждение пароля*");
        lastNameField = createTextField("Фамилия*");
        firstNameField = createTextField("Имя*");
        middleNameField = createTextField("Отчество");
        phoneField = createTextField("Телефон");
        addressField = createTextField("Адрес");

        Label hintLabel = new Label(
                "Пароль: мин. 8 символов, цифра, ЗАГЛАВНАЯ буква, спецсимвол (!@#$%^&*()_+)"
        );
        hintLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button registerButton = new Button("Зарегистрироваться");
        registerButton.setPrefWidth(200);
        registerButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-font-size: 14px;");
        registerButton.setOnAction(e -> controller.handleRegister(
                loginField.getText().trim(),
                emailField.getText().trim(),
                passwordField.getText().trim(),
                confirmPasswordField.getText().trim(),
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                middleNameField.getText().trim(),
                phoneField.getText().trim(),
                addressField.getText().trim()
        ));

        Button backButton = new Button("Назад");
        backButton.setPrefWidth(120);
        backButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        backButton.setOnAction(e -> controller.goBack());

        HBox buttonBox = new HBox(20, backButton, registerButton);
        buttonBox.setAlignment(Pos.CENTER);

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: red; -fx-font-size: 13px;");

        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f0f4f8;");
        root.getChildren().addAll(
                titleLabel,
                loginField,
                emailField,
                passwordField,
                confirmPasswordField,
                hintLabel,
                lastNameField,
                firstNameField,
                middleNameField,
                phoneField,
                addressField,
                buttonBox,
                statusLabel
        );

        Scene scene = new Scene(root, 380, 680);
        stage.setTitle("Регистрация");
        stage.setScene(scene);
        stage.show();
    }

    private TextField createTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefWidth(300);
        field.setPrefHeight(35);
        return field;
    }

    public Stage getStage() {
        return stage;
    }

    public void showError(String message) {
        statusLabel.setText(message);
    }
}