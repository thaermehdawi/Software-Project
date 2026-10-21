package service;
import java.util.ArrayList;
import domain.Menu;
public class MenuService {
    private final ArrayList<Menu> menuItems;
    public MenuService() {
        menuItems = new ArrayList<>();
    }
    public void addMenuItem(Menu item) {
        if (item == null) {
            throw new IllegalArgumentException(
                "Menu item cannot be null"
            );
        }
        for (Menu existing : menuItems) {
            if (existing.getId() == item.getId()) {
                throw new IllegalArgumentException("Menu item ID already exists");
            }
        }
        menuItems.add(item);
    }
    public Menu getMenuItem(int id) {
        for (Menu item : menuItems) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new IllegalArgumentException("Menu item not found");
    }
    public ArrayList<Menu> getMenuByRestaurant(int restaurantId) {
        ArrayList<Menu> restaurantMenu = new ArrayList<>();
        for (Menu item : menuItems) {
            if (item.getRestaurantId() == restaurantId) {
                restaurantMenu.add(item);
            }
        }
        return restaurantMenu;
    }
    public ArrayList<Menu> getAvailableMenuItems(int restaurantId) {
        ArrayList<Menu> availableItems = new ArrayList<>();
        for (Menu item : menuItems) {
            if (item.getRestaurantId() == restaurantId
                    && item.isAvailable()) {

                availableItems.add(item);
            }
        }
        return availableItems;
    }
}
