package domain;

/** A delivery destination and its measured distance from the restaurant. */
public final class DeliveryAddress {
    /** City used to check the restaurant's delivery zone. */
    private final String city;
    /** Street and building information needed by the driver. */
    private final String street;
    /** Route distance from the restaurant in kilometres. */
    private final double distanceKm;

    /** Creates a destination with a finite, non-negative route distance. */
    public DeliveryAddress(String city, String street, double distanceKm) {
        if (city == null || city.trim().isEmpty()
                || street == null || street.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery address requires a city and street");
        }
        if (!Double.isFinite(distanceKm) || distanceKm < 0) {
            throw new IllegalArgumentException("Delivery distance must be finite and non-negative");
        }
        this.city = city.trim();
        this.street = street.trim();
        this.distanceKm = distanceKm;
    }

    /** Returns the city where the order will be delivered. */
    public String getCity() { return city; }

    /** Returns the street and building information. */
    public String getStreet() { return street; }

    /** Returns the measured route distance in kilometres. */
    public double getDistanceKm() { return distanceKm; }
}
