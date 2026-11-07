package Persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Domain.Restaurant;

/**
 * In-memory store of restaurants.
 */
public class RestaurantRepository {

    private final Map<Integer, Restaurant> restaurants = new LinkedHashMap<Integer, Restaurant>();

    public void add(Restaurant restaurant) {
        restaurants.put(restaurant.getId(), restaurant);
    }
 
    public void remove(int id) {
        restaurants.remove(id);
    }

    public Restaurant findById(int id) {
        return restaurants.get(id);
    }

    public List<Restaurant> findAll() {
        return new ArrayList<Restaurant>(restaurants.values());
    } 

    /** @return an id not used by any stored restaurant */
    public int nextId() {
        int max = 0;
        for (Integer id : restaurants.keySet()) {
            max = Math.max(max, id);
        }
        return max + 1; 
    }
    
}