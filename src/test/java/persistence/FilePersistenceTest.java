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

import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class FilePersistenceTest {

    // ==========================================
    // TEST 1: SAVE AND LOAD RELATIONSHIPS
    // ==========================================

    @Test
    void savesAndLoadsAllApplicationRelationships() throws Exception {

        Path directory = Files.createTempDirectory("smart-food-persistence");
        Path file = directory.resolve("state.dat");

        Driver driver = new Driver(3, DriverType.CAR, 1, 15, 20, 0);

        Order order = new Order(
                1,
                7,
                1,
                OrderType.SCHEDULED,
                new DeliveryAddress("Nablus", "Main 1", 3),
                LocalDateTime.of(2030, 1, 2, 12, 0)
        );

        order.addItem(new OrderItem(1, 1, 4, 2, 30));
        order.setPriceQuote(60, 11);
        order.assignDriver(driver);
        order.setStatus("CONFIRMED");

        ApplicationState original = new ApplicationState(
                Arrays.asList(
                        new User(
                                7,
                                "Ahmad",
                                "ahmad@example.com",
                                "demo123",
                                "CUSTOMER"
                        )
                ),
                Arrays.asList(
                        new Restaurant(
                                1,
                                "Pizza House",
                                "Nablus",
                                "0599999999",
                                true
                        )
                ),
                Arrays.asList(
                        new Menu(
                                4,
                                1,
                                "Pizza",
                                "Cheese",
                                30,
                                true
                        )
                ),
                Arrays.asList(driver),
                Arrays.asList(order)
        );

        FilePersistence persistence = new FilePersistence(file);

        persistence.save(original);

        ApplicationState loaded = persistence.load();

        assertEquals(1, loaded.getUsers().size());

        assertEquals(
                "ahmad@example.com",
                loaded.getUsers().get(0).getEmail()
        );

        assertEquals(
                "Pizza House",
                loaded.getRestaurants().get(0).getName()
        );

        assertEquals(
                "Pizza",
                loaded.getMenuItems().get(0).getName()
        );

        assertEquals(1, loaded.getOrders().size());

        Order loadedOrder = loaded.getOrders().get(0);

        assertEquals(OrderType.SCHEDULED, loadedOrder.getType());
        assertEquals("CONFIRMED", loadedOrder.getStatus());
        assertEquals(71, loadedOrder.getTotalPrice());

        assertNotNull(loadedOrder.getAssignedDriver());

        assertEquals(
                3,
                loadedOrder.getAssignedDriver().getId()
        );

        assertFalse(loaded.getDrivers().get(0).isAvailable());
    }

    // ==========================================
    // TEST 2: EMPTY STATE
    // ==========================================

    @Test
    void newStoreCanBeCreatedAndEmptyStateSurvivesRestart()
            throws Exception {

        Path file = Files.createTempDirectory("smart-food-empty")
                .resolve("state.dat");

        FilePersistence persistence = new FilePersistence(file);

        ApplicationState empty = createEmptyState();

        assertFalse(persistence.exists());

        persistence.save(empty);

        assertTrue(persistence.exists());

        assertTrue(persistence.load().getOrders().isEmpty());
    }

    // ==========================================
    // TEST 3: MALFORMED FILE
    // ==========================================

    @Test
    void malformedStoreFailsWithoutReplacingIt() throws Exception {

        Path file = Files.createTempDirectory("smart-food-malformed")
                .resolve("state.dat");

        Files.write(
                file,
                "not a serialized application state"
                        .getBytes(StandardCharsets.UTF_8)
        );

        FilePersistence persistence = new FilePersistence(file);

        IllegalStateException failure = assertThrows(
                IllegalStateException.class,
                persistence::load
        );

        assertTrue(
                failure.getMessage().contains(
                        "Could not load application data"
                )
        );

        assertEquals(
                "not a serialized application state",
                new String(
                        Files.readAllBytes(file),
                        StandardCharsets.UTF_8
                )
        );
    }

    // ==========================================
    // TEST 4: NULL FILE PATH
    // ==========================================

    @Test
    void testConstructorRejectsNull() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FilePersistence(null)
        );

        assertEquals(
                "Persistence file is required",
                exception.getMessage()
        );
    }

    // ==========================================
    // TEST 5: NULL STATE
    // ==========================================

    @Test
    void testSaveRejectsNullState(@TempDir Path tempDir) {

        FilePersistence persistence =
                new FilePersistence(tempDir.resolve("data.bin"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> persistence.save(null)
        );

        assertEquals(
                "Persistent state is required",
                exception.getMessage()
        );
    }

    // ==========================================
    // TEST 6: MISSING FILE
    // ==========================================

    @Test
    void testLoadMissingFile(@TempDir Path tempDir) {

        FilePersistence persistence =
                new FilePersistence(tempDir.resolve("missing.bin"));

        assertFalse(persistence.exists());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                persistence::load
        );

        assertTrue(
                exception.getMessage().contains(
                        "Persistence file does not exist"
                )
        );
    }

    // ==========================================
    // TEST 7: UNKNOWN SERIALIZED OBJECT
    // ==========================================

    @Test
    void testLoadUnknownObject(@TempDir Path tempDir)
            throws Exception {

        Path file = tempDir.resolve("unknown.bin");

        try (ObjectOutputStream output =
                new ObjectOutputStream(
                        Files.newOutputStream(file)
                )) {

            output.writeObject("Unknown data");
        }

        FilePersistence persistence = new FilePersistence(file);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                persistence::load
        );

        assertTrue(
                exception.getMessage().contains("unknown format")
        );
    }

    // ==========================================
    // TEST 8: SAVE FAILURE
    // ==========================================

    @Test
    void testSaveFailsWhenParentIsFile(@TempDir Path tempDir)
            throws Exception {

        Path parent = tempDir.resolve("parent");

        Files.write(parent, new byte[] {1});

        FilePersistence persistence =
                new FilePersistence(parent.resolve("data.bin"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> persistence.save(createEmptyState())
        );

        assertTrue(
                exception.getMessage().contains(
                        "Could not save application data"
                )
        );

        assertFalse(
                Files.exists(parent.resolve("data.bin"))
        );
    }

    // ==========================================
    // TEST 9: ABSOLUTE FILE PATH
    // ==========================================

    @Test
    void testFilePathIsNormalized() {

        Path relativePath = java.nio.file.Paths.get(
                "data",
                "..",
                "state.dat"
        );

        FilePersistence persistence =
                new FilePersistence(relativePath);

        assertTrue(persistence.getFile().isAbsolute());

        assertEquals(
                relativePath.toAbsolutePath().normalize(),
                persistence.getFile()
        );
    }

    // ==========================================
    // HELPER METHOD
    // ==========================================

    private ApplicationState createEmptyState() {

        return new ApplicationState(
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
    }
}