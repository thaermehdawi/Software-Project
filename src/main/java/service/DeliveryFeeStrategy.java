package service;

import domain.OrderType;

public interface DeliveryFeeStrategy {
    double fee(double distanceKm, OrderType type);
}
