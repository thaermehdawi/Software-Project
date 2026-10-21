package service;

import domain.DeliveryAddress;
import domain.Menu;
import domain.Order;
import domain.OrderRequestItem;
import domain.OrderStatus;
import domain.OrderType;
import domain.Restaurant;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {
    private Restaurant restaurant;
    private MenuService menu;
    private OrderService orders;
    private DeliveryAddress address;
    private final Clock clock = Clock.fixed(Instant.parse("2026-10-27T10:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        RestaurantService restaurants = new RestaurantService();
        restaurant = new Restaurant(1, "Pizza House", "Nablus", "123", true);
        restaurant.setMinimumOrderValue(20);
        restaurant.setDeliveryRadiusKm(10);
        restaurants.addRestaurant(restaurant);
        menu = new MenuService();
        menu.addMenuItem(new Menu(1, 1, "Pizza", "Cheese", 30, true));
        menu.addMenuItem(new Menu(2, 1, "Soup", "Tomato", 10, false));
        menu.addMenuItem(new Menu(3, 2, "Burger", "Beef", 20, true));
        orders = new OrderService(restaurants, menu, clock);
        address = new DeliveryAddress("Nablus", "Main Street 1", 3);
    }

    private Order place(OrderType type) {
        return orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 2)),
                address, type, null);
    }

    @Test
    void createsPendingOrderWithCanonicalPriceAndDistanceFee() {
        Order order = place(OrderType.STANDARD);
        assertEquals(OrderStatus.PENDING, order.getOrderStatus());
        assertEquals(60, order.getSubtotal());
        assertEquals(11, order.getDeliveryFee());
        assertEquals(71, order.getTotalPrice());
        assertEquals(30, order.getItems().get(0).getUnitPrice());
        assertEquals(1, orders.getOrdersByCustomer(7).size());
        order.getItems().clear();
        assertEquals(1, order.getItems().size());
        assertThrows(IllegalStateException.class,
                () -> order.addItem(new domain.OrderItem(2, order.getId(), 1, 1, 30)));
    }

    @Test
    void rejectsInvalidItemsAndDeliveryPolicies() {
        assertThrows(IllegalArgumentException.class,
                () -> orders.placeOrder(7, 1, Collections.emptyList(), address, OrderType.STANDARD, null));
        assertThrows(IllegalArgumentException.class,
                () -> orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(2, 1)), address,
                        OrderType.STANDARD, null));
        assertThrows(IllegalArgumentException.class,
                () -> orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(3, 1)), address,
                        OrderType.STANDARD, null));
        assertThrows(IllegalArgumentException.class, () -> new OrderRequestItem(1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 1)),
                        new DeliveryAddress("Ramallah", "Main 1", 3), OrderType.STANDARD, null));
        assertThrows(IllegalArgumentException.class,
                () -> orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 1)),
                        new DeliveryAddress("Nablus", "Main 1", 11), OrderType.STANDARD, null));
        restaurant.setMinimumOrderValue(40);
        assertThrows(IllegalArgumentException.class,
                () -> orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 1)), address,
                        OrderType.STANDARD, null));
    }

    @Test
    void cancellationAndStateTransitionsFollowLifecycle() {
        Order order = place(OrderType.STANDARD);
        assertTrue(orders.cancelOrder(order.getId()));
        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
        assertThrows(IllegalStateException.class,
                () -> orders.updateOrderStatus(order.getId(), "CONFIRMED"));

        Order active = place(OrderType.STANDARD);
        assertThrows(IllegalStateException.class,
                () -> orders.updateOrderStatus(active.getId(), "PREPARING"));
        for (String status : Arrays.asList("CONFIRMED", "PREPARING", "READY",
                "OUT FOR DELIVERY", "DELIVERED")) {
            assertTrue(orders.updateOrderStatus(active.getId(), status));
        }
        assertThrows(IllegalStateException.class,
                () -> orders.updateOrderStatus(active.getId(), "CANCELLED"));
        assertFalse(orders.updateOrderStatus(999, "CONFIRMED"));
    }

    @Test
    void expressAndScheduledOrdersApplyTheirRules() {
        Order express = place(OrderType.EXPRESS);
        assertEquals(21, express.getDeliveryFee());
        assertEquals(81, express.getTotalPrice());
        assertThrows(IllegalArgumentException.class,
                () -> orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 1)), address,
                        OrderType.SCHEDULED, LocalDateTime.now(clock).minusMinutes(1)));
        Order scheduled = orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 1)),
                address, OrderType.SCHEDULED, LocalDateTime.now(clock).plusHours(2));
        assertNotNull(scheduled.getScheduledFor());
    }
}
