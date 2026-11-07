
package Strategy;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ExpressDeliveryPricingStrategyTest {

    @Test
    void testCalculateExpressDeliveryFee() {
        PricingStrategy normal = new NormalPricingStrategy(2.0, 1.5);
        ExpressDeliveryPricingStrategy strategy = new ExpressDeliveryPricingStrategy(normal, 3.0);

        assertEquals(12.5, strategy.calculateDeliveryFee(5.0));
    }

    @Test
    void testInvalidAdditionalFee() {
        PricingStrategy normal = new NormalPricingStrategy(2.0, 1.5);

        assertThrows(IllegalArgumentException.class, () -> {
            new ExpressDeliveryPricingStrategy(normal, -2.0);
        });
    }

    @Test
    void testNullPricingStrategy() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ExpressDeliveryPricingStrategy(null, 3.0);
        });
    }
}
