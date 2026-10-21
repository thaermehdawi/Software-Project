package service;

import domain.OrderType;

public class DistanceDeliveryFeeStrategy implements DeliveryFeeStrategy {
    @Override
    public double fee(double distanceKm, OrderType type) {
        if (!Double.isFinite(distanceKm) || distanceKm < 0 || type == null) {
            throw new IllegalArgumentException("Invalid delivery fee inputs");
        }
        return 5 + 2 * distanceKm + (type == OrderType.EXPRESS ? 10 : 0);
    }
}
