package domain;

public class OrderItem {

    private int id;
    private int orderId;
    private int menuItemId;
    private int quantity;
    private double unitPrice;

    public OrderItem(int id, int orderId, int menuItemId,
                     int quantity, double unitPrice) {

        this.setId(id);
        this.setOrderId(orderId);
        this.setMenuItemId(menuItemId);
        this.setQuantity(quantity);
        this.setUnitPrice(unitPrice);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(int menuItemId) {
        this.menuItemId = menuItemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero"
            );
        }

        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {

        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException(
                "Unit price must be a valid non-negative number"
            );
        }

        this.unitPrice = unitPrice;
    }

    public double getSubtotal() {
        return quantity * unitPrice;
    }
}