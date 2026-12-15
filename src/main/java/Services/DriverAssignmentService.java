package Services;

import java.util.ArrayList;
import java.util.List;

import Domain.Driver;
import Domain.Order;
import Domain.OrderStatus;
import Persistence.DriverRepository;
import Strategy.DriverAssignmentStrategy;

/**
 * Assigns an eligible, available driver to an order using the selected strategy.
 */
public class DriverAssignmentService {

    private final DriverRepository driverRepository;
    private DriverAssignmentStrategy strategy;

    public DriverAssignmentService(DriverRepository driverRepository, DriverAssignmentStrategy strategy) {
        this.driverRepository = driverRepository;
        this.strategy = strategy;
    }

    public void setStrategy(DriverAssignmentStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Picks a driver for the order, marks them busy and records them on the order.
     *
     * @return the assigned driver
     * @throws IllegalStateException if the order already has a driver, is Delivered/Cancelled,
     *                               or no available driver can handle it
     */
    public Driver assign(Order order) {
        if (order.getDriver() == null) {
            if (order.getStatus() != OrderStatus.DELIVERED) {
                if (order.getStatus() != OrderStatus.CANCELLED) {
                    List<Driver> eligible = new ArrayList<Driver>();
                    for (Driver driver : driverRepository.findAvailable()) {
                        if (driver.canDeliver(order.getDeliveryDistanceKm(), order.getItemCount())) {
                            eligible.add(driver);
                        }
                    }
                    if (!eligible.isEmpty()) {
                        Driver chosen = strategy.selectDriver(eligible, order.getRestaurant());
                        chosen.markBusy();
                        order.assignDriver(chosen);
                        return chosen;
                    } else {
                        throw new IllegalStateException("No available driver can deliver order #" + order.getId());
                    }
                }
            }
            throw new IllegalStateException("Cannot assign a driver to a " + order.getStatus() + " order");
        } else {
            throw new IllegalStateException("Order #" + order.getId() + " already has a driver");
        }
    }
}
