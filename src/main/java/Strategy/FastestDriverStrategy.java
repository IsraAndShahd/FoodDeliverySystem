package Strategy;

import java.util.List;

import Domain.Driver;
import Domain.Restaurant;

/**
 * Picks the driver who can reach the restaurant soonest, based on distance and average speed.
 */
public class FastestDriverStrategy implements DriverAssignmentStrategy {

    @Override
    public Driver selectDriver(List<Driver> eligibleDrivers, Restaurant restaurant) {
        Driver best = null;
        double bestHours = Double.MAX_VALUE;
        for (Driver driver : eligibleDrivers) {
            double distance = driver.distanceTo(restaurant.getLocationX(), restaurant.getLocationY());
            double hours = distance / driver.getAverageSpeedKmh();
            if (hours < bestHours) {
                bestHours = hours;
                best = driver;
            }
        }
        return best;
    }

    @Override
    public String getName() {
        return "Fastest Driver";
    }
}
