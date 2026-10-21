package service;

public interface RestaurantNotificationGateway {
    void sendToRestaurant(int restaurantId, String message);
}
