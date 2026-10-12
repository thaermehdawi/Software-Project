package domain;

import java.util.ArrayList;

public class Order {

    private int id;
    private int customerId;
    private int restaurantId;
    private double totalPrice;
    private String status;

    private ArrayList<OrderItem> items;

    public Order(int id, int customerId, int restaurantId,
                 String status) {

        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.status = status;

        this.totalPrice = 0;
        this.items = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ArrayList<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public void addItem(OrderItem item) {

        if (item == null) {
            throw new IllegalArgumentException(
                "Order item cannot be null"
            );
        }

        if (item.getOrderId() != this.id) {
            throw new IllegalArgumentException(
                "Item belongs to a different order"
            );
        }

        items.add(item);

        calculateTotal();
    }

    public void calculateTotal() {

        totalPrice = 0;

        for (OrderItem item : items) {
            totalPrice += item.getSubtotal();
        }
    }
}