package domain;

import java.io.Serializable;
import java.time.LocalDateTime;

/** An order update addressed to one customer. */
public final class CustomerNotification implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int customerId;
    private final String message;
    private final LocalDateTime createdAt;

    public CustomerNotification(int customerId, String message, LocalDateTime createdAt) {
        if (customerId <= 0 || message == null || message.trim().isEmpty() || createdAt == null) {
            throw new IllegalArgumentException("Customer, message and timestamp are required");
        }
        this.customerId = customerId;
        this.message = message;
        this.createdAt = createdAt;
    }

    public int getCustomerId() { return customerId; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
