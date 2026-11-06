package Domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class OrderTest {

	@Test
	void testOrderCreation() {
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4 );
		Order order = new Order(2, "Isra", restaurant, orderItems, 5.7 );
		
		assertEquals(2, order.getId());
		assertEquals("Isra", order.getCustomerName());
		assertEquals(restaurant, order.getRestaurant());
		assertEquals(orderItems, order.getOrderItems());
		assertEquals(5.7, order.getDeliveryDistanceKm());
	}
	@Test
	void testEmptyRestaurantName() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Restaurant(1, null , true, 2.5, 3.4 );
		});
	}
	@Test
	void testNullCustomertName() {
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4 );
		assertThrows(IllegalArgumentException.class, () -> {
			new Order(2, " ", restaurant, orderItems, 5.7 );
		});
		assertThrows(IllegalArgumentException.class, () -> {
			new Order(2, null, restaurant, orderItems, 5.7 );
		});
	}
	@Test
	void testNullOrUnavailableItem() {
		assertThrows(IllegalArgumentException.class, () -> {
			new MenuItem (1, 2, null, 4.5, true);
		});
		/*assertThrows(IllegalArgumentException.class, () -> {
			new MenuItem(3, 1, "wrap", 12.5, false);
		});*/
	}
	

}
