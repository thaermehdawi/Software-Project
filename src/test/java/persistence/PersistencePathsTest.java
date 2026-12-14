package persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.Test;

class PersistencePathsTest {

    @Test
    void testDefaultFile() {

        Path expected = Paths.get(
                "data",
                "smart-food-delivery.dat"
        );

        Path actual = PersistencePaths.defaultFile();

        assertNotNull(actual);

        assertEquals(expected, actual);

        assertEquals(
                "smart-food-delivery.dat",
                actual.getFileName().toString()
        );

        assertEquals(
                "data",
                actual.getParent().toString()
        );
    }
}