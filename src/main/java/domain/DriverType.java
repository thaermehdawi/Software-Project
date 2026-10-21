package domain;

public enum DriverType {
    BICYCLE(5, 4),
    MOTORCYCLE(15, 8),
    CAR(50, 20),
    ELECTRIC_VEHICLE(30, 12);

    private final double maximumDistanceKm;
    private final int maximumItems;

    DriverType(double maximumDistanceKm, int maximumItems) {
        this.maximumDistanceKm = maximumDistanceKm;
        this.maximumItems = maximumItems;
    }

    public double getMaximumDistanceKm() { return maximumDistanceKm; }
    public int getMaximumItems() { return maximumItems; }
}
