package app;

import domain.DeliveryAddress;
import domain.CustomerNotification;
import domain.Driver;
import domain.DriverType;
import domain.Menu;
import domain.Order;
import domain.OrderRequestItem;
import domain.OrderType;
import domain.Restaurant;
import domain.User;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import service.AuthService;
import service.CustomerNotificationObserver;
import service.DriverSelectionStrategy;
import service.FastestDriverStrategy;
import service.MenuService;
import service.NearestDriverStrategy;
import service.OrderService;
import service.RestaurantService;
import persistence.ApplicationState;
import persistence.FilePersistence;

/** A small interactive console for trying the food delivery workflow. */
public final class ConsoleApplication {
    private final Scanner input;
    private final PrintStream output;
    private final AuthService auth = new AuthService();
    private final RestaurantService restaurants = new RestaurantService();
    private final MenuService menus = new MenuService();
    private final OrderService orders;
    private final List<Driver> drivers = new ArrayList<>();
    private final List<CustomerNotification> notifications = new ArrayList<>();
    private final FilePersistence persistence;

    public ConsoleApplication(InputStream input, PrintStream output, Clock clock) {
        this(input, output, clock, null);
    }

    public ConsoleApplication(InputStream input, PrintStream output, Clock clock, Path dataFile) {
        if (input == null || output == null || clock == null) {
            throw new IllegalArgumentException("Console input, output, and clock are required");
        }
        this.input = new Scanner(input, "UTF-8");
        this.output = output;
        this.orders = new OrderService(restaurants, menus, clock);
        this.persistence = dataFile == null ? null : new FilePersistence(dataFile);
        if (persistence != null && persistence.exists()) {
            restore(persistence.load());
        } else {
            seedData();
            save();
        }
        orders.addObserver(new CustomerNotificationObserver((customerId, message) -> {
            notifications.add(new CustomerNotification(customerId, message, LocalDateTime.now(clock)));
            output.println("Notification for customer " + customerId + ": " + message);
        }));
    }

    public void run() {
        output.println("Smart Food Delivery Management System");
        output.println("Customer: ahmad@example.com / demo123");
        output.println("Manager: manager@example.com / manager123");
        try {
            while (true) {
                output.println("\n1) Log in  0) Exit");
                String choice = ask("Choose: ");
                if ("0".equals(choice)) {
                    break;
                }
                if (!"1".equals(choice)) {
                    output.println("Unknown option.");
                    continue;
                }
                try {
                    User user = auth.login(ask("Email: "), ask("Password: "));
                    output.println("Welcome, " + user.getName() + ".");
                    boolean exit = "CUSTOMER".equals(user.getRole())
                            ? customerMenu(user) : managerMenu();
                    if (exit) {
                        break;
                    }
                } catch (IllegalArgumentException exception) {
                    output.println("Error: " + exception.getMessage());
                }
            }
        } catch (EndOfInputException ignored) {
            // Closing the input stream ends the console session.
        }
        output.println("Goodbye.");
    }

    private boolean customerMenu(User customer) {
        while (true) {
            output.println("\nCustomer menu");
            output.println("1) Restaurants  2) Menu  3) Place order  4) My orders");
            output.println("5) Cancel order  6) Pay cash  7) Log out  0) Exit");
            String choice = ask("Choose: ");
            if ("0".equals(choice)) return true;
            if ("7".equals(choice)) return false;
            try {
                switch (choice) {
                    case "1": showRestaurants(); break;
                    case "2": showMenu(readInt("Restaurant ID: ")); break;
                    case "3": placeOrder(customer); break;
                    case "4": showOrders(orders.getOrdersByCustomer(customer.getId())); break;
                    case "5": cancelOrder(customer); break;
                    case "6": payCash(customer); break;
                    default: output.println("Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                output.println("Error: " + exception.getMessage());
            }
        }
    }

    private boolean managerMenu() {
        while (true) {
            output.println("\nManager menu");
            output.println("1) Orders  2) Drivers  3) Assign driver  4) Update status");
            output.println("5) Restaurants  6) Log out  0) Exit");
            String choice = ask("Choose: ");
            if ("0".equals(choice)) return true;
            if ("6".equals(choice)) return false;
            try {
                switch (choice) {
                    case "1": showOrders(orders.getAllOrders()); break;
                    case "2": showDrivers(); break;
                    case "3": assignDriver(); break;
                    case "4": updateStatus(); break;
                    case "5": showRestaurants(); break;
                    default: output.println("Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                output.println("Error: " + exception.getMessage());
            }
        }
    }

    private void showRestaurants() {
        output.println("Open restaurants:");
        for (Restaurant restaurant : restaurants.getOpenRestaurants()) {
            output.printf(Locale.ROOT, "%d) %s (%s) - minimum %.2f NIS, radius %.1f km%n",
                    restaurant.getId(), restaurant.getName(), restaurant.getAddress(),
                    restaurant.getMinimumOrderValue(), restaurant.getDeliveryRadiusKm());
        }
    }

    private void showMenu(int restaurantId) {
        Restaurant restaurant = restaurants.getRestaurant(restaurantId);
        if (!restaurant.isOpen()) {
            throw new IllegalArgumentException("Restaurant is closed");
        }
        output.println("Available menu for " + restaurant.getName() + ":");
        for (Menu item : menus.getAvailableMenuItems(restaurantId)) {
            output.printf(Locale.ROOT, "%d) %s - %.2f NIS%n",
                    item.getId(), item.getName(), item.getPrice());
        }
    }

    private void placeOrder(User customer) {
        showRestaurants();
        int restaurantId = readInt("Restaurant ID: ");
        showMenu(restaurantId);
        output.println("Order type: 1) Standard  2) Express  3) Scheduled");
        String choice = ask("Choose type: ");
        OrderType type;
        switch (choice) {
            case "1": type = OrderType.STANDARD; break;
            case "2": type = OrderType.EXPRESS; break;
            case "3": type = OrderType.SCHEDULED; break;
            default: throw new IllegalArgumentException("Unknown order type");
        }
        LocalDateTime scheduledFor = null;
        if (type == OrderType.SCHEDULED) {
            try {
                scheduledFor = LocalDateTime.parse(ask("Delivery time (YYYY-MM-DDTHH:MM): "));
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException("Use YYYY-MM-DDTHH:MM for the delivery time");
            }
        }
        String city = ask("Delivery city: ");
        String street = ask("Street and building: ");
        double distanceKm = readDouble("Distance from restaurant (km): ");
        List<OrderRequestItem> items = new ArrayList<>();
        while (true) {
            int itemId = readInt("Menu item ID (0 to finish): ");
            if (itemId == 0) break;
            items.add(new OrderRequestItem(itemId, readInt("Quantity: ")));
        }
        Order order = orders.placeOrder(customer.getId(), restaurantId, items,
                new DeliveryAddress(city, street, distanceKm), type, scheduledFor);
        save();
        output.println("Order placed:");
        showOrder(order);
    }

    private void showOrders(List<Order> list) {
        if (list.isEmpty()) {
            output.println("No orders yet.");
            return;
        }
        for (Order order : list) showOrder(order);
    }

    private void showOrder(Order order) {
        String driver = order.getAssignedDriver() == null ? "none"
                : String.valueOf(order.getAssignedDriver().getId());
        output.printf(Locale.ROOT,
                "Order %d | customer %d | %s | %s | total %.2f NIS (delivery %.2f) | payment %s | driver %s%n",
                order.getId(), order.getCustomerId(), order.getType(), order.getOrderStatus(),
                order.getTotalPrice(), order.getDeliveryFee(), order.getPaymentStatus(), driver);
    }

    private void cancelOrder(User customer) {
        int orderId = readInt("Order ID to cancel: ");
        ownOrder(customer, orderId);
        orders.cancelOrder(orderId);
        save();
        output.println("Order cancelled.");
    }

    private void payCash(User customer) {
        int orderId = readInt("Order ID to pay: ");
        Order order = ownOrder(customer, orderId);
        output.printf(Locale.ROOT, "Amount due: %.2f NIS%n", order.getTotalPrice());
        boolean accepted = orders.processCashPayment(orderId, readDouble("Cash amount: "));
        save();
        output.println(accepted ? "Payment accepted." : "Payment rejected.");
    }

    private Order ownOrder(User customer, int orderId) {
        Order order = orders.getOrder(orderId);
        if (order.getCustomerId() != customer.getId()) {
            throw new IllegalArgumentException("Order does not belong to this customer");
        }
        return order;
    }

    private void showDrivers() {
        output.println("Drivers:");
        for (Driver driver : drivers) {
            output.printf(Locale.ROOT, "%d) %s | %s | %.1f km away | ETA %d minutes%n",
                    driver.getId(), driver.getType(),
                    driver.isAvailable() ? "available" : "busy",
                    driver.getDistanceToRestaurantKm(), driver.getEstimatedDeliveryMinutes());
        }
    }

    private void assignDriver() {
        int orderId = readInt("Order ID: ");
        showDrivers();
        String choice = ask("Selection: 1) Nearest  2) Fastest: ");
        DriverSelectionStrategy strategy;
        if ("1".equals(choice)) {
            strategy = new NearestDriverStrategy();
        } else if ("2".equals(choice)) {
            strategy = new FastestDriverStrategy();
        } else {
            throw new IllegalArgumentException("Unknown driver strategy");
        }
        Driver selected = orders.assignDriver(orderId, drivers, strategy);
        save();
        output.println("Assigned driver " + selected.getId() + ".");
    }

    private void updateStatus() {
        int orderId = readInt("Order ID: ");
        output.println("Current status: " + orders.getOrder(orderId).getOrderStatus());
        String status = ask("New status (Confirmed, Preparing, Ready, Out for Delivery, Delivered): ");
        orders.updateOrderStatus(orderId, status);
        save();
        output.println("Status updated.");
    }

    private String ask(String prompt) {
        output.print(prompt);
        output.flush();
        if (!input.hasNextLine()) throw new EndOfInputException();
        return input.nextLine().trim();
    }

    private int readInt(String prompt) {
        try {
            return Integer.parseInt(ask(prompt));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a whole number");
        }
    }

    private double readDouble(String prompt) {
        try {
            return Double.parseDouble(ask(prompt));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a number");
        }
    }

    private void seedData() {
        auth.register(new User(1, "Ahmad", "ahmad@example.com", "demo123", "CUSTOMER"));
        auth.register(new User(2, "Manager", "manager@example.com", "manager123", "MANAGER"));

        Restaurant pizzaHouse = new Restaurant(1, "Pizza House", "Nablus", "0599999999", true);
        pizzaHouse.setDeliveryRadiusKm(10);
        pizzaHouse.setMinimumOrderValue(20);
        restaurants.addRestaurant(pizzaHouse);
        restaurants.addRestaurant(new Restaurant(2, "Closed Kitchen", "Nablus", "0591111111", false));
        menus.addMenuItem(new Menu(1, 1, "Pizza", "Cheese pizza", 30, true));
        menus.addMenuItem(new Menu(2, 1, "Pasta", "Chicken pasta", 25, true));
        menus.addMenuItem(new Menu(3, 1, "Soup", "Tomato soup", 10, false));

        drivers.add(new Driver(1, DriverType.MOTORCYCLE, 2, 20, 8, 0));
        drivers.add(new Driver(2, DriverType.CAR, 4, 15, 20, 0));
        drivers.add(new Driver(3, DriverType.BICYCLE, 1, 30, 4, 0));
        drivers.add(new Driver(4, DriverType.ELECTRIC_VEHICLE, 3, 18, 12, 30));
    }

    private void restore(ApplicationState state) {
        notifications.addAll(state.getNotifications());
        for (User user : state.getUsers()) auth.register(user);
        for (Restaurant restaurant : state.getRestaurants()) restaurants.addRestaurant(restaurant);
        for (Menu item : state.getMenuItems()) menus.addMenuItem(item);
        drivers.addAll(state.getDrivers());
        for (Order order : state.getOrders()) orders.addOrder(order);
    }

    private void save() {
        if (persistence == null) return;
        persistence.save(new ApplicationState(auth.getAllUsers(), restaurants.getAllRestaurants(),
                menus.getAllMenuItems(), drivers, orders.getAllOrders(), notifications));
    }

    private static final class EndOfInputException extends RuntimeException { }
}
