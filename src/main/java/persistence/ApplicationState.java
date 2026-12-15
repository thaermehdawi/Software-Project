package persistence;

import domain.Driver;
import domain.CustomerNotification;
import domain.Menu;
import domain.Order;
import domain.Restaurant;
import domain.User;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Serializable snapshot of all application data that must survive a restart. */
public final class ApplicationState implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int formatVersion;
    private final List<User> users;
    private final List<Restaurant> restaurants;
    private final List<Menu> menuItems;
    private final List<Driver> drivers;
    private final List<Order> orders;
    private final List<CustomerNotification> notifications;

    public ApplicationState(List<User> users, List<Restaurant> restaurants,
                            List<Menu> menuItems, List<Driver> drivers,
                            List<Order> orders) {
        this(users, restaurants, menuItems, drivers, orders, new ArrayList<>());
    }

    public ApplicationState(List<User> users, List<Restaurant> restaurants,
                            List<Menu> menuItems, List<Driver> drivers,
                            List<Order> orders, List<CustomerNotification> notifications) {
        this.formatVersion = 1;
        this.users = copy(users);
        this.restaurants = copy(restaurants);
        this.menuItems = copy(menuItems);
        this.drivers = copy(drivers);
        this.orders = copy(orders);
        this.notifications = copy(notifications);
    }

    public int getFormatVersion() { return formatVersion; }
    public List<User> getUsers() { return new ArrayList<>(users); }
    public List<Restaurant> getRestaurants() { return new ArrayList<>(restaurants); }
    public List<Menu> getMenuItems() { return new ArrayList<>(menuItems); }
    public List<Driver> getDrivers() { return new ArrayList<>(drivers); }
    public List<Order> getOrders() { return new ArrayList<>(orders); }
    // Older snapshots do not contain the notifications field.
    public List<CustomerNotification> getNotifications() {
        return notifications == null ? new ArrayList<>() : new ArrayList<>(notifications);
    }

    private static <T> List<T> copy(List<T> values) {
        if (values == null) {
            throw new IllegalArgumentException("Persistent state lists are required");
        }
        return new ArrayList<>(values);
    }
}
