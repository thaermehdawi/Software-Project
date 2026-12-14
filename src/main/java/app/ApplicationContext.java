package app;

import domain.Driver;
import domain.DriverType;
import domain.Menu;
import domain.Order;
import domain.Restaurant;
import domain.User;
import persistence.ApplicationState;
import persistence.FilePersistence;
import service.AuthService;
import service.MenuService;
import service.OrderService;
import service.RestaurantService;

import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

/** Shared application services and file-backed state for console and JavaFX clients. */
public final class ApplicationContext {
    private final AuthService auth = new AuthService();
    private final RestaurantService restaurants = new RestaurantService();
    private final MenuService menus = new MenuService();
    private final OrderService orders;
    private final List<Driver> drivers = new ArrayList<>();
    private final FilePersistence persistence;

    public ApplicationContext(Path dataFile, Clock clock) {
        orders = new OrderService(restaurants, menus, clock);
        persistence = new FilePersistence(dataFile);
        if (persistence.exists()) {
            restore(persistence.load());
        } else {
            seed();
            save();
        }
    }

    public AuthService auth() {
        return auth;
    }

    public RestaurantService restaurants() {
        return restaurants;
    }

    public MenuService menus() {
        return menus;
    }

    public OrderService orders() {
        return orders;
    }

    public List<Driver> drivers() {
        return drivers;
    }

    public void save() {
        persistence.save(new ApplicationState(
                auth.getAllUsers(),
                restaurants.getAllRestaurants(),
                menus.getAllMenuItems(),
                drivers,
                orders.getAllOrders()));
    }

    private void seed() {
        auth.register(new User(
                1, "Ahmad", "ahmad@example.com", "demo123", "CUSTOMER"));
        auth.register(new User(
                2, "Manager", "manager@example.com", "manager123", "MANAGER"));
        Restaurant pizza = new Restaurant(1, "Pizza House", "Nablus", "0599999999", true);
        pizza.setDeliveryRadiusKm(10);
        pizza.setMinimumOrderValue(20);
        restaurants.addRestaurant(pizza);
        restaurants.addRestaurant(new Restaurant(
                2, "Closed Kitchen", "Nablus", "0591111111", false));
        menus.addMenuItem(new Menu(1, 1, "Pizza", "Cheese pizza", 30, true));
        menus.addMenuItem(new Menu(2, 1, "Pasta", "Chicken pasta", 25, true));
        menus.addMenuItem(new Menu(3, 1, "Soup", "Tomato soup", 10, false));
        drivers.add(new Driver(1, DriverType.MOTORCYCLE, 2, 20, 8, 0));
        drivers.add(new Driver(2, DriverType.CAR, 4, 15, 20, 0));
        drivers.add(new Driver(3, DriverType.BICYCLE, 1, 30, 4, 0));
        drivers.add(new Driver(4, DriverType.ELECTRIC_VEHICLE, 3, 18, 12, 30));
    }

    private void restore(ApplicationState state) {
        for (User user : state.getUsers()) {
            auth.register(user);
        }
        for (Restaurant restaurant : state.getRestaurants()) {
            restaurants.addRestaurant(restaurant);
        }
        for (Menu menu : state.getMenuItems()) {
            menus.addMenuItem(menu);
        }
        drivers.addAll(state.getDrivers());
        for (Order order : state.getOrders()) {
            orders.addOrder(order);
        }
    }
}
