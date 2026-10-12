package app;

import domain.User;
import domain.Restaurent;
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
        Restaurent restaurant = new Restaurent(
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
    }
}