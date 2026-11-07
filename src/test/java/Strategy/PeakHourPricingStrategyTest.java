
package Strategy;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PeakHourPricingStrategyTest {

    @Test
    void testCalculatePeakHourFee() {
        PricingStrategy normal = new NormalPricingStrategy(2.0, 1.5);
        PeakHourPricingStrategy strategy = new PeakHourPricingStrategy(normal, 1.5);

        assertEquals(14.25, strategy.calculateDeliveryFee(5.0));
    }

    @Test
    void testInvalidMultiplier() {
        PricingStrategy normal = new NormalPricingStrategy(2.0, 1.5);

        assertThrows(IllegalArgumentException.class, () -> {
            new PeakHourPricingStrategy(normal, 0.5);
        });
    }

    @Test
    void testNullPricingStrategy() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PeakHourPricingStrategy(null, 1.5);
        });
    }
}
