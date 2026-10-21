package service;

import domain.Order;

public class CashPaymentGateway implements PaymentGateway {
    @Override
    public boolean processCash(Order order, double amount) {
        return order != null && Double.isFinite(amount) && amount >= 0
                && Math.abs(amount - order.getTotalPrice()) < 0.001;
    }
}
