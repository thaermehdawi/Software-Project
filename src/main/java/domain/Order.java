package domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final int customerId;
    private final int restaurantId;
    private final OrderType type;
    private final DeliveryAddress deliveryAddress;
    private final LocalDateTime scheduledFor;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status;
    private double subtotal;
    private double deliveryFee;
    private double totalPrice;
    private boolean quoted;
    private Driver assignedDriver;
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    public Order(int id, int customerId, int restaurantId, String status) {
        this(id, customerId, restaurantId, OrderType.STANDARD, null, null);
        this.status = OrderStatus.parse(status);
    }

    public Order(int id, int customerId, int restaurantId, OrderType type,
                 DeliveryAddress deliveryAddress, LocalDateTime scheduledFor) {
        if (id <= 0 || customerId <= 0 || restaurantId <= 0 || type == null) {
            throw new IllegalArgumentException("Order requires positive IDs and a type");
        }
        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.type = type;
        this.deliveryAddress = deliveryAddress;
        this.scheduledFor = scheduledFor;
        this.status = OrderStatus.PENDING;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public int getRestaurantId() { return restaurantId; }
    public OrderType getType() { return type; }
    public DeliveryAddress getDeliveryAddress() { return deliveryAddress; }
    public LocalDateTime getScheduledFor() { return scheduledFor; }
    public String getStatus() { return status.name(); }
    public OrderStatus getOrderStatus() { return status; }
    public double getSubtotal() { return subtotal; }
    public double getDeliveryFee() { return deliveryFee; }
    public double getTotalPrice() { return totalPrice; }
    public ArrayList<OrderItem> getItems() { return new ArrayList<>(items); }
    public Driver getAssignedDriver() { return assignedDriver; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }

    public void recordPayment(boolean accepted) {
        if (status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED
                || paymentStatus == PaymentStatus.PAID) {
            throw new IllegalStateException("Payment cannot be changed for this order");
        }
        paymentStatus = accepted ? PaymentStatus.PAID : PaymentStatus.REJECTED;
    }

    public void assignDriver(Driver driver) {
        if (driver == null || assignedDriver != null || status == OrderStatus.CANCELLED
                || status == OrderStatus.DELIVERED || status == OrderStatus.OUT_FOR_DELIVERY
                || !driver.isEligible(this)) {
            throw new IllegalStateException("Driver cannot be assigned to this order");
        }
        driver.markBusy();
        assignedDriver = driver;
    }

    public void addItem(OrderItem item) {
        if (item == null || item.getOrderId() != id) {
            throw new IllegalArgumentException("Item must belong to this order");
        }
        if (status != OrderStatus.PENDING || quoted) {
            throw new IllegalStateException("Placed orders cannot be changed");
        }
        items.add(item);
        calculateTotal();
    }

    private void calculateTotal() {
        if (quoted) {
            throw new IllegalStateException("Placed orders cannot be repriced");
        }
        subtotal = 0;
        for (OrderItem item : items) {
            subtotal += item.getSubtotal();
        }
        if (!Double.isFinite(subtotal)) {
            throw new IllegalArgumentException("Order total is too large");
        }
        totalPrice = round(subtotal);
    }

    public void setPriceQuote(double pricedFood, double deliveryFee) {
        if (quoted || status != OrderStatus.PENDING
                || !Double.isFinite(pricedFood) || pricedFood < 0
                || !Double.isFinite(deliveryFee) || deliveryFee < 0
                || !Double.isFinite(pricedFood + deliveryFee)) {
            throw new IllegalArgumentException("Invalid order price quote");
        }
        this.deliveryFee = round(deliveryFee);
        this.totalPrice = round(pricedFood + this.deliveryFee);
        this.quoted = true;
    }

    public void setStatus(String status) {
        transitionTo(OrderStatus.parse(status));
    }

    public void transitionTo(OrderStatus next) {
        if (next == null || !status.canTransitionTo(next)) {
            throw new IllegalStateException("Cannot change order from " + status + " to " + next);
        }
        status = next;
        if ((next == OrderStatus.CANCELLED || next == OrderStatus.DELIVERED)
                && assignedDriver != null) {
            assignedDriver.release();
        }
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
