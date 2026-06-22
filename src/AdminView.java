import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.util.List;
import java.util.stream.Collectors;

public class AdminView {
    private Stage stage;
    private AdminController controller;

    private TableView<User> userTable;
    private TableView<Product> productTable;
    private TableView<ProductCategory> categoryTable;
    private TableView<Discount> discountTable;
    private TableView<Order> orderTable;
    private TableView<Client> clientTable;

    public AdminView(Stage stage, AdminController controller) {
        this.stage = stage;
        this.controller = controller;
    }

    public void show() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().addAll(
                createUsersTab(),
                createProductsTab(),
                createCategoriesTab(),
                createDiscountsTab(),
                createOrdersTab(),
                createClientsTab()
        );

        Scene scene = new Scene(tabPane, 950, 650);
        stage.setTitle("Панель администратора");
        stage.setScene(scene);
        stage.show();
    }

    // ===== ВКЛАДКА "ПОЛЬЗОВАТЕЛИ" =====

    private Tab createUsersTab() {
        userTable = createUserTable();

        Button manageRolesButton = new Button("Управление ролями");
        manageRolesButton.setPrefHeight(35);
        manageRolesButton.setPrefWidth(200);
        manageRolesButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-font-size: 14px;");
        manageRolesButton.setOnAction(e -> controller.manageRoles(
                userTable.getSelectionModel().getSelectedItem()
        ));

        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10));
        buttons.getChildren().addAll(manageRolesButton);

        VBox content = new VBox(10, userTable, buttons);
        content.setPadding(new Insets(15));
        content.setAlignment(Pos.CENTER);

        return new Tab("Пользователи", content);
    }

    private TableView<User> createUserTable() {
        TableView<User> table = new TableView<>();
        table.setPrefHeight(400);
        table.setItems(controller.getUsersList());

        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("userId"));
        idCol.setPrefWidth(50);

        TableColumn<User, String> loginCol = new TableColumn<>("Логин");
        loginCol.setCellValueFactory(new PropertyValueFactory<>("login"));
        loginCol.setPrefWidth(150);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<User, String> rolesCol = new TableColumn<>("Роли");
        rolesCol.setCellValueFactory(cellData -> {
            User user = cellData.getValue();
            String roleNames = user.getRoles().stream()
                    .map(Role::getRoleName)
                    .collect(Collectors.joining(", "));
            return new javafx.beans.property.SimpleStringProperty(
                    roleNames.isEmpty() ? "Нет роли" : roleNames
            );
        });
        rolesCol.setPrefWidth(200);

        table.getColumns().addAll(idCol, loginCol, emailCol, rolesCol);
        return table;
    }

    // ===== ВКЛАДКА "ТОВАРЫ" =====

    private Tab createProductsTab() {
        productTable = createProductTable();

        Button addButton = new Button("Добавить");
        addButton.setPrefHeight(35);
        addButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        addButton.setOnAction(e -> showAddProductDialog());

        Button editButton = new Button("Редактировать");
        editButton.setPrefHeight(35);
        editButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        editButton.setOnAction(e -> showEditProductDialog());

        Button deleteButton = new Button("Удалить");
        deleteButton.setPrefHeight(35);
        deleteButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> controller.deleteProduct(
                productTable.getSelectionModel().getSelectedItem()
        ));

        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10));
        buttons.getChildren().addAll(addButton, editButton, deleteButton);

        VBox content = new VBox(10, productTable, buttons);
        content.setPadding(new Insets(15));
        content.setAlignment(Pos.CENTER);

        return new Tab("Товары", content);
    }

    private TableView<Product> createProductTable() {
        TableView<Product> table = new TableView<>();
        table.setPrefHeight(400);
        table.setItems(controller.getProductsList());

        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("productId"));
        idCol.setPrefWidth(50);

        TableColumn<Product, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(250);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Цена");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(120);

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Кол-во");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        stockCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, nameCol, priceCol, stockCol);
        return table;
    }

    private void showAddProductDialog() {
        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle("Добавление товара");
        dialog.setHeaderText("Введите данные нового товара");

        ButtonType addButtonType = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("Название");
        TextField priceField = new TextField();
        priceField.setPromptText("Цена");
        TextField stockField = new TextField();
        stockField.setPromptText("Количество на складе");
        TextField categoryField = new TextField();
        categoryField.setPromptText("ID категории (опционально)");

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Цена:"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Кол-во:"), 0, 2);
        grid.add(stockField, 1, 2);
        grid.add(new Label("Категория ID:"), 0, 3);
        grid.add(categoryField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                controller.addProduct(
                        nameField.getText().trim(),
                        priceField.getText().trim(),
                        stockField.getText().trim(),
                        categoryField.getText().trim()
                );
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showEditProductDialog() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите товар для редактирования.");
            return;
        }

        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle("Редактирование товара");
        dialog.setHeaderText("Измените данные товара");

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(selected.getName());
        TextField priceField = new TextField(String.valueOf(selected.getPrice()));
        TextField stockField = new TextField(String.valueOf(selected.getStockQuantity()));
        TextField categoryField = new TextField(
                selected.getCategoryId() != null ? String.valueOf(selected.getCategoryId()) : ""
        );

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Цена:"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Кол-во:"), 0, 2);
        grid.add(stockField, 1, 2);
        grid.add(new Label("Категория ID:"), 0, 3);
        grid.add(categoryField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                controller.editProduct(
                        selected,
                        nameField.getText().trim(),
                        priceField.getText().trim(),
                        stockField.getText().trim(),
                        categoryField.getText().trim()
                );
            }
            return null;
        });

        dialog.showAndWait();
    }

    // ===== ВКЛАДКА "КАТЕГОРИИ" =====

    private Tab createCategoriesTab() {
        categoryTable = createCategoryTable();

        Button addButton = new Button("Добавить");
        addButton.setPrefHeight(35);
        addButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        addButton.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Добавление категории");
            dialog.setHeaderText("Введите название новой категории");
            dialog.setContentText("Название:");
            dialog.showAndWait().ifPresent(name -> controller.addCategory(name));
        });

        Button editButton = new Button("Редактировать");
        editButton.setPrefHeight(35);
        editButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        editButton.setOnAction(e -> {
            ProductCategory selected = categoryTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtils.showError("Ошибка", "Выберите категорию для редактирования.");
                return;
            }
            TextInputDialog dialog = new TextInputDialog(selected.getCategoryName());
            dialog.setTitle("Редактирование категории");
            dialog.setHeaderText("Измените название категории");
            dialog.setContentText("Название:");
            dialog.showAndWait().ifPresent(name -> controller.editCategory(selected, name));
        });

        Button deleteButton = new Button("Удалить");
        deleteButton.setPrefHeight(35);
        deleteButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> controller.deleteCategory(
                categoryTable.getSelectionModel().getSelectedItem()
        ));

        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10));
        buttons.getChildren().addAll(addButton, editButton, deleteButton);

        VBox content = new VBox(10, categoryTable, buttons);
        content.setPadding(new Insets(15));
        content.setAlignment(Pos.CENTER);

        return new Tab("Категории", content);
    }

    private TableView<ProductCategory> createCategoryTable() {
        TableView<ProductCategory> table = new TableView<>();
        table.setPrefHeight(400);
        table.setItems(controller.getCategoriesList());

        TableColumn<ProductCategory, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("categoryId"));
        idCol.setPrefWidth(50);

        TableColumn<ProductCategory, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        nameCol.setPrefWidth(350);

        table.getColumns().addAll(idCol, nameCol);
        return table;
    }

    // ===== ВКЛАДКА "СКИДКИ" =====

    private Tab createDiscountsTab() {
        discountTable = createDiscountTable();

        Button addButton = new Button("Добавить");
        addButton.setPrefHeight(35);
        addButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        addButton.setOnAction(e -> showAddDiscountDialog());

        Button editButton = new Button("Редактировать");
        editButton.setPrefHeight(35);
        editButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        editButton.setOnAction(e -> showEditDiscountDialog());

        Button deleteButton = new Button("Удалить");
        deleteButton.setPrefHeight(35);
        deleteButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> controller.deleteDiscount(
                discountTable.getSelectionModel().getSelectedItem()
        ));

        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10));
        buttons.getChildren().addAll(addButton, editButton, deleteButton);

        VBox content = new VBox(10, discountTable, buttons);
        content.setPadding(new Insets(15));
        content.setAlignment(Pos.CENTER);

        return new Tab("Скидки", content);
    }

    private TableView<Discount> createDiscountTable() {
        TableView<Discount> table = new TableView<>();
        table.setPrefHeight(400);
        table.setItems(controller.getDiscountsList());

        TableColumn<Discount, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("discountId"));
        idCol.setPrefWidth(50);

        TableColumn<Discount, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(250);

        TableColumn<Discount, Double> amountCol = new TableColumn<>("Размер, %");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, nameCol, amountCol);
        return table;
    }

    private void showAddDiscountDialog() {
        Dialog<Discount> dialog = new Dialog<>();
        dialog.setTitle("Добавление скидки");
        dialog.setHeaderText("Введите данные новой скидки");

        ButtonType addButtonType = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("Название");
        TextField amountField = new TextField();
        amountField.setPromptText("Размер скидки в %");

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Размер (%):"), 0, 1);
        grid.add(amountField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                controller.addDiscount(
                        nameField.getText().trim(),
                        amountField.getText().trim()
                );
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showEditDiscountDialog() {
        Discount selected = discountTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите скидку для редактирования.");
            return;
        }

        Dialog<Discount> dialog = new Dialog<>();
        dialog.setTitle("Редактирование скидки");
        dialog.setHeaderText("Измените данные скидки");

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(selected.getName());
        TextField amountField = new TextField(String.valueOf(selected.getAmount()));

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Размер (%):"), 0, 1);
        grid.add(amountField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                controller.editDiscount(
                        selected,
                        nameField.getText().trim(),
                        amountField.getText().trim()
                );
            }
            return null;
        });

        dialog.showAndWait();
    }

    // ===== ВКЛАДКА "ЗАКАЗЫ" =====

    private Tab createOrdersTab() {
        orderTable = createOrderTable();

        VBox content = new VBox(10, orderTable);
        content.setPadding(new Insets(15));
        content.setAlignment(Pos.CENTER);

        return new Tab("Заказы", content);
    }

    private TableView<Order> createOrderTable() {
        TableView<Order> table = new TableView<>();
        table.setPrefHeight(400);
        table.setItems(controller.getOrdersList());

        TableColumn<Order, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        idCol.setPrefWidth(60);

        TableColumn<Order, Integer> clientCol = new TableColumn<>("Клиент");
        clientCol.setCellValueFactory(new PropertyValueFactory<>("clientId"));
        clientCol.setPrefWidth(80);

        TableColumn<Order, Date> saleCol = new TableColumn<>("Дата продажи");
        saleCol.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        saleCol.setPrefWidth(120);

        TableColumn<Order, Date> deliveryCol = new TableColumn<>("Дата доставки");
        deliveryCol.setCellValueFactory(new PropertyValueFactory<>("deliveryDate"));
        deliveryCol.setPrefWidth(120);

        TableColumn<Order, String> discountCol = new TableColumn<>("Скидка");
        discountCol.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            if (order.getDiscountId() == null) {
                return new javafx.beans.property.SimpleStringProperty("Нет");
            }
            try {
                Discount discount = new DiscountDAO().findById(order.getDiscountId());
                return new javafx.beans.property.SimpleStringProperty(
                        discount != null ? discount.getName() : "Неизвестно"
                );
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty("Ошибка");
            }
        });
        discountCol.setPrefWidth(150);

        TableColumn<Order, String> productsCol = new TableColumn<>("Товары");
        productsCol.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            try {
                List<OrderItem> items = new OrderItemDAO().findByOrder(order.getOrderId());
                StringBuilder productsText = new StringBuilder();
                for (int i = 0; i < items.size(); i++) {
                    OrderItem item = items.get(i);
                    Product product = new ProductDAO().findById(item.getProductId());
                    if (product != null) {
                        if (i > 0) productsText.append(", ");
                        productsText.append(product.getName())
                                .append(" (x")
                                .append(item.getQuantity())
                                .append(")");
                    }
                }
                return new javafx.beans.property.SimpleStringProperty(
                        productsText.toString()
                );
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty("Ошибка загрузки");
            }
        });
        productsCol.setPrefWidth(400);

        table.getColumns().addAll(idCol, clientCol, saleCol, deliveryCol, discountCol, productsCol);
        return table;
    }

    // ===== ВКЛАДКА "КЛИЕНТЫ" =====

    private Tab createClientsTab() {
        clientTable = createClientTable();

        Button editButton = new Button("Редактировать статус");
        editButton.setPrefHeight(35);
        editButton.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        editButton.setOnAction(e -> {
            Client selected = clientTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                AlertUtils.showError("Ошибка", "Выберите клиента для редактирования.");
                return;
            }
            ChoiceDialog<String> dialog = new ChoiceDialog<>(
                    selected.getStatus(),
                    "постоянный",
                    "непостоянный"
            );
            dialog.setTitle("Редактирование статуса клиента");
            dialog.setHeaderText("Клиент: " + selected.getLastName() + " " + selected.getFirstName());
            dialog.setContentText("Выберите новый статус:");
            dialog.showAndWait().ifPresent(newStatus ->
                    controller.editClientStatus(selected, newStatus)
            );
        });

        HBox buttons = new HBox(15);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10));
        buttons.getChildren().addAll(editButton);

        VBox content = new VBox(10, clientTable, buttons);
        content.setPadding(new Insets(15));
        content.setAlignment(Pos.CENTER);

        return new Tab("Клиенты", content);
    }

    private TableView<Client> createClientTable() {
        TableView<Client> table = new TableView<>();
        table.setPrefHeight(400);
        table.setItems(controller.getClientsList());

        TableColumn<Client, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("clientId"));
        idCol.setPrefWidth(50);

        TableColumn<Client, String> lastNameCol = new TableColumn<>("Фамилия");
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        lastNameCol.setPrefWidth(120);

        TableColumn<Client, String> firstNameCol = new TableColumn<>("Имя");
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        firstNameCol.setPrefWidth(120);

        TableColumn<Client, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(180);

        TableColumn<Client, String> phoneCol = new TableColumn<>("Телефон");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        phoneCol.setPrefWidth(120);

        TableColumn<Client, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, lastNameCol, firstNameCol, emailCol, phoneCol, statusCol);
        return table;
    }
}