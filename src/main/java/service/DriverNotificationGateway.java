package service;

public interface DriverNotificationGateway {
    void sendToDriver(int driverId, String message);
}
