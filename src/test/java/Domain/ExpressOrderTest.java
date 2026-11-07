
package Domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ExpressOrderTest {

    @Test
    void testExpressOrderCreation() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));
        ExpressOrder order = new ExpressOrder(1, "Isra", restaurant, orderItems, 5.7, 10.0);

        assertEquals(1, order.getId());
        assertEquals("Isra", order.getCustomerName());
        assertEquals(restaurant, order.getRestaurant());
        assertEquals(orderItems, order.getOrderItems());
        assertEquals(5.7, order.getDeliveryDistanceKm());
        assertEquals(10.0, order.getAdditionalDeliveryFee());

    }

    @Test
    void testNegativeAdditionalDeliveryFee() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));
        assertThrows(IllegalArgumentException.class, () -> {
            new ExpressOrder(1, "Isra", restaurant, orderItems, 5.7, -10.0);
        });
    }

    @Test
    void testZeroAdditionalDeliveryFee() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));
        assertThrows(IllegalArgumentException.class, () -> {
            new ExpressOrder(1, "Isra", restaurant, orderItems, 5.7, 0.0);
        });
    }

    @Test
    void testInvalidAdditionalDeliveryFee() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));
        assertThrows(IllegalArgumentException.class, () -> {
            new ExpressOrder(1, "Isra", restaurant, orderItems, 5.7, Double.NaN);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new ExpressOrder(1, "Isra", restaurant, orderItems, 5.7, Double.POSITIVE_INFINITY);
        });

    }

    @Test
    void testExpressOrderSubtotal() {
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 2));
        ExpressOrder order = new ExpressOrder(1, "Isra", restaurant, orderItems, 5.7, 10.0);
        assertEquals(50.0, order.calculateSubtotal());
        assertEquals(2, order.getItemCount());
        assertEquals(10.0, order.getAdditionalDeliveryFee());

    }

}
