package service;
import java.util.ArrayList;
import domain.Menu;
public class MenuService {
    private ArrayList<Menu> menuItems;
    public MenuService() {
        menuItems = new ArrayList<>();
    }
    public void addMenuItem(Menu item) {
        if (item == null) {
            throw new IllegalArgumentException(
                "Menu item cannot be null"
            );
        }
        menuItems.add(item);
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