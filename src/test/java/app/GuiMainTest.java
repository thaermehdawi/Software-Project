package app;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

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

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        new GuiMain().start(stage);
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

        TextField email = lookup("#email")
                .queryAs(TextField.class);

        PasswordField password = lookup("#password")
                .queryAs(PasswordField.class);

        clickOn(email).write("ahmad@example.com");
        clickOn(password).write("demo123");

        clickOn("Sign in");

        assertNotNull(
            lookup("Order food").queryButton()
        );
    }

    // =====================================
    // TEST 3: MANAGER LOGIN
    // =====================================

    @Test
    void testManagerLogin() {

        TextField email = lookup("#email")
                .queryAs(TextField.class);

        PasswordField password = lookup("#password")
                .queryAs(PasswordField.class);

        clickOn(email).write("manager@example.com");
        clickOn(password).write("manager123");

        clickOn("Sign in");

        assertNotNull(
            lookup("Orders").queryButton()
        );
    }

    // =====================================
    // TEST 4: CUSTOMER NAVIGATION
    // =====================================

    @Test
    void testCustomerNavigation() {

        clickOn("#email").write("ahmad@example.com");
        clickOn("#password").write("demo123");
        clickOn("Sign in");

        // My orders
        clickOn("My orders");

        assertNotNull(
            lookup("Cancel pending").queryButton()
        );

        // Notifications
        clickOn("Notifications");

        TextArea notifications = lookup(".text-area")
                .queryAs(TextArea.class);

        assertNotNull(notifications);

        assertTrue(
            notifications.getText().contains("No notifications yet.")
        );

        // Order food
        clickOn("Order food");

        assertNotNull(
            lookup("Review cart and checkout").queryButton()
        );

        // Logout
        clickOn("Log out");

        assertNotNull(
            lookup("Sign in").queryButton()
        );
    }

    // =====================================
    // TEST 5: MANAGER NAVIGATION
    // =====================================

    @Test
    void testManagerNavigation() {

        clickOn("#email").write("manager@example.com");
        clickOn("#password").write("manager123");
        clickOn("Sign in");

        // Drivers
        clickOn("Drivers");

        assertNotNull(
            lookup("Availability and vehicle information.").query()
        );

        // Restaurants and menus
        clickOn("Restaurants & menus");

        assertNotNull(
            lookup("Current restaurant and menu availability.").query()
        );

        // Orders
        clickOn("Orders");

        assertNotNull(
            lookup("Assign driver").queryButton()
        );

        // Logout
        clickOn("Log out");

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
        clickOn("#email").write("ahmad@example.com");
        clickOn("#password").write("demo123");
        clickOn("Sign in");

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

        // Step 5: Wait for checkout dialog
        WaitForAsyncUtils.waitFor(
            10,
            TimeUnit.SECONDS,
            () -> {

                AtomicBoolean found = new AtomicBoolean(false);

                interact(() -> {

                    for (Window window : Window.getWindows()) {

                        if (window.isShowing()
                                && window != primaryStage
                                && window.getScene() != null
                                && window.getScene().getRoot()
                                        instanceof DialogPane) {

                            found.set(true);
                            break;
                        }
                    }
                });

                return found.get();
            }
        );

        // Step 6: Find and cancel checkout
        AtomicBoolean cancelled = new AtomicBoolean(false);

        interact(() -> {

            for (Window window : Window.getWindows()) {

                if (window.isShowing()
                        && window != primaryStage
                        && window.getScene() != null
                        && window.getScene().getRoot()
                                instanceof DialogPane) {

                    DialogPane pane =
                            (DialogPane) window.getScene().getRoot();

                    Button cancelButton =
                            (Button) pane.lookupButton(
                                ButtonType.CANCEL
                            );

                    assertNotNull(cancelButton);

                    cancelButton.fire();

                    cancelled.set(true);
                    break;
                }
            }
        });

        assertTrue(
            cancelled.get(),
            "Checkout dialog should be cancelled"
        );
    }
}