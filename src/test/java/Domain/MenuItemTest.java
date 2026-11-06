package Domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MenuItemTest {

	@Test
	void testMenuItemCreation() {
		
		MenuItem item = new MenuItem(1, 2, "wrap", 4.5, true);
		assertEquals("wrap", item.getName());
		assertEquals(1, item.getId());
		assertEquals(4.5, item.getPrice());
		assertEquals(true, item.isAvailable());
		assertEquals(2, item.getRestaurantId());
		
	}
	@Test
	void testEmptyMenuItemName() {
		 
		assertThrows(IllegalArgumentException.class, () -> {
			new MenuItem (1, 2, null, 4.5, true);
		});
	} 
	@Test 
	void testNegativePrice() {
		assertThrows(IllegalArgumentException.class, () -> {
			new MenuItem (1, 2, "wrap ", -4.5, true);
		});
	}
	@Test
	void testSetAvailable() {
		MenuItem item = new MenuItem(1, 2, "wrap", 4.5, true);
		item.setAvailable(false);
		assertFalse(item.isAvailable());
	}
	@Test
	void testsSetPrice() {
		MenuItem item = new MenuItem(1, 2, "wrap", 4.5, true);
		item.setPrice(6.7);
		assertEquals(6.7, item.getPrice());
	}

} 
