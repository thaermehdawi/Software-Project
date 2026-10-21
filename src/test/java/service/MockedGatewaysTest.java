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
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class MockedGatewaysTest {
    @Test
    void scheduledOrderUsesMockClock() {
        RestaurantService restaurants = new RestaurantService();
        restaurants.addRestaurant(new Restaurant(1, "Pizza", "Nablus", "123", true));
        MenuService menu = new MenuService();
        menu.addMenuItem(new Menu(1, 1, "Pizza", "Cheese", 40, true));
        Clock clock = mock(Clock.class);
        when(clock.instant()).thenReturn(Instant.parse("2026-10-27T10:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
        OrderService orders = new OrderService(restaurants, menu, clock);

        assertThrows(IllegalArgumentException.class,
                () -> orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 1)),
                        new DeliveryAddress("Nablus", "Main 1", 2), OrderType.SCHEDULED,
                        LocalDateTime.of(2026, 10, 27, 9, 0)));
        assertNotNull(orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 1)),
                new DeliveryAddress("Nablus", "Main 1", 2), OrderType.SCHEDULED,
                LocalDateTime.of(2026, 10, 27, 12, 0)));
        verify(clock, atLeastOnce()).instant();
    }

    @Test
    void notifiesCustomerAndUsesMockPaymentGateway() {
        RestaurantService restaurants = new RestaurantService();
        restaurants.addRestaurant(new Restaurant(1, "Pizza", "Nablus", "123", true));
        MenuService menu = new MenuService();
        menu.addMenuItem(new Menu(1, 1, "Pizza", "Cheese", 40, true));
        OrderService orders = new OrderService(restaurants, menu, Clock.systemUTC());
        NotificationGateway notifications = mock(NotificationGateway.class);
        PaymentGateway payments = mock(PaymentGateway.class);
        orders.addObserver(new CustomerNotificationObserver(notifications));
        orders.setPaymentGateway(payments);

        Order order = orders.placeOrder(7, 1, Arrays.asList(new OrderRequestItem(1, 1)),
                new DeliveryAddress("Nablus", "Main 1", 2), OrderType.STANDARD, null);
        when(payments.processCash(order, 49)).thenReturn(true);
        assertTrue(orders.processCashPayment(order.getId(), 49));
        verify(payments).processCash(order, 49);

        Driver driver = new Driver(3, DriverType.CAR, 1, 10, 20, 0);
        orders.assignDriver(order.getId(), Arrays.asList(driver), new NearestDriverStrategy());
        for (String status : Arrays.asList("CONFIRMED", "PREPARING", "READY",
                "OUT_FOR_DELIVERY", "DELIVERED")) {
            orders.updateOrderStatus(order.getId(), status);
        }
        verify(notifications).sendToCustomer(eq(7), contains("assigned"));
        verify(notifications).sendToCustomer(eq(7), contains("OUT FOR DELIVERY"));
        verify(notifications).sendToCustomer(eq(7), contains("DELIVERED"));
    }
}
