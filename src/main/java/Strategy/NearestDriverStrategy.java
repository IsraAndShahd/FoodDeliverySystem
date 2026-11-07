package Strategy;

import java.util.List;

import Domain.Driver;
import Domain.Restaurant;

/**
 * Picks the driver physically closest to the restaurant.
 */
public class NearestDriverStrategy implements DriverAssignmentStrategy {

    @Override
    public Driver selectDriver(List<Driver> eligibleDrivers, Restaurant restaurant) {
        Driver best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Driver driver : eligibleDrivers) {
            double distance = driver.distanceTo(restaurant.getLocationX(), restaurant.getLocationY());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = driver;
            }
        }
        return best;
    }

    @Override
    public String getName() {
        return "Nearest Driver";
    }
}
