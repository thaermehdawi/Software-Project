package service;

import domain.Driver;
import domain.Order;
import domain.OrderStatus;

public class CustomerNotificationObserver implements OrderObserver {
    private final NotificationGateway gateway;

    public CustomerNotificationObserver(NotificationGateway gateway) {
        if (gateway == null) {
            throw new IllegalArgumentException("Notification gateway is required");
        }
        this.gateway = gateway;
    }

    @Override
    public void onStatusChanged(Order order, OrderStatus status) {
        gateway.sendToCustomer(order.getCustomerId(),
                "Order " + order.getId() + " is " + status.name().replace('_', ' '));
    }

    @Override
    public void onDriverAssigned(Order order, Driver driver) {
        gateway.sendToCustomer(order.getCustomerId(),
                "Driver " + driver.getId() + " assigned to order " + order.getId());
    }
}
