package service;

import domain.DeliveryAddress;
import domain.Driver;
import domain.DriverType;
import domain.Menu;
import domain.Order;
import domain.OrderRequestItem;
import domain.OrderType;
import domain.Restaurant;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeliveryAssignmentTest {
    private OrderService orders;
    private Order order;

    @BeforeEach
    void setUp() {
        RestaurantService restaurants = new RestaurantService();
        restaurants.addRestaurant(new Restaurant(1, "Pizza", "Nablus", "123", true));
        MenuService menu = new MenuService();
        menu.addMenuItem(new Menu(1, 1, "Pizza", "Cheese", 30, true));
        orders = new OrderService(restaurants, menu, Clock.systemUTC());
        order = orders.placeOrder(4, 1, Arrays.asList(new OrderRequestItem(1, 2)),
                new DeliveryAddress("Nablus", "Main 1", 6), OrderType.STANDARD, null);
    }

    @Test
    void nearestAndFastestStrategiesChooseDifferentEligibleDrivers() {
        Driver nearest = new Driver(1, DriverType.MOTORCYCLE, 1, 30, 8, 0);
        Driver fastest = new Driver(2, DriverType.MOTORCYCLE, 3, 15, 8, 0);
        Driver bicycle = new Driver(3, DriverType.BICYCLE, 0.1, 5, 4, 0);
        List<Driver> drivers = Arrays.asList(nearest, fastest, bicycle);

        assertSame(nearest, orders.assignDriver(order.getId(), drivers, new NearestDriverStrategy()));
        assertFalse(nearest.isAvailable());
        assertSame(nearest, order.getAssignedDriver());

        Order second = orders.placeOrder(4, 1, Arrays.asList(new OrderRequestItem(1, 2)),
                new DeliveryAddress("Nablus", "Main 1", 6), OrderType.STANDARD, null);
        assertSame(fastest, orders.assignDriver(second.getId(), drivers, new FastestDriverStrategy()));
        assertThrows(IllegalStateException.class,
                () -> orders.assignDriver(second.getId(), drivers, new FastestDriverStrategy()));
        assertThrows(IllegalStateException.class,
                () -> orders.assignDriver(order.getId(), Arrays.asList(bicycle), new NearestDriverStrategy()));
    }

    @Test
    void electricVehicleRequiresRangeAndCarSupportsLargerOrders() {
        Driver lowBattery = new Driver(1, DriverType.ELECTRIC_VEHICLE, 2, 10, 12, 7);
        Driver charged = new Driver(2, DriverType.ELECTRIC_VEHICLE, 2, 20, 12, 8);
        assertFalse(lowBattery.isEligible(order));
        assertTrue(charged.isEligible(order));

        RestaurantService restaurants = new RestaurantService();
        restaurants.addRestaurant(new Restaurant(1, "Pizza", "Nablus", "123", true));
        MenuService menu = new MenuService();
        menu.addMenuItem(new Menu(1, 1, "Pizza", "Cheese", 30, true));
        Order large = new OrderService(restaurants, menu, Clock.systemUTC()).placeOrder(4, 1,
                Arrays.asList(new OrderRequestItem(1, 10)),
                new DeliveryAddress("Nablus", "Main 1", 6), OrderType.STANDARD, null);
        assertFalse(new Driver(3, DriverType.MOTORCYCLE, 1, 10, 20, 0).isEligible(large));
        assertTrue(new Driver(4, DriverType.CAR, 1, 10, 20, 0).isEligible(large));
    }

    @Test
    void observersReceiveAssignmentAndEveryStatusChange() {
        List<String> messages = new ArrayList<>();
        orders.addObserver(new CustomerNotificationObserver((id, message) -> {
            assertEquals(4, id);
            messages.add(message);
        }));
        Driver driver = new Driver(1, DriverType.CAR, 1, 15, 20, 0);
        orders.assignDriver(order.getId(), Arrays.asList(driver), new NearestDriverStrategy());
        for (String status : Arrays.asList("CONFIRMED", "PREPARING", "READY",
                "OUT_FOR_DELIVERY", "DELIVERED")) {
            orders.updateOrderStatus(order.getId(), status);
        }
        assertEquals(6, messages.size());
        assertTrue(messages.get(0).contains("assigned"));
        assertTrue(messages.get(4).contains("OUT FOR DELIVERY"));
        assertTrue(messages.get(5).contains("DELIVERED"));
        assertTrue(driver.isAvailable());
    }

    @Test
    void restaurantAndDriverObserversReceiveRelevantEvents() {
        List<String> restaurantMessages = new ArrayList<>();
        List<String> driverMessages = new ArrayList<>();
        orders.addObserver(new RestaurantNotificationObserver((id, message) -> {
            assertEquals(1, id);
            restaurantMessages.add(message);
        }));
        orders.addObserver(new DriverNotificationObserver((id, message) -> {
            assertEquals(3, id);
            driverMessages.add(message);
        }));
        Driver driver = new Driver(3, DriverType.CAR, 1, 15, 20, 0);
        orders.assignDriver(order.getId(), Arrays.asList(driver), new NearestDriverStrategy());
        orders.updateOrderStatus(order.getId(), "CONFIRMED");
        assertEquals(2, restaurantMessages.size());
        assertEquals(2, driverMessages.size());
        assertTrue(driverMessages.get(0).contains("Assigned"));
    }

    @Test
    void cancellingAnAssignedPendingOrderReleasesItsDriver() {
        Driver driver = new Driver(1, DriverType.CAR, 1, 15, 20, 0);
        orders.assignDriver(order.getId(), Arrays.asList(driver), new NearestDriverStrategy());
        assertFalse(driver.isAvailable());

        assertTrue(orders.cancelOrder(order.getId()));
        assertTrue(driver.isAvailable());
        assertThrows(IllegalStateException.class,
                () -> orders.assignDriver(order.getId(), Arrays.asList(driver),
                        new NearestDriverStrategy()));
    }

    @Test
    void customStrategyCannotAssignBusyOrIneligibleDriver() {
        Driver busy = new Driver(1, DriverType.CAR, 1, 15, 20, 0);
        busy.markBusy();
        Driver bicycle = new Driver(2, DriverType.BICYCLE, 1, 10, 4, 0);
        Driver outsider = new Driver(3, DriverType.CAR, 1, 10, 20, 0);
        List<Driver> candidates = Arrays.asList(busy, bicycle);

        for (Driver selected : Arrays.asList(busy, bicycle, outsider)) {
            DriverSelectionStrategy invalidStrategy = new DriverSelectionStrategy() {
                @Override
                public java.util.Comparator<Driver> ranking() {
                    return java.util.Comparator.comparingInt(Driver::getId);
                }

                @Override
                public Driver select(List<Driver> ignored, Order ignoredOrder) {
                    return selected;
                }
            };
            assertThrows(IllegalStateException.class,
                    () -> orders.assignDriver(order.getId(), candidates, invalidStrategy));
            assertNull(order.getAssignedDriver());
        }
        assertTrue(outsider.isAvailable());
    }

    @Test
    void veryLargeQuantitiesDoNotOverflowDriverCapacityCheck() {
        RestaurantService restaurants = new RestaurantService();
        restaurants.addRestaurant(new Restaurant(1, "Pizza", "Nablus", "123", true));
        MenuService menu = new MenuService();
        menu.addMenuItem(new Menu(1, 1, "Free sample", "Sample", 0, true));
        Order largeOrder = new OrderService(restaurants, menu, Clock.systemUTC()).placeOrder(
                4, 1, Arrays.asList(new OrderRequestItem(1, Integer.MAX_VALUE),
                        new OrderRequestItem(1, Integer.MAX_VALUE)),
                new DeliveryAddress("Nablus", "Main 1", 1), OrderType.STANDARD, null);
        Driver driver = new Driver(4, DriverType.CAR, 1, 10, Integer.MAX_VALUE, 0);
        assertFalse(driver.isEligible(largeOrder));
    }
}
