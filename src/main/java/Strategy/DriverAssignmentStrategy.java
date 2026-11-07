package Strategy;

import java.util.List;

import Domain.Driver;
import Domain.Restaurant;

/**
 * Chooses which driver should take an order from a list of already eligible drivers.
 */
public interface DriverAssignmentStrategy {

    /**
     * @param eligibleDrivers available drivers able to handle the order, never empty
     * @param restaurant      the restaurant the order is picked up from
     * @return the chosen driver
     */
    Driver selectDriver(List<Driver> eligibleDrivers, Restaurant restaurant);

    /** @return a short name shown to the manager, e.g. "Nearest Driver" */
    String getName();
}
