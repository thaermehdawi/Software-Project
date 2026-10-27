package service;

import domain.Order;

public class CashPaymentGateway implements PaymentGateway {
    @Override
    public boolean processCash(Order order, double amount) {
        return order != null && Double.isFinite(amount)
                && Double.compare(amount, order.getTotalPrice()) == 0;
    }
}
