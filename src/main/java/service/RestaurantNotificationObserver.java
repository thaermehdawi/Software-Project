package service;

import domain.Driver;
import domain.Order;
import domain.OrderStatus;

public class RestaurantNotificationObserver implements OrderObserver {
    private final RestaurantNotificationGateway gateway;

    public RestaurantNotificationObserver(RestaurantNotificationGateway gateway) {
        if (gateway == null) throw new IllegalArgumentException("Notification gateway is required");
        this.gateway = gateway;
    }

    @Override
    public void onStatusChanged(Order order, OrderStatus status) {
        gateway.sendToRestaurant(order.getRestaurantId(),
                "Order " + order.getId() + " is " + status.name().replace('_', ' '));
    }

    @Override
    public void onDriverAssigned(Order order, Driver driver) {
        gateway.sendToRestaurant(order.getRestaurantId(),
                "Driver " + driver.getId() + " assigned to order " + order.getId());
    }
}
