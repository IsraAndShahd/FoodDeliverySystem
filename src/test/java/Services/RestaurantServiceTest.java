package Services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import Domain.Restaurant;
import Persistence.RestaurantRepository;

class RestaurantServiceTest {

    @Test
    void testNullRestaurantRepository() {
        assertThrows(IllegalArgumentException.class, () -> {
            new RestaurantService(null);
        });
    }

    @Test
    void testGetAllRestaurants() {
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        RestaurantService service = new RestaurantService(restrepo);
        List<Restaurant> restaurants = new ArrayList<Restaurant>();
        restaurants.add(new Restaurant(1, "Trio", true, 2.5, 3.4));
        restaurants.add(new Restaurant(2, "Pizza House", false, 2.7, 3.6));

        when(restrepo.findAll()).thenReturn(restaurants);

        assertEquals(restaurants, service.getAllRestaurants());
        verify(restrepo).findAll();
    }


    @Test
    void testFindRestaurantById() {
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        RestaurantService service = new RestaurantService(restrepo);
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);

        when(restrepo.findById(1)).thenReturn(restaurant);

        assertSame(restaurant, service.findRestaurantById(1));
        verify(restrepo).findById(1);
    }


    @Test
    void testAddRestaurant() {
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        RestaurantService service = new RestaurantService(restrepo);

        when(restrepo.nextId()).thenReturn(1);

        Restaurant restaurant = service.addRestaurant("Trio", true, 2.5, 3.4);

        assertEquals(1, restaurant.getId());
        assertEquals("Trio", restaurant.getName());
        verify(restrepo).nextId();
        verify(restrepo).add(restaurant);
    }


    @Test
    void testUpdateRestaurantName() {
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        RestaurantService service = new RestaurantService(restrepo);
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);

        when(restrepo.findById(1)).thenReturn(restaurant);

        service.updateRestaurantName(1, "Pizza House");

        assertEquals("Pizza House", restaurant.getName());
        verify(restrepo).findById(1);
    }

    @Test
    void testUpdateNameForMissingRestaurant() {
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        RestaurantService service = new RestaurantService(restrepo);

        assertThrows(IllegalArgumentException.class, () -> {
            service.updateRestaurantName(10, "Pizza House");
        });
    }

    @Test
    void testUpdateRestaurantStatus() {
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        RestaurantService service = new RestaurantService(restrepo);
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);

        when(restrepo.findById(1)).thenReturn(restaurant);

        service.updateRestaurantStatus(1, false);

        assertFalse(restaurant.isOpen());
        verify(restrepo).findById(1);
    }


    @Test
    void testRemoveRestaurant() {
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        RestaurantService service = new RestaurantService(restrepo);
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);

        when(restrepo.findById(1)).thenReturn(restaurant);

        service.removeRestaurant(1);

        verify(restrepo).findById(1);
        verify(restrepo).remove(1);
    }


}
