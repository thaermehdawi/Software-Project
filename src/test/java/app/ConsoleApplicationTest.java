package app;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConsoleApplicationTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-10-27T10:00:00Z"), ZoneOffset.UTC);

    @Test
    void customerAndManagerCanCompleteAnOrderThroughTheConsole() throws Exception {
        String input = String.join("\n",
                "1", "bad@example.com", "wrong",
                "1", "ahmad@example.com", "demo123",
                "1", "2", "1",
                "3", "1", "1", "Nablus", "Main Street 12", "3", "1", "2", "0",
                "4", "6", "1", "71", "7",
                "1", "manager@example.com", "manager123",
                "1", "3", "1", "1",
                "4", "1", "CONFIRMED",
                "4", "1", "PREPARING",
                "4", "1", "READY",
                "4", "1", "OUT FOR DELIVERY",
                "4", "1", "DELIVERED",
                "2", "0") + "\n";

        String output = run(input);
        assertTrue(output.contains("Error: Invalid credentials"));
        assertTrue(output.contains("Available menu for Pizza House:"));
        assertFalse(output.contains("Closed Kitchen"));
        assertFalse(output.contains("Soup -"));
        assertTrue(output.contains("Order placed:"));
        assertTrue(output.contains("total 71.00 NIS"));
        assertTrue(output.contains("Payment accepted."));
        assertTrue(output.contains("Assigned driver 3."));
        assertTrue(output.contains("Order 1 is OUT FOR DELIVERY"));
        assertTrue(output.contains("Order 1 is DELIVERED"));
        assertTrue(output.contains("3) BICYCLE | available"));
        assertTrue(output.contains("Goodbye."));
    }

    @Test
    void invalidDeliveryAddressReturnsToMenuWithoutCreatingOrder() throws Exception {
        String input = String.join("\n",
                "1", "ahmad@example.com", "demo123",
                "3", "1", "1", "Ramallah", "Main Street 12", "3", "1", "1", "0",
                "4", "0") + "\n";

        String output = run(input);
        assertTrue(output.contains("Error: Address is outside the delivery zone"));
        assertTrue(output.contains("No orders yet."));
        assertTrue(output.contains("Goodbye."));
    }

    @Test
    void ordersSurviveAConsoleRestart() throws Exception {
        Path dataFile = Files.createTempDirectory("smart-food-console").resolve("state.dat");
        String placeOrder = String.join("\n",
                "1", "ahmad@example.com", "demo123",
                "3", "1", "1", "Nablus", "Main Street 12", "3", "1", "2", "0",
                "0") + "\n";
        String firstRun = run(placeOrder, dataFile);
        String secondRun = run(String.join("\n",
                "1", "ahmad@example.com", "demo123", "4", "0") + "\n", dataFile);

        assertTrue(firstRun.contains("Order placed:"));
        assertTrue(secondRun.contains("Order 1 | customer 1"));
        assertTrue(secondRun.contains("total 71.00 NIS"));
    }

    private String run(String commands) throws Exception {
        return run(commands, null);
    }

    private String run(String commands, Path dataFile) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsoleApplication application = new ConsoleApplication(
                new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, "UTF-8"), clock, dataFile);
        application.run();
        return bytes.toString("UTF-8");
    }
}
