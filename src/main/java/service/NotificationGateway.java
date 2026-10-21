package service;

public interface NotificationGateway {
    void sendToCustomer(int customerId, String message);
}
