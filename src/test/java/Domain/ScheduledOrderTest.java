
package Domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ScheduledOrderTest {

	@Test
	void testScheduledOrderCreation() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		orderItems.add(new OrderItem(item, 2));

		LocalDateTime deliveryTime = LocalDateTime.now().plusDays(2);
		ScheduledOrder order = new ScheduledOrder(2, "Isra", restaurant, orderItems, 5.7, deliveryTime);

		assertEquals(2, order.getId());
		assertEquals("Isra", order.getCustomerName());
		assertEquals(restaurant, order.getRestaurant());
		assertEquals(orderItems, order.getOrderItems());
		assertEquals(5.7, order.getDeliveryDistanceKm());
		assertEquals(deliveryTime, order.getScheduledDeliveryTime());
	}

	@Test
	void testNullScheduledDeliveryTime() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		assertThrows(IllegalArgumentException.class, () -> {
			new ScheduledOrder(2, "Isra", restaurant, orderItems, 5.7, null);
		});
	}

	@Test
	void testPastScheduledDeliveryTime() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		LocalDateTime deliveryTime = LocalDateTime.now().minusDays(1);
		assertThrows(IllegalArgumentException.class, () -> {
			new ScheduledOrder(2, "Isra", restaurant, orderItems, 5.7, deliveryTime);
		});
	}

	@Test
	void testScheduledOrderSubtotal() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		orderItems.add(new OrderItem(item, 2));
		LocalDateTime deliveryTime = LocalDateTime.now().plusDays(2);
		ScheduledOrder order = new ScheduledOrder(2, "Isra", restaurant, orderItems, 5.7, deliveryTime);
		assertEquals(25.0, order.calculateSubtotal());
		assertEquals(2, order.getItemCount());

	}

}
