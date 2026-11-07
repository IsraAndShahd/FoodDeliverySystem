
package Strategy;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PromotionalPricingStrategyTest {

    @Test
    void testCalculatePromotionalFee() {
        PricingStrategy normal = new NormalPricingStrategy(2.0, 1.5);
        PromotionalPricingStrategy strategy = new PromotionalPricingStrategy(normal, 20.0);

        assertEquals(7.6, strategy.calculateDeliveryFee(5.0), 0.0001);
    }

    @Test
    void testInvalidDiscount() {
        PricingStrategy normal = new NormalPricingStrategy(2.0, 1.5);

        assertThrows(IllegalArgumentException.class, () -> {
            new PromotionalPricingStrategy(normal, 120.0);
        });
    }

    @Test
    void testNullPricingStrategy() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PromotionalPricingStrategy(null, 20.0);
        });
    }
}
