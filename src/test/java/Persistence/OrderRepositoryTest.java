
package Persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import Domain.*;

class OrderRepositoryTest {

    @Test
    void testAddOrder() {
        OrderRepository repo = new OrderRepository();

        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 1));

        Order order = new StandardOrder(1, "Isra", restaurant, orderItems, 5.7);

        repo.add(order);

        assertSame(order, repo.findById(1));
    }

    @Test
    void testFindOrderById() {
        OrderRepository repo = new OrderRepository();

        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 1));

        Order order = new StandardOrder(1, "Isra", restaurant, orderItems, 5.7);

        repo.add(order);

        assertEquals(1, repo.findById(1).getId());
    }

    @Test
    void testFindNonexistentOrder() {
        OrderRepository repo = new OrderRepository();

        assertNull(repo.findById(10));
    }

    @Test
    void testFindAllOrders() {
        OrderRepository repo = new OrderRepository();

        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 1));

        Order order1 = new StandardOrder(1, "Isra", restaurant, orderItems, 5.7);
        Order order2 = new StandardOrder(2, "Sara", restaurant, orderItems, 3.0);

        repo.add(order1);
        repo.add(order2);

        assertEquals(2, repo.findAll().size());
        assertTrue(repo.findAll().contains(order1));
        assertTrue(repo.findAll().contains(order2));
    }

    @Test
    void testNextId() {
        OrderRepository repo = new OrderRepository();

        assertEquals(1, repo.nextId());

        Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
        orderItems.add(new OrderItem(item, 1));

        Order order = new StandardOrder(5, "Isra", restaurant, orderItems, 5.7);

        repo.add(order);

        assertEquals(6, repo.nextId());
    }
}
