package service;

import domain.Driver;
import domain.Order;
import java.util.Comparator;
import java.util.List;

public interface DriverSelectionStrategy {
    Comparator<Driver> ranking();

    default Driver select(List<Driver> drivers, Order order) {
        if (drivers == null) {
            throw new IllegalArgumentException("Driver list is required");
        }
        return drivers.stream().filter(driver -> driver != null && driver.isEligible(order))
                .min(ranking().thenComparingInt(Driver::getId))
                .orElseThrow(() -> new IllegalStateException("No eligible driver is available"));
    }
}
