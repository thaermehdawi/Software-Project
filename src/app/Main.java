package app;
import service.RestaurantService;
import service.MenuService;
import domain.User;
import domain.Restaurant;
import domain.Menu;
import domain.Order;
import domain.OrderItem;

public class Main {

    public static void main(String[] args) {

        // Create User
        User user = new User(
            1, "Ahmad", "ahmad@gmail.com",
            "123456", "CUSTOMER"
        );

        // Create Restaurant
        Restaurant restaurant = new Restaurant(
            1, "Pizza House", "Nablus",
            "0599999999", true
        );

        // Create Menu Items
        Menu pizza = new Menu(
            1, 1, "Pizza", "Cheese Pizza",
            30.0, true
        );

        Menu burger = new Menu(
            2, 1, "Burger", "Beef Burger",
            20.0, true
        );

        // Create Order
        Order order = new Order(
            1, user.getId(), restaurant.getId(), "PENDING"
        );

        // Create Order Items
        OrderItem item1 = new OrderItem(
            1, order.getId(), pizza.getId(),
            2, pizza.getPrice()
        );

        OrderItem item2 = new OrderItem(
            2, order.getId(), burger.getId(),
            3, burger.getPrice()
        );

        // Add Items to Order
        order.addItem(item1);
        order.addItem(item2);

        // Display Order Information
        System.out.println("Customer: " + user.getName());
        System.out.println("Restaurant: " + restaurant.getName());
        System.out.println("Order Status: " + order.getStatus());
        System.out.println("Total Price: "
                           + order.getTotalPrice() + " NIS");

        // ---------------------------------------
        // Test RestaurantService
        // ---------------------------------------

        RestaurantService restaurantService = new RestaurantService();

        // Create more restaurants
        Restaurant r1 = new Restaurant(
            2, "Burger House", "Nablus",
            "0591111111", true
        );

        Restaurant r2 = new Restaurant(
            3, "Pizza Land", "Ramallah",
            "0592222222", false
        );

        Restaurant r3 = new Restaurant(
            4, "Shawarma House", "Jenin",
            "0593333333", true
        );

        // Add restaurants to service
        restaurantService.addRestaurant(restaurant);
        restaurantService.addRestaurant(r1);
        restaurantService.addRestaurant(r2);
        restaurantService.addRestaurant(r3);

        // Display all restaurants
        System.out.println("\nAll Restaurants:");

        for (Restaurant r : restaurantService.getAllRestaurants()) {
            System.out.println(r.getName());
        }
        MenuService m=new MenuService();
        m.addMenuItem(burger);
        m.addMenuItem(pizza);
        Menu pasta =new Menu(3,restaurant.getId(), "pasta","Chicken pasta",25.0,false);
        m.addMenuItem(pasta);
        System.out.println("\nAll Menu Items:");
        for(Menu item :m.getMenuByRestaurant(restaurant.getId())) {
        	System.out.println(item.getName() + "-" + item.getPrice() + "NIS");
        }
        System.out.println("\nAvailable Menu Items :");
        for(Menu item : m.getAvailableMenuItems(restaurant.getId())) {
        	System.out.println(item.getName() + "-" + item.getPrice() + "NIS");
        }
        System.out.println("\nOpen Restaurants:");

        for (Restaurant r : restaurantService.getOpenRestaurants()) {
            System.out.println(r.getName());
        }
    }
}