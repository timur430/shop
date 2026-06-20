import java.sql.Date;

public class Order {
    private int orderId;
    private Integer clientId;
    private Integer discountId;
    private Date saleDate;
    private Date deliveryDate;
    private String products;  // Для отображения товаров в таблице "Мои заказы"

    // ===== КОНСТРУКТОРЫ =====

    public Order() {}

    public Order(int orderId, Integer clientId, Integer discountId, Date saleDate, Date deliveryDate) {
        this.orderId = orderId;
        this.clientId = clientId;
        this.discountId = discountId;
        this.saleDate = saleDate;
        this.deliveryDate = deliveryDate;
    }

    // ===== ГЕТТЕРЫ И СЕТТЕРЫ =====

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public Integer getDiscountId() {
        return discountId;
    }

    public void setDiscountId(Integer discountId) {
        this.discountId = discountId;
    }

    public Date getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(Date saleDate) {
        this.saleDate = saleDate;
    }

    public Date getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(Date deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    // ===== НОВОЕ ПОЛЕ ДЛЯ ТОВАРОВ В ЗАКАЗЕ =====

    public String getProducts() {
        return products;
    }

    public void setProducts(String products) {
        this.products = products;
    }

    // ===== МЕТОД ДЛЯ УДОБНОГО ВЫВОДА =====

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", clientId=" + clientId +
                ", discountId=" + discountId +
                ", saleDate=" + saleDate +
                ", deliveryDate=" + deliveryDate +
                ", products='" + products + '\'' +
                '}';
    }
}