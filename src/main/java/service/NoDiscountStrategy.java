package service;

public class NoDiscountStrategy implements DiscountStrategy {
    @Override
    public double discount(double pricedFood) { return 0; }
}
