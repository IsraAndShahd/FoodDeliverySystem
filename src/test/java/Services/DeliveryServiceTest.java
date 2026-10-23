package Services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import Domain.Order;
import Domain.Restaurant;

class DeliveryServiceTest {

    private final DeliveryService service = new DeliveryService();
    private final Restaurant restaurant = new Restaurant(1, "Burger House", true, 0, 0);

    @Test
    void feeIsBaseFeePlusPerKilometreCharge() {
        assertEquals(7.0, service.calculateDeliveryFee(10), 0.0001);
    }

    @Test
    void nonPositiveDistanceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateDeliveryFee(0));
    }

    @Test
    void orderInsideZoneIsAccepted() {
        assertTrue(service.isWithinDeliveryZone(new Order(1, "Rana", restaurant, 1, 25)));
    }

    @Test
    void orderOutsideZoneIsRejected() {
        assertFalse(service.isWithinDeliveryZone(new Order(1, "Rana", restaurant, 1, 25.5)));
    }
}
