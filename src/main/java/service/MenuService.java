package service;
import java.util.ArrayList;
import domain.Menu;
import persistence.InMemoryRepository;
public class MenuService {
    private final InMemoryRepository<Menu> menuItems;
    public MenuService() {
        menuItems = new InMemoryRepository<>();
    }
    public void addMenuItem(Menu item) {
        if (item == null) {
            throw new IllegalArgumentException(
                "Menu item cannot be null"
            );
        }
        menuItems.add(item.getId(), item);
    }
    public Menu getMenuItem(int id) {
        return menuItems.get(id);
    }
    public ArrayList<Menu> getMenuByRestaurant(int restaurantId) {
        ArrayList<Menu> restaurantMenu = new ArrayList<>();
        for (Menu item : menuItems.all()) {
            if (item.getRestaurantId() == restaurantId) {
                restaurantMenu.add(item);
            }
        }
        return restaurantMenu;
    }

    public ArrayList<Menu> getAllMenuItems() {
        return new ArrayList<>(menuItems.all());
    }
    public ArrayList<Menu> getAvailableMenuItems(int restaurantId) {
        ArrayList<Menu> availableItems = new ArrayList<>();
        for (Menu item : menuItems.all()) {
            if (item.getRestaurantId() == restaurantId
                    && item.isAvailable()) {

                availableItems.add(item);
            }
        }
        return availableItems;
    }
}
