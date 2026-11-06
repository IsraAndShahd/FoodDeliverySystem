package Domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RestaurantTest {

	@Test
	void testRestaurantCreation() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4 );
		
		assertEquals(1, restaurant.getId());
		assertEquals("Trio", restaurant.getName());
		assertEquals(true, restaurant.isOpen());
		assertEquals(2.5, restaurant.getLocationX());
		assertEquals(3.4, restaurant.getLocationY());	
	}
	@Test
	void testSetNameNotEmpty() {
		assertThrows(IllegalArgumentException.class, () -> {
			new Restaurant (1, null , true, 4.5, 3.5 );
		});
		assertThrows(IllegalArgumentException.class, () -> {
			new Restaurant (1, " " , true, 4.5, 3.5 );
		}); 
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4 );
		restaurant.setName("Trio Shawrma");
		assertEquals("Trio Shawrma", restaurant.getName());
	}
	@Test
	void testIsOpen() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4 );
		restaurant.setOpen(false);
		assertFalse(restaurant.isOpen());	
	}
	

	@Test
	void testSetLocation() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		restaurant.setLocation(32.2211, 35.2544);

		assertEquals(32.2211, restaurant.getLocationX());
		assertEquals(35.2544, restaurant.getLocationY());
	}

	@Test
	void testSetInvalidLocation() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);

		assertThrows(IllegalArgumentException.class, () -> {
			restaurant.setLocation(91, 35);
		});
		assertThrows(IllegalArgumentException.class, () -> {
			restaurant.setLocation(32, 181);
		});
		assertThrows(IllegalArgumentException.class, () -> {
			restaurant.setLocation(Double.NaN, 35);
		});
	}


}
