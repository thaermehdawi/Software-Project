package service;

import domain.Driver;
import java.util.Comparator;

public class FastestDriverStrategy implements DriverSelectionStrategy {
    @Override
    public Comparator<Driver> ranking() {
        return Comparator.comparingInt(Driver::getEstimatedDeliveryMinutes);
    }
}
