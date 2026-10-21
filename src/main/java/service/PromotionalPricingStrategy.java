package service;

public class PromotionalPricingStrategy implements PricingStrategy {
    private final double discountRate;

    public PromotionalPricingStrategy(double discountRate) {
        if (!Double.isFinite(discountRate) || discountRate < 0 || discountRate > 1) {
            throw new IllegalArgumentException("Discount rate must be between zero and one");
        }
        this.discountRate = discountRate;
    }

    @Override
    public double price(double subtotal) { return subtotal * (1 - discountRate); }
}
