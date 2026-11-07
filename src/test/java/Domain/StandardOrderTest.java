
package Domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class StandardOrderTest {

	@Test
	void testStandardOrderCreation() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		orderItems.add(new OrderItem(item, 2));
		StandardOrder order = new StandardOrder(2, "Isra", restaurant, orderItems, 5.7);

		assertEquals(2, order.getId());
		assertEquals("Isra", order.getCustomerName());
		assertEquals(restaurant, order.getRestaurant());
		assertEquals(orderItems, order.getOrderItems());
		assertEquals(5.7, order.getDeliveryDistanceKm());
		assertEquals(OrderStatus.PENDING, order.getStatus());
	}

	@Test
	void testStandardOrderSubtotal() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		MenuItem item1 = new MenuItem(3, 1, "wrap", 12.5, true);
		MenuItem item2 = new MenuItem(4, 1, "burger", 20.0, true);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		orderItems.add(new OrderItem(item1, 2));
		orderItems.add(new OrderItem(item2, 1));
		StandardOrder order = new StandardOrder(2, "Isra", restaurant, orderItems, 5.7);
		assertEquals(45.0, order.calculateSubtotal());
		assertEquals(3, order.getItemCount());
	}

	@Test
	void testNullRestaurant() {
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		assertThrows(IllegalArgumentException.class, () -> {
			new StandardOrder(2, "Isra", null, orderItems, 5.7);
		});
	}

	@Test
	void testNegativeDeliveryDistance() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		assertThrows(IllegalArgumentException.class, () -> {
			new StandardOrder(2, "Isra", restaurant, orderItems, -5.7);
		});

	}

}
