package Persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Domain.MenuItem;


/**
 * In-memory store of menu items.
 */
public class MenuRepository {

    private final Map<Integer, MenuItem> items = new LinkedHashMap<Integer, MenuItem>();

    public void add(MenuItem item) {
        items.put(item.getId(), item);
    }

    public void remove(int id) {
        items.remove(id);
    } 

    public List<MenuItem> findByRestaurantId(int restaurantId) {
        List<MenuItem> result = new ArrayList<MenuItem>();
        for (MenuItem item : items.values()) {
            if (item.getRestaurantId() == restaurantId) {
                result.add(item);
            }
        }
        return result;
    }
    public MenuItem findById(int id) {
        return items.get(id);
    }

    public void removeByRestaurantId(int restaurantId) {
        for (MenuItem item : findByRestaurantId(restaurantId)) {
            items.remove(item.getId());
        }
    }

    /** @return an id not used by any stored item */
    public int nextId() {
        int max = 0;
        for (Integer id : items.keySet()) {
            max = Math.max(max, id);
        }
        return max + 1;
    }
}
