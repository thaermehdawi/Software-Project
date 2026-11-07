package persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTest {

    private InMemoryRepository<String> repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRepository<>();
    }

    // TEST 1: Add a valid item
    @Test
    void testAddValidItem() {
        repository.add(1, "Pizza");

        assertEquals("Pizza", repository.get(1));
    }

    // TEST 2: Add multiple items
    @Test
    void testAddMultipleItems() {
        repository.add(1, "Pizza");
        repository.add(2, "Burger");
        repository.add(3, "Pasta");

        assertEquals(3, repository.all().size());
        assertEquals("Burger", repository.get(2));
    }

    // TEST 3: Reject zero ID
    @Test
    void testAddZeroId() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> repository.add(0, "Pizza")
        );

        assertEquals(
                "Repository item needs a positive ID and a value",
                exception.getMessage()
        );
    }

    // TEST 4: Reject negative ID
    @Test
    void testAddNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.add(-5, "Pizza")
        );
    }

    // TEST 5: Reject null item
    @Test
    void testAddNullItem() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.add(1, null)
        );
    }

    // TEST 6: Reject duplicate ID
    @Test
    void testDuplicateId() {
        repository.add(1, "Pizza");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> repository.add(1, "Burger")
        );

        assertEquals("ID already exists", exception.getMessage());

        assertEquals("Pizza", repository.get(1));
    }

    // TEST 7: Get missing item
    @Test
    void testGetMissingItem() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> repository.get(99)
        );

        assertEquals(
                "Item not found: 99",
                exception.getMessage()
        );
    }

    // TEST 8: Empty repository
    @Test
    void testEmptyRepository() {
        assertTrue(repository.all().isEmpty());
    }

    // TEST 9: Preserve insertion order
    @Test
    void testInsertionOrder() {
        repository.add(3, "Pasta");
        repository.add(1, "Pizza");
        repository.add(2, "Burger");

        List<String> items = repository.all();

        assertEquals(3, items.size());
        assertEquals("Pasta", items.get(0));
        assertEquals("Pizza", items.get(1));
        assertEquals("Burger", items.get(2));
    }

    // TEST 10: Returned list is independent
    @Test
    void testAllReturnsIndependentList() {
        repository.add(1, "Pizza");
        repository.add(2, "Burger");

        List<String> items = repository.all();

        items.clear();

        assertEquals(2, repository.all().size());
        assertEquals("Pizza", repository.get(1));
    }

    // TEST 11: Support different data types
    @Test
    void testIntegerRepository() {
        InMemoryRepository<Integer> numbers =
                new InMemoryRepository<>();

        numbers.add(1, 100);
        numbers.add(2, 200);

        assertEquals(Integer.valueOf(100), numbers.get(1));
        assertEquals(Integer.valueOf(200), numbers.get(2));
    }
}