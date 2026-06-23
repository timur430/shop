import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class UserController {
    private UserView view;
    private Client currentClient;
    private User currentUser;

    private ProductDAO productDAO;
    private ClientDAO clientDAO;
    private OrderDAO orderDAO;
    private OrderItemDAO orderItemDAO;
    private DiscountDAO discountDAO;
    private UserDAO userDAO;

    private ObservableList<Product> catalogList = FXCollections.observableArrayList();
    private ObservableList<Order> ordersList = FXCollections.observableArrayList();
    private Map<Integer, Integer> cart = new HashMap<>();

    public UserController() {
        try {
            productDAO = new ProductDAO();
            clientDAO = new ClientDAO();
            orderDAO = new OrderDAO();
            orderItemDAO = new OrderItemDAO();
            discountDAO = new DiscountDAO();
            userDAO = new UserDAO();
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось подключиться к БД");
        }
    }

    public void showUserView(Stage primaryStage) {
        currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            try {
                currentClient = clientDAO.findByUserId(currentUser.getUserId());
            } catch (Exception e) {
                AlertUtils.showError("Ошибка", e.getMessage());
            }
        }

        view = new UserView(primaryStage, this);
        view.show();

        // Проверяем, является ли пользователь гостем
        boolean isGuest = currentUser != null && currentUser.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("Гость"));

        // Для гостей скрываем вкладку "Мои данные"
        if (isGuest) {
            view.hideProfileTab();
        }

        refreshCatalog();

        // Для гостей не загружаем историю заказов и профиль
        if (!isGuest) {
            refreshOrderHistory();
            fillProfileFields();
        }
    }

    // ===== ДАННЫЕ ДЛЯ ТАБЛИЦ =====

    public ObservableList<Product> getCatalogList() { return catalogList; }
    public ObservableList<Order> getOrdersList() { return ordersList; }

    public Client getCurrentClient() { return currentClient; }
    public Map<Integer, Integer> getCart() { return cart; }

    public String getCartStatusText() {
        int totalItems = cart.values().stream().mapToInt(Integer::intValue).sum();
        if (cart.isEmpty()) return "Корзина пуста";
        return "Корзина: " + totalItems + " товаров (" + cart.size() + " позиций)";
    }

    public int getCartTotalItems() {
        return cart.values().stream().mapToInt(Integer::intValue).sum();
    }

    // ===== ЗАГРУЗКА ДАННЫХ =====

    public void refreshCatalog() {
        try {
            catalogList.setAll(productDAO.findAll());
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить каталог: " + e.getMessage());
        }
    }

    public void refreshOrderHistory() {
        if (currentClient == null) return;
        try {
            List<Order> orders = orderDAO.findByClient(currentClient.getClientId());

            for (Order order : orders) {
                List<OrderItem> items = orderItemDAO.findByOrder(order.getOrderId());
                StringBuilder productsText = new StringBuilder();
                for (int i = 0; i < items.size(); i++) {
                    OrderItem item = items.get(i);
                    Product product = productDAO.findById(item.getProductId());
                    if (product != null) {
                        if (i > 0) productsText.append(", ");
                        productsText.append(product.getName())
                                .append(" (x")
                                .append(item.getQuantity())
                                .append(")");
                    }
                }
                order.setProducts(productsText.toString());
            }

            ordersList.setAll(orders);
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить историю: " + e.getMessage());
        }
    }

    public void fillProfileFields() {
        if (currentClient != null && view != null) {
            view.setProfileFields(
                    currentClient.getFirstName(),
                    currentClient.getLastName(),
                    currentClient.getMiddleName(),
                    currentClient.getEmail(),
                    currentClient.getPhoneNumber(),
                    currentClient.getAddress()
            );
        }
    }

    // ===== КОРЗИНА =====

    public void addToCart(Product selected, int quantity) {
        if (selected == null) {
            AlertUtils.showError("Ошибка", "Выберите товар.");
            return;
        }

        try {
            if (quantity <= 0) {
                AlertUtils.showError("Ошибка", "Количество должно быть положительным.");
                return;
            }
            if (quantity > selected.getStockQuantity()) {
                AlertUtils.showError("Ошибка", "Недостаточно товара на складе. Доступно: " + selected.getStockQuantity());
                return;
            }
            cart.put(selected.getProductId(), cart.getOrDefault(selected.getProductId(), 0) + quantity);
            view.updateCartStatus(getCartStatusText());
            AlertUtils.showInfo("Корзина", "Товар добавлен в корзину!");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", e.getMessage());
        }
    }

    public void clearCart() {
        if (cart.isEmpty()) {
            AlertUtils.showInfo("Корзина", "Корзина уже пуста.");
            return;
        }
        cart.clear();
        view.updateCartStatus(getCartStatusText());
        AlertUtils.showInfo("Корзина", "Корзина очищена.");
    }

    public void placeOrder() {
        if (cart.isEmpty()) {
            AlertUtils.showError("Ошибка", "Корзина пуста. Добавьте товары.");
            return;
        }
        if (currentClient == null) {
            AlertUtils.showError("Ошибка", "Клиент не найден. Обратитесь к администратору.");
            return;
        }

        try {
            double total = 0;
            List<OrderItem> items = new ArrayList<>();
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                int productId = entry.getKey();
                int qty = entry.getValue();
                Product p = productDAO.findById(productId);
                if (p == null) continue;
                total += p.getPrice() * qty;
                OrderItem item = new OrderItem();
                item.setProductId(productId);
                item.setQuantity(qty);
                items.add(item);
            }

            Integer discountId = null;
            if (total > 5000) {
                if (!"постоянный".equals(currentClient.getStatus())) {
                    currentClient.setStatus("постоянный");
                    clientDAO.update(currentClient);
                }
                List<Discount> discounts = discountDAO.findAll();
                for (Discount d : discounts) {
                    if ("Постоянный клиент 2%".equals(d.getName())) {
                        discountId = d.getDiscountId();
                        break;
                    }
                }
                if (discountId == null) {
                    Discount newDisc = new Discount();
                    newDisc.setName("Постоянный клиент 2%");
                    newDisc.setAmount(2.0);
                    discountDAO.insert(newDisc);
                    discountId = newDisc.getDiscountId();
                }
            }

            Order order = new Order();
            order.setClientId(currentClient.getClientId());
            order.setDiscountId(discountId);
            order.setSaleDate(Date.valueOf(LocalDate.now()));
            order.setDeliveryDate(Date.valueOf(LocalDate.now().plusDays(3)));

            if (orderDAO.insert(order)) {
                for (OrderItem item : items) {
                    item.setOrderId(order.getOrderId());
                    orderItemDAO.insert(item);
                    Product p = productDAO.findById(item.getProductId());
                    if (p != null) {
                        int newStock = p.getStockQuantity() - item.getQuantity();
                        if (newStock < 0) newStock = 0;
                        productDAO.updateStock(p.getProductId(), newStock);
                    }
                }
                cart.clear();
                view.updateCartStatus(getCartStatusText());
                AlertUtils.showInfo("Успех", "Заказ оформлен! Номер: " + order.getOrderId());
                refreshOrderHistory();
                refreshCatalog();
            } else {
                AlertUtils.showError("Ошибка", "Не удалось создать заказ.");
            }

        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Ошибка оформления заказа: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ===== ПРОФИЛЬ (ТОЛЬКО ДЛЯ КЛИЕНТОВ, НЕ ДЛЯ ГОСТЕЙ) =====

    public void updateProfile(String firstName, String lastName, String middleName,
                              String email, String phone, String address) {

        if (currentClient == null) {
            AlertUtils.showError("Ошибка", "Клиент не найден.");
            return;
        }

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
            AlertUtils.showError("Ошибка", "Имя, фамилия и email обязательны.");
            return;
        }

        try {
            // Проверка: email уже используется другим клиентом
            Client clientByEmail = clientDAO.findByEmail(email);
            if (clientByEmail != null && clientByEmail.getClientId() != currentClient.getClientId()) {
                AlertUtils.showError("Ошибка", "Этот email уже используется другим клиентом.");
                return;
            }

            // Проверка: телефон уже используется другим клиентом
            if (!phone.isEmpty()) {
                Client clientByPhone = clientDAO.findByPhone(phone);
                if (clientByPhone != null && clientByPhone.getClientId() != currentClient.getClientId()) {
                    AlertUtils.showError("Ошибка", "Этот номер телефона уже используется другим клиентом.");
                    return;
                }
            }

            currentClient.setFirstName(firstName);
            currentClient.setLastName(lastName);
            currentClient.setMiddleName(middleName);
            currentClient.setEmail(email);
            currentClient.setPhoneNumber(phone);
            currentClient.setAddress(address);
            clientDAO.update(currentClient);

            if (currentUser != null) {
                currentUser.setEmail(email);
                userDAO.update(currentUser);
            }
            AlertUtils.showInfo("Успех", "Данные обновлены.");
        } catch (Exception e) {
            AlertUtils.showError("Ошибка", "Не удалось обновить данные: " + e.getMessage());
        }
    }

    // ===== ВЫХОД =====

    public void logout(Stage stage) {
        SessionManager.setCurrentUser(null);
        LoginController loginController = new LoginController();
        loginController.showLoginView(stage);
    }
}