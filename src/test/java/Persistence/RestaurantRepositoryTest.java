package Persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import Domain.Restaurant;

class RestaurantRepositoryTest {

	@Test
	void testrestaurantAddition() {
		RestaurantRepository restrepo = new RestaurantRepository();
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		restrepo.add(restaurant);
		assertEquals(restaurant, restrepo.findById(1));
	} 
	
	@Test
	void testRestaurantRemoval() {
		RestaurantRepository restrepo = new RestaurantRepository();
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		restrepo.add(restaurant);
		restrepo.remove(1);
	}
	
	@Test
	void testFindRestaurantById() {
		RestaurantRepository restrepo = new RestaurantRepository();
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		restrepo.add(restaurant);
		restrepo.findById(1);
		assertEquals(restaurant, restrepo.findById(1));
	}
	
	@Test
	void testFindAllRestaurants() {
		RestaurantRepository restrepo = new RestaurantRepository();
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		Restaurant restaurant1 = new Restaurant(2, "Trio", true, 2.7, 3.4);
		restrepo.add(restaurant);
	    restrepo.add(restaurant1);
		List<Restaurant> restaurants = restrepo.findAll();
		
		assertTrue(restaurants.contains(restaurant));
		assertTrue(restaurants.contains(restaurant1));
	}
	
	@Test
	void testNextId() {
		RestaurantRepository restrepo = new RestaurantRepository();
		assertEquals(1, restrepo.nextId());

	}
}
