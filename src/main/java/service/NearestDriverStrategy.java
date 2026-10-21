package service;

import domain.Driver;
import java.util.Comparator;

public class NearestDriverStrategy implements DriverSelectionStrategy {
    @Override
    public Comparator<Driver> ranking() {
        return Comparator.comparingDouble(Driver::getDistanceToRestaurantKm);
    }
}
