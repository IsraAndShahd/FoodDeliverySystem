package Persistence;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import Domain.MenuItem;

class MenuRepositoryTest {

    @Test
    void testAddMenuItem() {
        MenuRepository menurepo = new MenuRepository();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        menurepo.add(item);
        assertEquals(item, menurepo.findById(1));
    }

    @Test
    void testFindById() {
        MenuRepository menurepo = new MenuRepository();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        menurepo.add(item);
        assertSame(item, menurepo.findById(1));
    }

    @Test
    void testMenuItemNotFound() {
        MenuRepository menurepo = new MenuRepository();
        assertNull(menurepo.findById(10));
    }

    @Test
    void testRemoveMenuItem() {
        MenuRepository menurepo = new MenuRepository();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        menurepo.add(item);
        menurepo.remove(1);
        assertNull(menurepo.findById(1));
    }

    @Test
    void testFindByRestaurantId() {
        MenuRepository menurepo = new MenuRepository();
        MenuItem item1 = new MenuItem(1, 1, "Pizza", 25.0, true);
        MenuItem item2 = new MenuItem(2, 1, "Burger", 20.0, true);
        MenuItem item3 = new MenuItem(3, 2, "Pasta", 30.0, true);

        menurepo.add(item1);
        menurepo.add(item2);
        menurepo.add(item3);

        List<MenuItem> items = menurepo.findByRestaurantId(1);

        assertEquals(2, items.size());
        assertTrue(items.contains(item1));
        assertTrue(items.contains(item2));
        assertFalse(items.contains(item3));
    }

    @Test
    void testRestaurantMenuNotFound() {
        MenuRepository menurepo = new MenuRepository();
        List<MenuItem> items = menurepo.findByRestaurantId(10);
        assertTrue(items.isEmpty());
    }

    @Test
    void testRemoveByRestaurantId() {
        MenuRepository menurepo = new MenuRepository();
        MenuItem item1 = new MenuItem(1, 1, "Pizza", 25.0, true);
        MenuItem item2 = new MenuItem(2, 1, "Burger", 20.0, true);
        MenuItem item3 = new MenuItem(3, 2, "Pasta", 30.0, true);

        menurepo.add(item1);
        menurepo.add(item2);
        menurepo.add(item3);

        menurepo.removeByRestaurantId(1);

        assertTrue(menurepo.findByRestaurantId(1).isEmpty());
        assertNull(menurepo.findById(1));
        assertNull(menurepo.findById(2));
        assertEquals(item3, menurepo.findById(3));

    }

    @Test
    void testNextIdEmptyRepository() {
        MenuRepository menurepo = new MenuRepository();
        assertEquals(1, menurepo.nextId());
    } 

    @Test
    void testNextIdAfterAddition() {
        MenuRepository menurepo = new MenuRepository();
        MenuItem item1 = new MenuItem(1, 1, "Pizza", 25.0, true);
        MenuItem item2 = new MenuItem(5, 1, "Burger", 20.0, true);

        menurepo.add(item1);
        menurepo.add(item2);
        assertEquals(6, menurepo.nextId());
    }

    @Test
    void testDuplicateMenuItemId() {
        MenuRepository menurepo = new MenuRepository();
        MenuItem item1 = new MenuItem(1, 1, "Pizza", 25.0, true);
        MenuItem item2 = new MenuItem(1, 1, "Burger", 20.0, true);
        menurepo.add(item1);
        menurepo.add(item2);
        assertSame(item2, menurepo.findById(1));
    }

    @Test
    void testRemoveNonExistingMenuItem() {
        MenuRepository menurepo = new MenuRepository();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        menurepo.add(item);
        menurepo.remove(10);
        assertEquals(item, menurepo.findById(1));
    }

}
