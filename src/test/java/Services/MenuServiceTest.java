package Services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import Domain.MenuItem;
import Domain.Restaurant;
import Persistence.MenuRepository;
import Persistence.RestaurantRepository;

class MenuServiceTest {

    @Test
    void testNullMenuRepository() {
        RestaurantRepository restrepo = mock(RestaurantRepository.class);

        assertThrows(IllegalArgumentException.class, () -> {
            new MenuService(null, restrepo);
        });
    }

    @Test
    void testNullRestaurantRepository() {
        MenuRepository menurepo = mock(MenuRepository.class);

        assertThrows(IllegalArgumentException.class, () -> {
            new MenuService(menurepo, null);
        });
    }

    @Test
    void testGetMenuItems() {
        MenuRepository menurepo = mock(MenuRepository.class);
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        MenuService service = new MenuService(menurepo, restrepo);
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<MenuItem> items = new ArrayList<MenuItem>();
        items.add(new MenuItem(1, 1, "Pizza", 25.0, true));
        items.add(new MenuItem(2, 1, "Burger", 20.0, false));

        when(restrepo.findById(1)).thenReturn(restaurant);
        when(menurepo.findByRestaurantId(1)).thenReturn(items);

        assertEquals(items, service.getMenuItems(1));
        verify(restrepo).findById(1);
        verify(menurepo).findByRestaurantId(1);
    }

    @Test
    void testGetMenuItemsForMissingRestaurant() {
        MenuRepository menurepo = mock(MenuRepository.class);
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        MenuService service = new MenuService(menurepo, restrepo);

        assertThrows(IllegalArgumentException.class, () -> {
            service.getMenuItems(10);
        });

        verify(menurepo, never()).findByRestaurantId(10);
    }

    @Test
    void testGetAvailableItems() {
        MenuRepository menurepo = mock(MenuRepository.class);
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        MenuService service = new MenuService(menurepo, restrepo);
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        MenuItem available = new MenuItem(1, 1, "Pizza", 25.0, true);
        MenuItem unavailable = new MenuItem(2, 1, "Burger", 20.0, false);
        List<MenuItem> items = new ArrayList<MenuItem>();
        items.add(available);
        items.add(unavailable);

        when(restrepo.findById(1)).thenReturn(restaurant);
        when(menurepo.findByRestaurantId(1)).thenReturn(items);

        List<MenuItem> result = service.getAvailableItems(1);

        assertEquals(1, result.size());
        assertTrue(result.contains(available));
        assertFalse(result.contains(unavailable));
    }


    @Test
    void testAddItem() {
        MenuRepository menurepo = mock(MenuRepository.class);
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        MenuService service = new MenuService(menurepo, restrepo);
        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);

        when(restrepo.findById(1)).thenReturn(restaurant);
        when(menurepo.nextId()).thenReturn(5);

        MenuItem item = service.addItem(1, "Pizza", 25.0);

        assertEquals(5, item.getId());
        assertEquals(1, item.getRestaurantId());
        assertEquals("Pizza", item.getName());
        assertEquals(25.0, item.getPrice());
        assertTrue(item.isAvailable());
        verify(menurepo).add(item);
    }

    @Test
    void testAddItemToMissingRestaurant() {
        MenuRepository menurepo = mock(MenuRepository.class);
        RestaurantRepository restrepo = mock(RestaurantRepository.class);
        MenuService service = new MenuService(menurepo, restrepo);

        assertThrows(IllegalArgumentException.class, () -> {
            service.addItem(10, "Pizza", 25.0);
        });

        verify(menurepo, never()).add(any(MenuItem.class));
    }

    @Test
    void testUpdateItemPrice() {
        MenuRepository menurepo = mock(MenuRepository.class);
        MenuService service = new MenuService(menurepo, mock(RestaurantRepository.class));
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);

        when(menurepo.findById(1)).thenReturn(item);

        service.updateItemPrice(1, 30.0);

        assertEquals(30.0, item.getPrice());
        verify(menurepo).findById(1);
    }

    @Test
    void testUpdatePriceForMissingItem() {
        MenuRepository menurepo = mock(MenuRepository.class);
        MenuService service = new MenuService(menurepo, mock(RestaurantRepository.class));

        assertThrows(IllegalArgumentException.class, () -> {
            service.updateItemPrice(10, 30.0);
        });
    }


    @Test
    void testUpdateItemAvailability() {
        MenuRepository menurepo = mock(MenuRepository.class);
        MenuService service = new MenuService(menurepo, mock(RestaurantRepository.class));
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);

        when(menurepo.findById(1)).thenReturn(item);

        service.updateItemAvailability(1, false);

        assertFalse(item.isAvailable());
        verify(menurepo).findById(1);
    }


    @Test
    void testRemoveItem() {
        MenuRepository menurepo = mock(MenuRepository.class);
        MenuService service = new MenuService(menurepo, mock(RestaurantRepository.class));
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);

        when(menurepo.findById(1)).thenReturn(item);

        service.removeItem(1);

        verify(menurepo).findById(1);
        verify(menurepo).remove(1);
    }


}
