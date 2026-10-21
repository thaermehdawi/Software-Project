package app;

import domain.DeliveryAddress;
import domain.Driver;
import domain.DriverType;
import domain.Menu;
import domain.Order;
import domain.OrderRequestItem;
import domain.OrderType;
import domain.Restaurant;
import domain.User;
import java.time.Clock;
import java.util.Arrays;
import service.AuthService;
import service.CustomerNotificationObserver;
import service.MenuService;
import service.NearestDriverStrategy;
import service.OrderService;
import service.RestaurantService;

public class Main {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        User customer = new User(1, "Ahmad", "ahmad@example.com", "demo123", "CUSTOMER");
        auth.register(customer);
        System.out.println("Logged in: " + auth.login("ahmad@example.com", "demo123").getName());

        RestaurantService restaurants = new RestaurantService();
        Restaurant pizzaHouse = new Restaurant(1, "Pizza House", "Nablus", "0599999999", true);
        pizzaHouse.setDeliveryRadiusKm(10);
        pizzaHouse.setMinimumOrderValue(20);
        restaurants.addRestaurant(pizzaHouse);
        restaurants.addRestaurant(new Restaurant(2, "Closed Kitchen", "Nablus", "0591111111", false));

        MenuService menus = new MenuService();
        menus.addMenuItem(new Menu(1, 1, "Pizza", "Cheese Pizza", 30, true));
        menus.addMenuItem(new Menu(2, 1, "Pasta", "Chicken Pasta", 25, true));
        menus.addMenuItem(new Menu(3, 1, "Soup", "Tomato Soup", 10, false));

        System.out.println("Open restaurants:");
        for (Restaurant restaurant : restaurants.getOpenRestaurants()) {
            System.out.println("- " + restaurant.getName());
        }
        System.out.println("Available menu:");
        for (Menu item : menus.getAvailableMenuItems(pizzaHouse.getId())) {
            System.out.println("- " + item.getName() + ": " + item.getPrice() + " NIS");
        }

        OrderService orders = new OrderService(restaurants, menus, Clock.systemDefaultZone());
        orders.addObserver(new CustomerNotificationObserver((customerId, message) ->
                System.out.println("Notification to customer " + customerId + ": " + message)));
        Order order = orders.placeOrder(customer.getId(), pizzaHouse.getId(),
                Arrays.asList(new OrderRequestItem(1, 2), new OrderRequestItem(2, 1)),
                new DeliveryAddress("Nablus", "Main Street 12", 3), OrderType.STANDARD, null);
        System.out.println("Order total: " + order.getTotalPrice() + " NIS");

        Driver driver = new Driver(1, DriverType.MOTORCYCLE, 2, 20, 8, 0);
        orders.assignDriver(order.getId(), Arrays.asList(driver), new NearestDriverStrategy());
        orders.updateOrderStatus(order.getId(), "CONFIRMED");
        orders.updateOrderStatus(order.getId(), "PREPARING");
        orders.updateOrderStatus(order.getId(), "READY");
        orders.updateOrderStatus(order.getId(), "OUT_FOR_DELIVERY");
        System.out.println("Cash payment accepted: "
                + orders.processCashPayment(order.getId(), order.getTotalPrice()));
        orders.updateOrderStatus(order.getId(), "DELIVERED");
    }
}
