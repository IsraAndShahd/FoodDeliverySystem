
package Services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import Domain.MenuItem;
import Domain.Order;
import Domain.OrderItem;
import Domain.Restaurant;
import Domain.StandardOrder;
import Strategy.PricingStrategy;

class PricingServiceTest {

    @Test
    void testCalculateDeliveryFee() {
        PricingService service = new PricingService();
        PricingStrategy strategy = mock(PricingStrategy.class);

        when(strategy.calculateDeliveryFee(5.0)).thenReturn(7.0);

        assertEquals(7.0, service.calculateDeliveryFee(5.0, strategy));
        verify(strategy).calculateDeliveryFee(5.0);
    }

    @Test
    void testFlatDeliveryFeeForZeroDistance() {
        PricingService service = new PricingService();
        PricingStrategy strategy = mock(PricingStrategy.class);

        assertEquals(2.49, service.calculateDeliveryFee(0.0, strategy));
        verifyNoInteractions(strategy);
    }

    @Test
    void testNegativeDeliveryDistance() {
        PricingService service = new PricingService();
        PricingStrategy strategy = mock(PricingStrategy.class);

        assertThrows(IllegalArgumentException.class, () -> {
            service.calculateDeliveryFee(-1.0, strategy);
        });
    }

    @Test
    void testNullPricingStrategy() {
        PricingService service = new PricingService();

        assertThrows(IllegalArgumentException.class, () -> {
            service.calculateDeliveryFee(5.0, null);
        });
    }

    @Test
    void testNegativeCalculatedFee() {
        PricingService service = new PricingService();
        PricingStrategy strategy = mock(PricingStrategy.class);

        when(strategy.calculateDeliveryFee(5.0)).thenReturn(-2.0);

        assertThrows(IllegalArgumentException.class, () -> {
            service.calculateDeliveryFee(5.0, strategy);
        });
    }

    @Test
    void testCalculateFinalBill() {
        PricingService service = new PricingService();
        PricingStrategy strategy = mock(PricingStrategy.class);
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));
        Order order = new StandardOrder(1, "Isra", restaurant, orderItems, 5.0);

        when(strategy.calculateDeliveryFee(5.0)).thenReturn(7.0);

        assertEquals(57.0, service.calculateFinalBill(order, 50.0, strategy));
        verify(strategy).calculateDeliveryFee(5.0);
    }

    @Test
    void testNullOrder() {
        PricingService service = new PricingService();
        PricingStrategy strategy = mock(PricingStrategy.class);

        assertThrows(IllegalArgumentException.class, () -> {
            service.calculateFinalBill(null, 50.0, strategy);
        });
    }

    @Test
    void testNegativeFoodSubtotal() {
        PricingService service = new PricingService();
        PricingStrategy strategy = mock(PricingStrategy.class);

        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));
        Order order = new StandardOrder(1, "Isra", restaurant, orderItems, 5.0);

        assertThrows(IllegalArgumentException.class, () -> {
            service.calculateFinalBill(order, -1.0, strategy);
        });
    }
}
