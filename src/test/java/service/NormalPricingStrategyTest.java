package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class NormalPricingStrategyTest {

    @Test
    void testNormalPrice() {

        NormalPricingStrategy strategy = new NormalPricingStrategy();

        double result = strategy.price(100.0);

        assertEquals(100.0, result, 0.001);
    }

    @Test
    void testZeroPrice() {

        NormalPricingStrategy strategy = new NormalPricingStrategy();

        double result = strategy.price(0.0);

        assertEquals(0.0, result, 0.001);
    }
}