package service;

import domain.DeliveryAddress;
import domain.Menu;
import domain.Order;
import domain.OrderRequestItem;
import domain.OrderType;
import domain.PaymentStatus;
import domain.Restaurant;
import java.time.Clock;
import java.util.Arrays;
import org.mockito.Mockito;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PricingPaymentTest {
    private OrderService orders;

    @BeforeEach
    void setUp() {
        RestaurantService restaurants = new RestaurantService();
        restaurants.addRestaurant(new Restaurant(1, "Pizza", "Nablus", "123", true));
        MenuService menu = new MenuService();
        menu.addMenuItem(new Menu(1, 1, "Pizza", "Cheese", 40, true));
        orders = new OrderService(restaurants, menu, Clock.systemUTC());
    }

    private Order place() {
        return orders.placeOrder(1, 1, Arrays.asList(new OrderRequestItem(1, 1)),
                new DeliveryAddress("Nablus", "Main 1", 2), OrderType.STANDARD, null);
    }

    @Test
    void appliesPeakAndDiscountStrategiesBeforeDeliveryFee() {
        orders.setPricingStrategy(new PeakHourPricingStrategy(1.25));
        orders.setDiscountStrategy(new PercentageDiscountStrategy(0.1));
        Order order = place();
        assertEquals(40, order.getSubtotal());
        assertEquals(9, order.getDeliveryFee());
        assertEquals(54, order.getTotalPrice());
    }

    @Test
    void appliesPromotionalPricingAndCustomDeliveryFee() {
        orders.setPricingStrategy(new PromotionalPricingStrategy(0.2));
        orders.setDeliveryFeeStrategy((distance, type) -> 3);
        assertEquals(35, place().getTotalPrice());
    }

    @Test
    void cashPaymentRecordsRejectionAndSuccess() {
        Order order = place();
        assertFalse(orders.processCashPayment(order.getId(), 10));
        assertEquals(PaymentStatus.REJECTED, order.getPaymentStatus());
        assertTrue(orders.processCashPayment(order.getId(), 49));
        assertEquals(PaymentStatus.PAID, order.getPaymentStatus());
        assertThrows(IllegalStateException.class,
                () -> orders.processCashPayment(order.getId(), 49));
    }

    @Test
    void cashPaymentRejectsAnIncorrectAmountEvenIfGatewayWouldAcceptIt() {
        Order order = place();
        PaymentGateway gateway = Mockito.mock(PaymentGateway.class);
        Mockito.when(gateway.processCash(order, 49.0009)).thenReturn(true);
        orders.setPaymentGateway(gateway);

        assertFalse(orders.processCashPayment(order.getId(), 49.0009));
        assertEquals(PaymentStatus.REJECTED, order.getPaymentStatus());
        Mockito.verifyNoInteractions(gateway);
    }
}
