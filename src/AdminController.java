import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import java.util.List;

public class AdminController {
    private AdminView view;

    private UserDAO userDAO;
    private ProductDAO productDAO;
    private ProductCategoryDAO categoryDAO;
    private DiscountDAO discountDAO;
    private OrderDAO orderDAO;
    private ClientDAO clientDAO;
    private OrderItemDAO orderItemDAO;

    private ObservableList<User> usersList = FXCollections.observableArrayList();
    private ObservableList<Product> productsList = FXCollections.observableArrayList();
    private ObservableList<ProductCategory> categoriesList = FXCollections.observableArrayList();
    private ObservableList<Discount> discountsList = FXCollections.observableArrayList();
    private ObservableList<Order> ordersList = FXCollections.observableArrayList();
    private ObservableList<Client> clientsList = FXCollections.observableArrayList();

    public AdminController() {
        try {
            userDAO = new UserDAO();
            productDAO = new ProductDAO();
            categoryDAO = new ProductCategoryDAO();
            discountDAO = new DiscountDAO();
            orderDAO = new OrderDAO();
            clientDAO = new ClientDAO();
            orderItemDAO = new OrderItemDAO();
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось подключиться к БД");
        }
    }

    public void showAdminView(Stage primaryStage) {
        view = new AdminView(primaryStage, this);
        view.show();
        refreshAllTables();
    }

    // ===== ДАННЫЕ ДЛЯ ТАБЛИЦ =====

    public ObservableList<User> getUsersList() { return usersList; }
    public ObservableList<Product> getProductsList() { return productsList; }
    public ObservableList<ProductCategory> getCategoriesList() { return categoriesList; }
    public ObservableList<Discount> getDiscountsList() { return discountsList; }
    public ObservableList<Order> getOrdersList() { return ordersList; }
    public ObservableList<Client> getClientsList() { return clientsList; }

    // ===== ОБНОВЛЕНИЕ ТАБЛИЦ =====

    public void refreshAllTables() {
        refreshUsers();
        refreshProducts();
        refreshCategories();
        refreshDiscounts();
        refreshOrders();
        refreshClients();
    }

    public void refreshUsers() {
        try {
            usersList.setAll(userDAO.findAll());
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить пользователей: " + e.getMessage());
        }
    }

    public void refreshProducts() {
        try {
            productsList.setAll(productDAO.findAll());
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить товары: " + e.getMessage());
        }
    }

    public void refreshCategories() {
        try {
            categoriesList.setAll(categoryDAO.findAll());
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить категории: " + e.getMessage());
        }
    }

    public void refreshDiscounts() {
        try {
            discountsList.setAll(discountDAO.findAll());
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить скидки: " + e.getMessage());
        }
    }

    public void refreshOrders() {
        try {
            ordersList.setAll(orderDAO.findAll());
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить заказы: " + e.getMessage());
        }
    }

    public void refreshClients() {
        try {
            clientsList.setAll(clientDAO.findAll());
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить клиентов: " + e.getMessage());
        }
    }

    // ===== УПРАВЛЕНИЕ РОЛЯМИ =====

    public void manageRoles(User selected) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите пользователя.");
            return;
        }

        boolean isGuest = selected.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("Гость"));

        if (isGuest) {
            AlertUtils.showError("Ошибка", "Нельзя изменять роли гостя.");
            return;
        }

        javafx.scene.control.ChoiceDialog<String> dialog =
                new javafx.scene.control.ChoiceDialog<>("Пользователь", "Пользователь", "Администратор");
        dialog.setTitle("Управление ролями");
        dialog.setHeaderText("Пользователь: " + selected.getLogin());
        dialog.setContentText("Выберите роль:");

        dialog.showAndWait().ifPresent(roleName -> {
            try {
                List<Role> currentRoles = selected.getRoles();
                for (Role role : currentRoles) {
                    if (!role.getRoleName().equals("Гость")) {
                        userDAO.removeRole(selected.getUserId(), role.getRoleId());
                    }
                }

                if (roleName.equals("Администратор")) {
                    userDAO.assignRole(selected.getUserId(), 1);
                } else if (roleName.equals("Пользователь")) {
                    userDAO.assignRole(selected.getUserId(), 3);
                }

                refreshUsers();
                AlertUtils.showInfo("Успех", "Роль пользователя " + selected.getLogin() + " изменена на: " + roleName);
            } catch (Exception e) {
                AlertUtils.showError("Ошибка", "Не удалось изменить роль: " + e.getMessage());
            }
        });
    }

    // ===== CRUD ДЛЯ ТОВАРОВ =====

    public void addProduct(String name, String priceStr, String stockStr, String categoryStr) {
        try {
            Product product = new Product();
            product.setName(name);
            product.setPrice(Double.parseDouble(priceStr));
            product.setStockQuantity(Integer.parseInt(stockStr));
            if (!categoryStr.isEmpty()) {
                product.setCategoryId(Integer.parseInt(categoryStr));
            }
            productDAO.insert(product);
            refreshProducts();
            AlertUtils.showInfo("Успех", "Товар добавлен!");
        } catch (NumberFormatException e) {
            AlertUtils.showError("Ошибка", "Цена и количество должны быть числами.");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось добавить товар: " + e.getMessage());
        }
    }

    public void editProduct(Product selected, String name, String priceStr, String stockStr, String categoryStr) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите товар для редактирования.");
            return;
        }
        try {
            selected.setName(name);
            selected.setPrice(Double.parseDouble(priceStr));
            selected.setStockQuantity(Integer.parseInt(stockStr));
            if (!categoryStr.isEmpty()) {
                selected.setCategoryId(Integer.parseInt(categoryStr));
            } else {
                selected.setCategoryId(null);
            }
            productDAO.update(selected);
            refreshProducts();
            AlertUtils.showInfo("Успех", "Товар обновлён!");
        } catch (NumberFormatException e) {
            AlertUtils.showError("Ошибка", "Цена и количество должны быть числами.");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить товар: " + e.getMessage());
        }
    }

    public void deleteProduct(Product selected) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите товар для удаления.");
            return;
        }
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Вы уверены, что хотите удалить товар?");
        alert.setContentText("Товар: " + selected.getName());

        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            try {
                productDAO.delete(selected.getProductId());
                refreshProducts();
                AlertUtils.showInfo("Успех", "Товар удалён.");
            } catch (Exception e) {
                AlertUtils.showError("Ошибка", "Не удалось удалить товар: " + e.getMessage());
            }
        }
    }

    // ===== CRUD ДЛЯ КАТЕГОРИЙ =====

    public void addCategory(String name) {
        if (name.trim().isEmpty()) return;
        try {
            ProductCategory category = new ProductCategory();
            category.setCategoryName(name.trim());
            categoryDAO.insert(category);
            refreshCategories();
            AlertUtils.showInfo("Успех", "Категория добавлена!");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось добавить категорию: " + e.getMessage());
        }
    }

    public void editCategory(ProductCategory selected, String name) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите категорию для редактирования.");
            return;
        }
        try {
            selected.setCategoryName(name.trim());
            categoryDAO.update(selected);
            refreshCategories();
            AlertUtils.showInfo("Успех", "Категория обновлена!");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить категорию: " + e.getMessage());
        }
    }

    public void deleteCategory(ProductCategory selected) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите категорию для удаления.");
            return;
        }
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Вы уверены, что хотите удалить категорию?");
        alert.setContentText("Категория: " + selected.getCategoryName());

        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            try {
                categoryDAO.delete(selected.getCategoryId());
                refreshCategories();
                AlertUtils.showInfo("Успех", "Категория удалена.");
            } catch (Exception e) {
                AlertUtils.showError("Ошибка", "Не удалось удалить категорию: " + e.getMessage());
            }
        }
    }

    // ===== CRUD ДЛЯ СКИДОК =====

    public void addDiscount(String name, String amountStr) {
        try {
            Discount discount = new Discount();
            discount.setName(name);
            discount.setAmount(Double.parseDouble(amountStr));
            discountDAO.insert(discount);
            refreshDiscounts();
            AlertUtils.showInfo("Успех", "Скидка добавлена!");
        } catch (NumberFormatException e) {
            AlertUtils.showError("Ошибка", "Размер скидки должен быть числом.");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось добавить скидку: " + e.getMessage());
        }
    }

    public void editDiscount(Discount selected, String name, String amountStr) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите скидку для редактирования.");
            return;
        }
        try {
            selected.setName(name);
            selected.setAmount(Double.parseDouble(amountStr));
            discountDAO.update(selected);
            refreshDiscounts();
            AlertUtils.showInfo("Успех", "Скидка обновлена!");
        } catch (NumberFormatException e) {
            AlertUtils.showError("Ошибка", "Размер скидки должен быть числом.");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить скидку: " + e.getMessage());
        }
    }

    public void deleteDiscount(Discount selected) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите скидку для удаления.");
            return;
        }
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Вы уверены, что хотите удалить скидку?");
        alert.setContentText("Скидка: " + selected.getName());

        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            try {
                discountDAO.delete(selected.getDiscountId());
                refreshDiscounts();
                AlertUtils.showInfo("Успех", "Скидка удалена.");
            } catch (Exception e) {
                AlertUtils.showError("Ошибка", "Не удалось удалить скидку: " + e.getMessage());
            }
        }
    }

    // ===== УПРАВЛЕНИЕ СТАТУСОМ КЛИЕНТОВ =====

    public void editClientStatus(Client selected, String newStatus) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите клиента для редактирования.");
            return;
        }
        try {
            selected.setStatus(newStatus);
            clientDAO.update(selected);
            refreshClients();
            AlertUtils.showInfo("Успех", "Статус клиента обновлён!");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить статус: " + e.getMessage());
        }
    }

    // ===== ВЫХОД =====

    public void logout(Stage stage) {
        SessionManager.setCurrentUser(null);
        LoginController loginController = new LoginController();
        loginController.showLoginView(stage);
    }
}