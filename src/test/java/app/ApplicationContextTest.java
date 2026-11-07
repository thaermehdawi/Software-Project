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
}
