package app;

import domain.DeliveryAddress;
import domain.OrderRequestItem;
import domain.OrderType;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationContextTest {
    @Test
    void sharedContextPersistsOrderAndKeepsRoleIdentity() throws Exception {
        Path file = Files.createTempFile("smart-food-gui", ".dat");
        Files.delete(file);
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
        ApplicationContext first = new ApplicationContext(file, clock);
        assertEquals("CUSTOMER", first.auth().login("ahmad@example.com", "demo123").getRole());
        first.orders().placeOrder(1, 1, Arrays.asList(new OrderRequestItem(1, 1)),
                new DeliveryAddress("Nablus", "Main Street", 3), OrderType.STANDARD, null);
        first.save();

        ApplicationContext second = new ApplicationContext(file, clock);
        assertEquals(1, second.orders().getOrdersByCustomer(1).size());
        assertEquals("MANAGER", second.auth().login("manager@example.com", "manager123").getRole());
        assertThrows(IllegalArgumentException.class,
                () -> second.auth().login("ahmad@example.com", "wrong"));
        Files.deleteIfExists(file);
    }

    @Test
    void customerNotificationsFollowOrderChangesAndSurviveReload() throws Exception {
        Path file = Files.createTempFile("smart-food-notifications", ".dat");
        Files.delete(file);
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
        try {
            ApplicationContext context = new ApplicationContext(file, clock);
            int orderId = context.orders().placeOrder(1, 1,
                    Arrays.asList(new OrderRequestItem(1, 1)),
                    new DeliveryAddress("Nablus", "Main Street", 3), OrderType.STANDARD, null).getId();
            context.orders().updateOrderStatus(orderId, "CONFIRMED");
            context.orders().assignDriver(orderId, context.drivers(), new service.NearestDriverStrategy());
            assertEquals(3, context.notificationsFor(1).size());
            assertTrue(context.notificationsFor(1).get(0).getMessage().contains("assigned"));
            assertTrue(context.notificationsFor(1).get(1).getMessage().contains("CONFIRMED"));
            assertTrue(context.notificationsFor(2).isEmpty());
            context.save();

            ApplicationContext restored = new ApplicationContext(file, clock);
            assertEquals(3, restored.notificationsFor(1).size());
            restored.orders().updateOrderStatus(orderId, "PREPARING");
            assertTrue(restored.notificationsFor(1).get(0).getMessage().contains("PREPARING"));
            assertTrue(restored.notificationsFor(2).isEmpty());
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
