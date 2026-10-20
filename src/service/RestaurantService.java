package service;
import java.util.ArrayList;
import domain.Restaurant;
public class RestaurantService {
    private ArrayList<Restaurant> restaurants;
    public RestaurantService() {
        restaurants = new ArrayList<>();
    }
    public void addRestaurant(Restaurant restaurant) {
        if (restaurant == null) {
            throw new IllegalArgumentException(
                "Restaurant cannot be null"
            );
        }
        restaurants.add(restaurant);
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