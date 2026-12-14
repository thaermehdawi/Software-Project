package app;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class SingleInstanceLockTest {

    @TempDir
    Path tempDir;

    @Test
    void testAcquireLockSuccessfully() throws Exception {
        Path dataFile = tempDir.resolve("data.txt");

        try (SingleInstanceLock lock =
                SingleInstanceLock.acquire(dataFile)) {
            assertNotNull(lock);
        }
    }

    @Test
    void testCannotAcquireSameLockTwice() throws Exception {
        Path dataFile = tempDir.resolve("data.txt");

        try (SingleInstanceLock firstLock =
                SingleInstanceLock.acquire(dataFile)) {

            assertThrows(IllegalStateException.class, () -> {
                SingleInstanceLock.acquire(dataFile);
            });
        }
    }

    @Test
    void testLockCanBeAcquiredAfterRelease() throws Exception {
        Path dataFile = tempDir.resolve("data.txt");

        try (SingleInstanceLock firstLock =
                SingleInstanceLock.acquire(dataFile)) {
            assertNotNull(firstLock);
        }

        try (SingleInstanceLock secondLock =
                SingleInstanceLock.acquire(dataFile)) {
            assertNotNull(secondLock);
        }
    }

    @Test
    void testLockFileCreated() throws Exception {
        Path dataFile = tempDir.resolve("data.txt");

        try (SingleInstanceLock lock =
                SingleInstanceLock.acquire(dataFile)) {

            Path lockFile = tempDir.resolve("data.txt.lock");
            assertTrue(Files.exists(lockFile));
        }
    }
}