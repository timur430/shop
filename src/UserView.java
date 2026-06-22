import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.Date;
import java.util.Optional;

public class UserView {
    private Stage stage;
    private UserController controller;

    private TabPane tabPane;
    private Tab catalogTab;
    private Tab ordersTab;
    private Tab profileTab;

    private TableView<Product> catalogTable;
    private TableView<Order> orderHistoryTable;
    private Label cartStatusLabel;

    private TextField firstNameField;
    private TextField lastNameField;
    private TextField middleNameField;
    private TextField emailField;
    private TextField phoneField;
    private TextField addressField;

    public UserView(Stage stage, UserController controller) {
        this.stage = stage;
        this.controller = controller;
    }

    public void show() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        catalogTab = createCatalogTab();
        ordersTab = createOrdersTab();
        profileTab = createProfileTab();

        tabPane.getTabs().addAll(catalogTab, ordersTab, profileTab);

        Scene scene = new Scene(tabPane, 950, 650);
        stage.setTitle("Интернет-магазин");
        stage.setScene(scene);
        stage.show();
    }

    // ===== МЕТОД ДЛЯ СКРЫТИЯ ВКЛАДКИ "МОИ ДАННЫЕ" (ДЛЯ ГОСТЕЙ) =====

    public void hideProfileTab() {
        tabPane.getTabs().remove(profileTab);
    }

    // ===== ВКЛАДКА КАТАЛОГА =====

    private Tab createCatalogTab() {
        catalogTable = createCatalogTable();
        catalogTable.setItems(controller.getCatalogList());

        Button addToCartButton = new Button("Добавить в корзину");
        addToCartButton.setPrefHeight(40);
        addToCartButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-font-size: 14px;");
        addToCartButton.setOnAction(e -> {
            Product selected = catalogTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtils.showError("Ошибка", "Выберите товар.");
                return;
            }

            TextInputDialog dialog = new TextInputDialog("1");
            dialog.setTitle("Добавление в корзину");
            dialog.setHeaderText("Введите количество для \"" + selected.getName() + "\"");
            dialog.setContentText("Количество:");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                try {
                    int qty = Integer.parseInt(result.get());
                    controller.addToCart(selected, qty);
                } catch (NumberFormatException ex) {
                    AlertUtils.showError("Ошибка", "Введите целое число.");
                }
            }
        });

        Button placeOrderButton = new Button("Оформить заказ");
        placeOrderButton.setPrefHeight(40);
        placeOrderButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        placeOrderButton.setOnAction(e -> controller.placeOrder());

        Button clearCartButton = new Button("Очистить корзину");
        clearCartButton.setPrefHeight(40);
        clearCartButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        clearCartButton.setOnAction(e -> controller.clearCart());

        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10));
        buttons.getChildren().addAll(addToCartButton, placeOrderButton, clearCartButton);

        cartStatusLabel = new Label(controller.getCartStatusText());
        cartStatusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666;");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(catalogTable, buttons, cartStatusLabel);

        return new Tab("Каталог товаров", content);
    }

    private TableView<Product> createCatalogTable() {
        TableView<Product> table = new TableView<>();
        table.setPrefHeight(400);

        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("productId"));
        idCol.setPrefWidth(80);

        TableColumn<Product, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(300);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Цена, руб");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(150);

        TableColumn<Product, Integer> stockCol = new TableColumn<>("На складе");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        stockCol.setPrefWidth(150);

        table.getColumns().addAll(idCol, nameCol, priceCol, stockCol);
        return table;
    }

    // ===== ВКЛАДКА ЗАКАЗОВ =====

    private Tab createOrdersTab() {
        orderHistoryTable = createOrderHistoryTable();
        orderHistoryTable.setItems(controller.getOrdersList());

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(orderHistoryTable);

        return new Tab("Мои заказы", content);
    }

    private TableView<Order> createOrderHistoryTable() {
        TableView<Order> table = new TableView<>();
        table.setPrefHeight(400);

        TableColumn<Order, Integer> idCol = new TableColumn<>("Номер заказа");
        idCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        idCol.setPrefWidth(100);

        TableColumn<Order, Date> saleCol = new TableColumn<>("Дата продажи");
        saleCol.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        saleCol.setPrefWidth(150);

        TableColumn<Order, Date> deliveryCol = new TableColumn<>("Дата доставки");
        deliveryCol.setCellValueFactory(new PropertyValueFactory<>("deliveryDate"));
        deliveryCol.setPrefWidth(150);

        TableColumn<Order, String> productsCol = new TableColumn<>("Товары");
        productsCol.setCellValueFactory(new PropertyValueFactory<>("products"));
        productsCol.setPrefWidth(450);

        table.getColumns().addAll(idCol, saleCol, deliveryCol, productsCol);
        return table;
    }

    // ===== ВКЛАДКА ПРОФИЛЯ (ТОЛЬКО ДЛЯ КЛИЕНТОВ) =====

    private Tab createProfileTab() {
        firstNameField = new TextField();
        firstNameField.setPrefWidth(250);

        lastNameField = new TextField();
        lastNameField.setPrefWidth(250);

        middleNameField = new TextField();
        middleNameField.setPrefWidth(250);

        emailField = new TextField();
        emailField.setPrefWidth(250);

        phoneField = new TextField();
        phoneField.setPrefWidth(250);

        addressField = new TextField();
        addressField.setPrefWidth(250);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);

        int row = 0;
        grid.add(new Label("Фамилия:"), 0, row);
        grid.add(lastNameField, 1, row++);
        grid.add(new Label("Имя:"), 0, row);
        grid.add(firstNameField, 1, row++);
        grid.add(new Label("Отчество:"), 0, row);
        grid.add(middleNameField, 1, row++);
        grid.add(new Label("Email:"), 0, row);
        grid.add(emailField, 1, row++);
        grid.add(new Label("Телефон:"), 0, row);
        grid.add(phoneField, 1, row++);
        grid.add(new Label("Адрес:"), 0, row);
        grid.add(addressField, 1, row++);

        Button updateButton = new Button("Сохранить изменения");
        updateButton.setPrefWidth(200);
        updateButton.setPrefHeight(40);
        updateButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-font-size: 14px;");
        updateButton.setOnAction(e -> controller.updateProfile(
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                middleNameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                addressField.getText().trim()
        ));

        // ===== УБРАНА ФУНКЦИЯ СМЕНЫ ПАРОЛЯ =====

        Button logoutButton = new Button("Выйти из системы");
        logoutButton.setPrefWidth(200);
        logoutButton.setPrefHeight(45);
        logoutButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        logoutButton.setOnAction(e -> controller.logout(stage));

        VBox content = new VBox(15);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(
                new Label("Редактирование профиля"),
                grid,
                updateButton,
                new Separator(),
                logoutButton
        );

        return new Tab("Мои данные", content);
    }

    // ===== МЕТОДЫ ДЛЯ ОБНОВЛЕНИЯ ИЗ КОНТРОЛЛЕРА =====

    public void updateCartStatus(String statusText) {
        cartStatusLabel.setText(statusText);
    }

    public void setProfileFields(String firstName, String lastName, String middleName,
                                 String email, String phone, String address) {
        firstNameField.setText(firstName);
        lastNameField.setText(lastName);
        middleNameField.setText(middleName);
        emailField.setText(email);
        phoneField.setText(phone);
        addressField.setText(address);
    }
}