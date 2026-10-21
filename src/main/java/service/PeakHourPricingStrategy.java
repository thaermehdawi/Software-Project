package service;

public class PeakHourPricingStrategy implements PricingStrategy {
    private final double multiplier;

    public PeakHourPricingStrategy(double multiplier) {
        if (!Double.isFinite(multiplier) || multiplier < 1) {
            throw new IllegalArgumentException("Peak multiplier must be at least one");
        }
        this.multiplier = multiplier;
    }

    @Override
    public double price(double subtotal) { return subtotal * multiplier; }
}
