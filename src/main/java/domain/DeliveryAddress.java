package domain;

import java.io.Serializable;

/**
 * A delivery destination and its measured route distance from the restaurant.
 * The address is immutable after construction.
 */
public final class DeliveryAddress implements Serializable {
    private static final long serialVersionUID = 1L;
    /** City used to check the restaurant's delivery zone. */
    private final String city;
    /** Street and building information needed by the driver. */
    private final String street;
    /** Route distance from the restaurant in kilometres. */
    private final double distanceKm;

    /**
     * Creates a destination with a finite, non-negative route distance.
     *
     * @param city the delivery city
     * @param street the street and building information
     * @param distanceKm the route distance from the restaurant in kilometres
     * @throws IllegalArgumentException if the address is blank or the distance is invalid
     */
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

    /**
     * Returns the city where the order will be delivered.
     *
     * @return the delivery city
     */
    public String getCity() { return city; }

    /**
     * Returns the street and building information.
     *
     * @return the street and building information
     */
    public String getStreet() { return street; }

    /**
     * Returns the measured route distance in kilometres.
     *
     * @return the route distance in kilometres
     */
    public double getDistanceKm() { return distanceKm; }
}
