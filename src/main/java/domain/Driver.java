package domain;

import java.io.Serializable;

public class Driver implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final DriverType type;
    private final double distanceToRestaurantKm;
    private final int estimatedDeliveryMinutes;
    private final int capacityItems;
    private double remainingRangeKm;
    private boolean available = true;

    public Driver(int id, DriverType type, double distanceToRestaurantKm,
                  int estimatedDeliveryMinutes, int capacityItems, double remainingRangeKm) {
        if (id <= 0 || type == null || !Double.isFinite(distanceToRestaurantKm)
                || distanceToRestaurantKm < 0 || estimatedDeliveryMinutes < 0
                || capacityItems <= 0 || !Double.isFinite(remainingRangeKm)
                || remainingRangeKm < 0) {
            throw new IllegalArgumentException("Invalid driver details");
        }
        this.id = id;
        this.type = type;
        this.distanceToRestaurantKm = distanceToRestaurantKm;
        this.estimatedDeliveryMinutes = estimatedDeliveryMinutes;
        this.capacityItems = capacityItems;
        this.remainingRangeKm = remainingRangeKm;
    }

    public int getId() { return id; }
    public DriverType getType() { return type; }
    public double getDistanceToRestaurantKm() { return distanceToRestaurantKm; }
    public int getEstimatedDeliveryMinutes() { return estimatedDeliveryMinutes; }
    public boolean isAvailable() { return available; }
    public double getRemainingRangeKm() { return remainingRangeKm; }

    public boolean isEligible(Order order) {
        if (!available || order == null || order.getDeliveryAddress() == null) {
            return false;
        }
        double deliveryKm = order.getDeliveryAddress().getDistanceKm();
        long quantity = 0;
        for (OrderItem item : order.getItems()) {
            quantity += item.getQuantity();
        }
        return deliveryKm <= type.getMaximumDistanceKm()
                && quantity <= Math.min(capacityItems, type.getMaximumItems())
                && (type != DriverType.ELECTRIC_VEHICLE
                    || remainingRangeKm >= distanceToRestaurantKm + deliveryKm);
    }

    public void markBusy() {
        if (!available) {
            throw new IllegalStateException("Driver is already busy");
        }
        available = false;
    }

    public void release() { available = true; }
}
