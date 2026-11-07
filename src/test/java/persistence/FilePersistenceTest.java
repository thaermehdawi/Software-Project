package persistence;

import domain.DeliveryAddress;
import domain.Driver;
import domain.DriverType;
import domain.Menu;
import domain.Order;
import domain.OrderItem;
import domain.OrderType;
import domain.Restaurant;
import domain.User;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FilePersistenceTest {
    @Test
    void savesAndLoadsAllApplicationRelationships() throws Exception {
        Path directory = Files.createTempDirectory("smart-food-persistence");
        Path file = directory.resolve("state.dat");
        Driver driver = new Driver(3, DriverType.CAR, 1, 15, 20, 0);
        Order order = new Order(1, 7, 1, OrderType.SCHEDULED,
                new DeliveryAddress("Nablus", "Main 1", 3),
                LocalDateTime.of(2030, 1, 2, 12, 0));
        order.addItem(new OrderItem(1, 1, 4, 2, 30));
        order.setPriceQuote(60, 11);
        order.assignDriver(driver);
        order.setStatus("CONFIRMED");
        ApplicationState original = new ApplicationState(
                Arrays.asList(new User(7, "Ahmad", "ahmad@example.com", "demo123", "CUSTOMER")),
                Arrays.asList(new Restaurant(1, "Pizza House", "Nablus", "0599999999", true)),
                Arrays.asList(new Menu(4, 1, "Pizza", "Cheese", 30, true)),
                Arrays.asList(driver), Arrays.asList(order));

        FilePersistence persistence = new FilePersistence(file);
        persistence.save(original);
        ApplicationState loaded = persistence.load();

        assertEquals(1, loaded.getUsers().size());
        assertEquals("ahmad@example.com", loaded.getUsers().get(0).getEmail());
        assertEquals("Pizza House", loaded.getRestaurants().get(0).getName());
        assertEquals("Pizza", loaded.getMenuItems().get(0).getName());
        assertEquals(1, loaded.getOrders().size());
        Order loadedOrder = loaded.getOrders().get(0);
        assertEquals(OrderType.SCHEDULED, loadedOrder.getType());
        assertEquals("CONFIRMED", loadedOrder.getStatus());
        assertEquals(71, loadedOrder.getTotalPrice());
        assertNotNull(loadedOrder.getAssignedDriver());
        assertEquals(3, loadedOrder.getAssignedDriver().getId());
        assertFalse(loaded.getDrivers().get(0).isAvailable());
    }

    @Test
    void newStoreCanBeCreatedAndEmptyStateSurvivesRestart() throws Exception {
        Path file = Files.createTempDirectory("smart-food-empty").resolve("state.dat");
        FilePersistence persistence = new FilePersistence(file);
        ApplicationState empty = new ApplicationState(
                java.util.Collections.emptyList(), java.util.Collections.emptyList(),
                java.util.Collections.emptyList(), java.util.Collections.emptyList(),
                java.util.Collections.emptyList());

        assertFalse(persistence.exists());
        persistence.save(empty);
        assertTrue(persistence.exists());
        assertTrue(persistence.load().getOrders().isEmpty());
    }

    @Test
    void malformedStoreFailsWithoutReplacingIt() throws Exception {
        Path file = Files.createTempDirectory("smart-food-malformed").resolve("state.dat");
        Files.write(file, "not a serialized application state".getBytes(StandardCharsets.UTF_8));
        FilePersistence persistence = new FilePersistence(file);

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                persistence::load);
        assertTrue(failure.getMessage().contains("Could not load application data"));
        assertEquals("not a serialized application state",
                new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }
}
