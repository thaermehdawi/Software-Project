package service;
import java.util.ArrayList;
import domain.Restaurant;
import persistence.InMemoryRepository;
public class RestaurantService {
    private final InMemoryRepository<Restaurant> restaurants;
    public RestaurantService() {
        restaurants = new InMemoryRepository<>();
    }
    public void addRestaurant(Restaurant restaurant) {
        if (restaurant == null) {
            throw new IllegalArgumentException(
                "Restaurant cannot be null"
            );
        }
        restaurants.add(restaurant.getId(), restaurant);
    }
    public Restaurant getRestaurant(int id) {
        return restaurants.get(id);
    }
    public ArrayList<Restaurant> getAllRestaurants() {
        return new ArrayList<>(restaurants.all());
    }
    public ArrayList<Restaurant> getOpenRestaurants() {
        ArrayList<Restaurant> openRestaurants = new ArrayList<>();
        for (Restaurant restaurant : restaurants.all()) {
            if (restaurant.isOpen()) {
                openRestaurants.add(restaurant);
            }
        }
        return openRestaurants;
    }
}
