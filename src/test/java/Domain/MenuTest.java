package Domain;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;


import org.junit.jupiter.api.Test;

class MenuTest {

	@Test
	void testMenuCreation() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4 );
		Menu menu = new Menu(restaurant);
		
		assertEquals(restaurant, menu.getResturant());
	} 
	@Test
	void testAddItem() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4 );
		Menu menu = new Menu(restaurant);
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);

		menu.addItem(item);

		assertTrue(menu.getItems().contains(item));
	} 
	@Test 
	void testRemoveItem() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4 );
		Menu menu = new Menu(restaurant);
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		menu.addItem(item);
		menu.removeItem(item);
		
		assertFalse(menu.getItems().contains(item));
	} 
	

}
