package service;

import domain.DeliveryAddress;
import domain.Driver;
import domain.Menu;
import domain.Order;
import domain.OrderItem;
import domain.OrderRequestItem;
import domain.OrderStatus;
import domain.OrderType;
import domain.PaymentStatus;
import domain.Restaurant;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final List<Order> orders = new ArrayList<>();
    private final RestaurantService restaurants;
    private final MenuService menus;
    private final Clock clock;
    private final List<OrderObserver> observers = new ArrayList<>();
    private PricingStrategy pricingStrategy = new NormalPricingStrategy();
    private DiscountStrategy discountStrategy = new NoDiscountStrategy();
    private DeliveryFeeStrategy deliveryFeeStrategy = new DistanceDeliveryFeeStrategy();
    private PaymentGateway paymentGateway = new CashPaymentGateway();
    private int nextOrderId = 1;

    public OrderService() {
        this(new RestaurantService(), new MenuService(), Clock.systemDefaultZone());
    }

    public OrderService(RestaurantService restaurants, MenuService menus, Clock clock) {
        if (restaurants == null || menus == null || clock == null) {
            throw new IllegalArgumentException("Order dependencies are required");
        }
        this.restaurants = restaurants;
        this.menus = menus;
        this.clock = clock;
    }

    public Order placeOrder(int customerId, int restaurantId, List<OrderRequestItem> requested,
                            DeliveryAddress address, OrderType type, LocalDateTime scheduledFor) {
        Restaurant restaurant = restaurants.getRestaurant(restaurantId);
        if (!restaurant.isOpen()) {
            throw new IllegalArgumentException("Restaurant is closed");
        }
        if (requested == null || requested.isEmpty()) {
            throw new IllegalArgumentException("Order cannot be empty");
        }
        if (address == null || !restaurant.getAddress().equalsIgnoreCase(address.getCity())
                || address.getDistanceKm() > restaurant.getDeliveryRadiusKm()) {
            throw new IllegalArgumentException("Address is outside the delivery zone");
        }
        if (type == null || (type == OrderType.SCHEDULED
                && (scheduledFor == null || !scheduledFor.isAfter(LocalDateTime.now(clock))))) {
            throw new IllegalArgumentException("Scheduled orders need a future delivery time");
        }
        if (type != OrderType.SCHEDULED && scheduledFor != null) {
            throw new IllegalArgumentException("Only scheduled orders may set a delivery time");
        }

        Order order = new Order(nextOrderId, customerId, restaurantId, type, address, scheduledFor);
        int itemId = 1;
        for (OrderRequestItem request : requested) {
            if (request == null) {
                throw new IllegalArgumentException("Order item cannot be null");
            }
            Menu item = menus.getMenuItem(request.getMenuItemId());
            if (item.getRestaurantId() != restaurantId || !item.isAvailable()) {
                throw new IllegalArgumentException("Menu item is unavailable for this restaurant");
            }
            order.addItem(new OrderItem(itemId++, order.getId(), item.getId(),
                    request.getQuantity(), item.getPrice()));
        }
        if (order.getSubtotal() < restaurant.getMinimumOrderValue()) {
            throw new IllegalArgumentException("Order is below the restaurant minimum");
        }
        double pricedFood = pricingStrategy.price(order.getSubtotal());
        double discount = discountStrategy.discount(pricedFood);
        if (!Double.isFinite(pricedFood) || pricedFood < 0
                || !Double.isFinite(discount) || discount < 0 || discount > pricedFood) {
            throw new IllegalStateException("Pricing strategy returned an invalid price");
        }
        double fee = deliveryFeeStrategy.fee(address.getDistanceKm(), type);
        order.setPriceQuote(pricedFood - discount, fee);
        addOrder(order);
        return order;
    }

    public void addOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        for (Order existing : orders) {
            if (existing.getId() == order.getId()) {
                throw new IllegalArgumentException("Order ID already exists");
            }
        }
        orders.add(order);
        nextOrderId = Math.max(nextOrderId, order.getId() + 1);
    }

    public Order getOrder(int id) {
        for (Order order : orders) {
            if (order.getId() == id) {
                return order;
            }
        }
        throw new IllegalArgumentException("Order not found");
    }

    public ArrayList<Order> getAllOrders() { return new ArrayList<>(orders); }

    public ArrayList<Order> getOrdersByCustomer(int customerId) {
        ArrayList<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getCustomerId() == customerId) {
                result.add(order);
            }
        }
        return result;
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        for (Order order : orders) {
            if (order.getId() == orderId) {
                OrderStatus status = OrderStatus.parse(newStatus);
                order.transitionTo(status);
                if (status == OrderStatus.DELIVERED && order.getAssignedDriver() != null) {
                    order.getAssignedDriver().release();
                }
                for (OrderObserver observer : observers) {
                    observer.onStatusChanged(order, status);
                }
                return true;
            }
        }
        return false;
    }

    public boolean cancelOrder(int orderId) {
        return updateOrderStatus(orderId, OrderStatus.CANCELLED.name());
    }

    public Driver assignDriver(int orderId, List<Driver> drivers,
                               DriverSelectionStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Driver strategy is required");
        }
        Order order = getOrder(orderId);
        if (order.getAssignedDriver() != null || order.getOrderStatus() == OrderStatus.CANCELLED
                || order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Order cannot receive a driver");
        }
        Driver driver = strategy.select(drivers, order);
        order.assignDriver(driver);
        driver.markBusy();
        for (OrderObserver observer : observers) {
            observer.onDriverAssigned(order, driver);
        }
        return driver;
    }

    public void addObserver(OrderObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }
        observers.add(observer);
    }

    public boolean processCashPayment(int orderId, double amount) {
        Order order = getOrder(orderId);
        if (order.getOrderStatus() == OrderStatus.CANCELLED
                || order.getOrderStatus() == OrderStatus.DELIVERED
                || order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Payment cannot be changed for this order");
        }
        boolean accepted = Double.isFinite(amount) && amount >= 0
                && paymentGateway.processCash(order, amount);
        order.recordPayment(accepted);
        return accepted;
    }

    public void setPricingStrategy(PricingStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Pricing strategy is required");
        pricingStrategy = strategy;
    }

    public void setDiscountStrategy(DiscountStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Discount strategy is required");
        discountStrategy = strategy;
    }

    public void setDeliveryFeeStrategy(DeliveryFeeStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Delivery fee strategy is required");
        deliveryFeeStrategy = strategy;
    }

    public void setPaymentGateway(PaymentGateway gateway) {
        if (gateway == null) throw new IllegalArgumentException("Payment gateway is required");
        paymentGateway = gateway;
    }
}
