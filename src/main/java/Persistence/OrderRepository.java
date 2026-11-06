package Persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Domain.Order;

/**
 * In-memory store of orders.
 */
public class OrderRepository {

    private final Map<Integer, Order> orders = new LinkedHashMap<Integer, Order>();

    public void add(Order order) {
        orders.put(order.getId(), order);
    }

    public Order findById(int id) {
        return orders.get(id);
    }

    public List<Order> findAll() {
        return new ArrayList<Order>(orders.values());
    }

    /** @return an id not used by any stored order */
    public int nextId() {
        int max = 0;
        for (Integer id : orders.keySet()) {
            max = Math.max(max, id);
        }
        return max + 1;
    }
}
 