package service;

import domain.Driver;
import domain.Order;
import domain.OrderStatus;

public class DriverNotificationObserver implements OrderObserver {
    private final DriverNotificationGateway gateway;

    public DriverNotificationObserver(DriverNotificationGateway gateway) {
        if (gateway == null) throw new IllegalArgumentException("Notification gateway is required");
        this.gateway = gateway;
    }

    @Override
    public void onStatusChanged(Order order, OrderStatus status) {
        Driver driver = order.getAssignedDriver();
        if (driver != null) {
            gateway.sendToDriver(driver.getId(),
                    "Order " + order.getId() + " is " + status.name().replace('_', ' '));
        }
    }

    @Override
    public void onDriverAssigned(Order order, Driver driver) {
        gateway.sendToDriver(driver.getId(), "Assigned to order " + order.getId());
    }
}
