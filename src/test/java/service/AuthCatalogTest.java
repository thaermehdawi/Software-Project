package service;

import domain.Menu;
import domain.Restaurant;
import domain.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthCatalogTest {
    @Test
    void loginChecksCredentials() {
        AuthService auth = new AuthService();
        User customer = new User(1, "Ahmad", "ahmad@example.com", "secret", "CUSTOMER");
        auth.register(customer);

        assertSame(customer, auth.login(" AHMAD@example.com ", "secret"));
        assertThrows(IllegalArgumentException.class,
                () -> auth.login("ahmad@example.com", "wrong"));
        assertThrows(IllegalArgumentException.class,
                () -> auth.register(new User(2, "Other", "ahmad@example.com", "x", "CUSTOMER")));
    }

    @Test
    void catalogShowsOnlyOpenRestaurantsAndAvailableItems() {
        RestaurantService restaurants = new RestaurantService();
        restaurants.addRestaurant(new Restaurant(1, "Open", "Nablus", "123", true));
        restaurants.addRestaurant(new Restaurant(2, "Closed", "Nablus", "456", false));
        assertEquals(1, restaurants.getOpenRestaurants().size());
        assertEquals("Open", restaurants.getOpenRestaurants().get(0).getName());

        MenuService menu = new MenuService();
        menu.addMenuItem(new Menu(1, 1, "Pizza", "Cheese", 30, true));
        menu.addMenuItem(new Menu(2, 1, "Soup", "Tomato", 10, false));
        menu.addMenuItem(new Menu(3, 2, "Burger", "Beef", 20, true));
        assertEquals(1, menu.getAvailableMenuItems(1).size());
        assertEquals(30, menu.getAvailableMenuItems(1).get(0).getPrice());
        assertThrows(IllegalArgumentException.class,
                () -> menu.addMenuItem(new Menu(1, 1, "Duplicate", "", 5, true)));
    }
}
