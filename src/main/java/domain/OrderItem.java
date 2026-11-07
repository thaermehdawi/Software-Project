package domain;

import java.io.Serializable;

/** A price snapshot for one menu item in an order. */
public final class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final int orderId;
    private final int menuItemId;
    private final int quantity;
    private final double unitPrice;

    public OrderItem(int id, int orderId, int menuItemId, int quantity, double unitPrice) {
        if (id <= 0 || orderId <= 0 || menuItemId <= 0 || quantity <= 0
                || !Double.isFinite(unitPrice) || unitPrice < 0
                || !Double.isFinite(quantity * unitPrice)) {
            throw new IllegalArgumentException("Invalid order item");
        }
        this.id = id;
        this.orderId = orderId;
        this.menuItemId = menuItemId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public int getMenuItemId() { return menuItemId; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getSubtotal() { return quantity * unitPrice; }
}
