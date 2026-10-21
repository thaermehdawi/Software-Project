package service;
import java.util.ArrayList;
import domain.Order;
public class OrderService {
    private ArrayList<Order> order;
    public OrderService() {
        order = new ArrayList<>();
    }
    public void addOrder(Order o) {
        if (o == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        order.add(o);
    }
    public ArrayList<Order> getAllOrders() {
        return new ArrayList<>(order);
    }
    public ArrayList<Order> getOrdersByCustomer(int customerId) {
        ArrayList<Order> customerOrders = new ArrayList<>();
        for (Order o : order) {
            if (o.getCustomerId() == customerId) {
                customerOrders.add(o);
            }
        }
        return customerOrders;
    }
    public boolean updateOrderStatus(int orderId, String newStatus) {
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Order status cannot be empty"
            );
        }
        for (Order o : order) {
            if (o.getId() == orderId) {
                o.setStatus(newStatus);
                return true;
            }
        }
        return false;
    }
}
