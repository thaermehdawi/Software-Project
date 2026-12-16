package app;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import domain.Restaurant;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

public class GuiMainTest extends ApplicationTest {

    private Stage primaryStage;
    private Path testDirectory;

    private void pressButton(String text) {
        Button button = lookup(text).queryButton();
        interact(button::fire);
    }

    private void signIn(String email, String password) {
        TextField emailField = lookup("#email").queryAs(TextField.class);
        PasswordField passwordField = lookup("#password").queryAs(PasswordField.class);
        Button button = lookup("Sign in").queryButton();
        interact(() -> {
            emailField.setText(email);
            passwordField.setText(password);
            button.fire();
        });
    }

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        testDirectory = Files.createTempDirectory("smart-food-gui-test");
        new GuiMain(testDirectory.resolve("state.dat")).start(stage);
    }

    @AfterEach
    void cleanup() {

        interact(() -> {

            // Close any remaining dialogs
            for (Window window : Window.getWindows()) {
                if (window != primaryStage && window.isShowing()) {
                    window.hide();
                }
            }

            // Close main window and release lock
            if (primaryStage != null) {

                primaryStage.fireEvent(
                    new WindowEvent(
                        primaryStage,
                        WindowEvent.WINDOW_CLOSE_REQUEST
                    )
                );

                primaryStage.close();
            }
        });
        try {
            if (testDirectory != null) {
                Files.deleteIfExists(testDirectory.resolve("state.dat"));
                Files.deleteIfExists(testDirectory.resolve("state.dat.lock"));
                Files.deleteIfExists(testDirectory);
            }
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not clean up GUI test data", exception);
        }
    }

    // =====================================
    // TEST 1: LOGIN SCREEN
    // =====================================

    @Test
    void testLoginScreenAppears() {

        Button signIn = lookup("Sign in").queryButton();

        assertNotNull(signIn);
    }

    // =====================================
    // TEST 2: CUSTOMER LOGIN
    // =====================================

    @Test
    void testCustomerLogin() {

        signIn("ahmad@example.com", "demo123");

        assertNotNull(
            lookup("Order food").queryButton()
        );
    }

    // =====================================
    // TEST 3: MANAGER LOGIN
    // =====================================

    @Test
    void testManagerLogin() {

        signIn("manager@example.com", "manager123");

        assertNotNull(
            lookup("Orders").queryButton()
        );
    }

    // =====================================
    // TEST 4: CUSTOMER NAVIGATION
    // =====================================

    @Test
    void testCustomerNavigation() {

        signIn("ahmad@example.com", "demo123");

        // My orders
        pressButton("My orders");

        assertNotNull(
            lookup("Cancel pending").queryButton()
        );

        // Notifications
        pressButton("Notifications");

        TextArea notifications = lookup(".text-area")
                .queryAs(TextArea.class);

        assertNotNull(notifications);

        assertTrue(
            notifications.getText().contains("No notifications yet.")
        );

        // Order food
        pressButton("Order food");

        assertNotNull(
            lookup("Review cart and checkout").queryButton()
        );

        // Logout
        pressButton("Log out");

        assertNotNull(
            lookup("Sign in").queryButton()
        );
    }

    // =====================================
    // TEST 5: MANAGER NAVIGATION
    // =====================================

    @Test
    void testManagerNavigation() {

        signIn("manager@example.com", "manager123");

        // Drivers
        pressButton("Drivers");

        assertNotNull(
            lookup("Availability and vehicle information.").query()
        );

        // Restaurants and menus
        pressButton("Restaurants & menus");

        assertNotNull(
            lookup("Current restaurant and menu availability.").query()
        );

        // Orders
        pressButton("Orders");

        assertNotNull(
            lookup("Assign driver").queryButton()
        );

        // Logout
        pressButton("Log out");

        assertNotNull(
            lookup("Sign in").queryButton()
        );
    }

    // =====================================
    // TEST 6: CUSTOMER CHECKOUT
    // =====================================

    @Test
    void testCustomerCheckoutDialog() throws TimeoutException {

        // Step 1: Login as customer
        signIn("ahmad@example.com", "demo123");

        // Step 2: Select restaurant
        @SuppressWarnings("unchecked")
        ComboBox<Restaurant> restaurants =
                lookup(".combo-box").queryAs(ComboBox.class);

        interact(() -> {
            restaurants.getSelectionModel().select(0);
        });

        assertNotNull(restaurants.getValue());

        assertEquals(
            "Pizza House",
            restaurants.getValue().getName()
        );

        // Step 3: Select quantity
        @SuppressWarnings("unchecked")
        Spinner<Integer> quantity =
                lookup(".spinner").queryAs(Spinner.class);

        interact(() -> {
            quantity.getValueFactory().setValue(1);
        });

        assertEquals(1, quantity.getValue());

        // Step 4: Open checkout dialog
        Button checkout =
                lookup("Review cart and checkout").queryButton();

        Platform.runLater(() -> checkout.fire());

        DialogPane pane = waitForDialog();
        interact(() -> ((Button) pane.lookupButton(ButtonType.CANCEL)).fire());
        WaitForAsyncUtils.waitForFxEvents();
        pressButton("My orders");
        assertFalse(lookup(".text-area").queryAs(TextArea.class).getText().contains("Order #"));
    }

    private DialogPane waitForDialog() throws TimeoutException {
        AtomicReference<DialogPane> result =
                new AtomicReference<>();
        WaitForAsyncUtils.waitFor(10, TimeUnit.SECONDS, () -> {
            interact(() -> {
                for (Window window : Window.getWindows()) {
                    if (window.isShowing() && window.getScene() != null
                            && window.getScene().getRoot() instanceof DialogPane) {
                        result.set((DialogPane) window.getScene().getRoot());
                    }
                }
            });
            return result.get() != null;
        });
        return result.get();
    }

    private void confirmAlert(String expected) throws TimeoutException {
        DialogPane alert = waitForDialog();
        interact(() -> {
            String message = alert.getContentText();
            ((Button) alert.lookupButton(ButtonType.OK)).fire();
            assertTrue(message.contains(expected), message);
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    private void placeOrder() throws TimeoutException {
        signIn("ahmad@example.com", "demo123");
        Spinner<?> quantity = lookup(".spinner").queryAs(Spinner.class);
        Button checkout = lookup("Review cart and checkout").queryButton();
        interact(() -> quantity.increment());
        Platform.runLater(checkout::fire);
        DialogPane pane = waitForDialog();
        interact(() -> {
            javafx.scene.layout.GridPane form = (javafx.scene.layout.GridPane) pane.getContent();
            for (javafx.scene.Node node : form.getChildren()) {
                if (node instanceof TextField && Integer.valueOf(1).equals(
                        javafx.scene.layout.GridPane.getRowIndex(node))) {
                    ((TextField) node).setText("Main Street 12");
                }
            }
            ButtonType submit = pane.getButtonTypes().stream()
                    .filter(type -> "Place order".equals(type.getText()))
                    .findFirst().orElseThrow(AssertionError::new);
            ((Button) pane.lookupButton(submit)).fire();
        });
        confirmAlert("Order #1");
    }

    private void selectFirstOrder() {
        TextField id = lookup((javafx.scene.Node node) -> node instanceof TextField
                && "Order ID".equals(((TextField) node).getPromptText())).queryAs(TextField.class);
        interact(() -> id.setText("1"));
    }

    @Test
    void customerCancelsPendingOrderAndReceivesNotification() throws TimeoutException {
        placeOrder();
        pressButton("My orders");
        selectFirstOrder();
        pressButton("Cancel pending");
        assertTrue(lookup(".text-area").queryAs(TextArea.class).getText().contains("CANCELLED"));
        pressButton("Notifications");
        String updates = lookup(".text-area").queryAs(TextArea.class).getText();
        assertTrue(updates.contains("CANCELLED"), updates);
    }

    @Test
    void managerAssignsDriverAndConfirmsOrder() throws TimeoutException {
        placeOrder();
        pressButton("Log out");
        signIn("manager@example.com", "manager123");
        pressButton("Orders");
        selectFirstOrder();
        Button assign = lookup("Assign driver").queryButton();
        Platform.runLater(assign::fire);
        confirmAlert("assigned.");
        ComboBox<?> status = lookup((javafx.scene.Node node) -> node instanceof ComboBox
                && ((ComboBox<?>) node).getItems().contains(domain.OrderStatus.CONFIRMED))
                .queryAs(ComboBox.class);
        interact(() -> status.getSelectionModel().select(
                status.getItems().indexOf(domain.OrderStatus.CONFIRMED)));
        pressButton("Update status");
        domain.Order saved = new persistence.FilePersistence(testDirectory.resolve("state.dat"))
                .load().getOrders().get(0);
        assertNotNull(saved.getAssignedDriver());
        assertEquals(domain.OrderStatus.CONFIRMED, saved.getOrderStatus());
    }
}
