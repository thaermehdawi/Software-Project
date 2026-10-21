package service;

import domain.Order;

public interface PaymentGateway {
    boolean processCash(Order order, double amount);
}
