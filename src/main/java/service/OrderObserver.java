package service;

import domain.Driver;
import domain.Order;
import domain.OrderStatus;

public interface OrderObserver {
    void onStatusChanged(Order order, OrderStatus newStatus);
    void onDriverAssigned(Order order, Driver driver);
}
