
package Strategy;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class NormalPricingStrategyTest {

    @Test
    void testCalculateDeliveryFee() {
        NormalPricingStrategy strategy = new NormalPricingStrategy(2.0, 1.5);

        assertEquals(9.5, strategy.calculateDeliveryFee(5.0));
    }

    @Test
    void testInvalidBaseFee() {
        assertThrows(IllegalArgumentException.class, () -> {
            new NormalPricingStrategy(-1.0, 1.5);
        });
    }

    @Test
    void testInvalidDeliveryDistance() {
        NormalPricingStrategy strategy = new NormalPricingStrategy(2.0, 1.5);

        assertThrows(IllegalArgumentException.class, () -> {
            strategy.calculateDeliveryFee(-5.0);
        });
    }
}
