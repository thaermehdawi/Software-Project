package service;

public class NormalPricingStrategy implements PricingStrategy {
    @Override
    public double price(double subtotal) { return subtotal; }
}
