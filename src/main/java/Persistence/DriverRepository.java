package Persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Domain.Driver;

/**
 * In-memory store of drivers.
 */
public class DriverRepository {

    private final Map<Integer, Driver> drivers = new LinkedHashMap<Integer, Driver>();

    public void add(Driver driver) {
        drivers.put(driver.getId(), driver);
    }

    public void remove(int id) {
        drivers.remove(id);
    }

    public Driver findById(int id) {
        return drivers.get(id);
    }

    public List<Driver> findAll() {
        return new ArrayList<Driver>(drivers.values());
    }

    public List<Driver> findAvailable() {
        List<Driver> available = new ArrayList<Driver>();
        for (Driver driver : drivers.values()) {
            if (driver.isAvailable()) {
                available.add(driver);
            }
        }
        return available;
    }

    /** @return an id not used by any stored driver */
    public int nextId() {
        int max = 0;
        for (Integer id : drivers.keySet()) {
            max = Math.max(max, id);
        }
        return max + 1;
    }
}
