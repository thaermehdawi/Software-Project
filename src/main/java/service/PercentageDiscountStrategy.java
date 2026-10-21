package service;

public class PercentageDiscountStrategy implements DiscountStrategy {
    private final double rate;

    public PercentageDiscountStrategy(double rate) {
        if (!Double.isFinite(rate) || rate < 0 || rate > 1) {
            throw new IllegalArgumentException("Discount rate must be between zero and one");
        }
        this.rate = rate;
    }

    @Override
    public double discount(double pricedFood) { return pricedFood * rate; }
}
