package domain;

import java.util.Locale;

public enum OrderStatus {
    PENDING, CONFIRMED, PREPARING, READY, OUT_FOR_DELIVERY, DELIVERED, CANCELLED;

    public boolean canTransitionTo(OrderStatus next) {
        switch (this) {
            case PENDING: return next == CONFIRMED || next == CANCELLED;
            case CONFIRMED: return next == PREPARING;
            case PREPARING: return next == READY;
            case READY: return next == OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY: return next == DELIVERED;
            default: return false;
        }
    }

    public static OrderStatus parse(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Order status cannot be empty");
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT).replace(' ', '_'));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown order status: " + value, exception);
        }
    }
}
