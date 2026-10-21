package service;
import java.util.ArrayList;
import domain.Restaurant;
public class RestaurantService {
    private final ArrayList<Restaurant> restaurants;
    public RestaurantService() {
        restaurants = new ArrayList<>();
    }
    public void addRestaurant(Restaurant restaurant) {
        if (restaurant == null) {
            throw new IllegalArgumentException(
                "Restaurant cannot be null"
            );
        }
        for (Restaurant existing : restaurants) {
            if (existing.getId() == restaurant.getId()) {
                throw new IllegalArgumentException("Restaurant ID already exists");
            }
        }
        restaurants.add(restaurant);
    }
    public Restaurant getRestaurant(int id) {
        for (Restaurant restaurant : restaurants) {
            if (restaurant.getId() == id) {
                return restaurant;
            }
        }
        throw new IllegalArgumentException("Restaurant not found");
    }
    public ArrayList<Restaurant> getAllRestaurants() {
        return new ArrayList<>(restaurants);
    }
    public ArrayList<Restaurant> getOpenRestaurants() {
        ArrayList<Restaurant> openRestaurants = new ArrayList<>();
        for (Restaurant restaurant : restaurants) {
            if (restaurant.isOpen()) {
                openRestaurants.add(restaurant);
            }
        }
        return openRestaurants;
    }
}
