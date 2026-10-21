package domain;

public final class OrderRequestItem {
    private final int menuItemId;
    private final int quantity;

    public OrderRequestItem(int menuItemId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.menuItemId = menuItemId;
        this.quantity = quantity;
    }

    public int getMenuItemId() { return menuItemId; }
    public int getQuantity() { return quantity; }
}
