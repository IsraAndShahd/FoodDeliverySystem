
package Domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class OrderItemTest {

	@Test
	void testOrderItemCreation() {
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		OrderItem orderItem = new OrderItem(item, 2);
		assertEquals(item, orderItem.getItem());
		assertEquals(2, orderItem.getQuantity());
	}

	@Test
	void testNullItem() {
		assertThrows(IllegalArgumentException.class, () -> {
			new OrderItem(null, 2);
		});
	}

	@Test
	void testInvalidQuantity() {
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		assertThrows(IllegalArgumentException.class, () -> {
			new OrderItem(item, 0);
		});
		assertThrows(IllegalArgumentException.class, () -> {
			new OrderItem(item, -2);
		});
	}

	@Test
	void testSubtotal() {
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		OrderItem orderItem = new OrderItem(item, 3);
		assertEquals(37.5, orderItem.getSubtotal());
	}

	@Test
	void testSubtotalWithOneItem() {
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		OrderItem orderItem = new OrderItem(item, 1);
		assertEquals(12.5, orderItem.getSubtotal());
	}

	@Test
	void testSubtotalWithZeroPrice() {
		MenuItem item = new MenuItem(3, 1, "wrap", 0.0, true);
		OrderItem orderItem = new OrderItem(item, 2);
		assertEquals(0.0, orderItem.getSubtotal());
	}
}
