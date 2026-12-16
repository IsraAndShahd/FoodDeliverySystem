
package Domain;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ScheduledOrderTest {

	private Clock deliveryClock() {
		Clock clock = mock(Clock.class);
		when(clock.instant()).thenReturn(Instant.parse("2026-12-15T10:00:00Z"));
		when(clock.getZone()).thenReturn(ZoneOffset.ofHours(2));
		return clock;
	}

	@Test
	void testDeliveryAtCurrentTimeIsRejected() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> items = new ArrayList<>();
		items.add(new OrderItem(new MenuItem(3, 1, "wrap", 12.5, true), 2));
		LocalDateTime noon = LocalDateTime.of(2026, 12, 15, 12, 0);
		Clock clock = deliveryClock();

		IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
				() -> new ScheduledOrder(2, "Isra", restaurant, items, 5.7, noon, clock));
		assertEquals("Scheduled delivery time must be in the future.", error.getMessage());
	}

	@Test
	void testDeliveryOneSecondLaterIsAccepted() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> items = new ArrayList<>();
		items.add(new OrderItem(new MenuItem(3, 1, "wrap", 12.5, true), 2));
		LocalDateTime delivery = LocalDateTime.of(2026, 12, 15, 12, 0, 1);

		ScheduledOrder order = new ScheduledOrder(2, "Isra", restaurant, items, 5.7, delivery, deliveryClock());
		assertEquals(delivery, order.getScheduledDeliveryTime());
	}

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
