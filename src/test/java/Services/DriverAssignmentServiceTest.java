package Services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Domain.BicycleDriver;
import Domain.CarDriver;
import Domain.Driver;
import Domain.DriverStatus;
import Domain.Order;
import Domain.Restaurant;
import Notification.DriverNotification;
import Notification.InMemoryNotificationSender;
import Persistence.DriverRepository;
import Strategy.FastestDriverStrategy;
import Strategy.NearestDriverStrategy;
import java.util.ArrayList;

import Domain.MenuItem;
import Domain.OrderItem;

class DriverAssignmentServiceTest {

    private DriverRepository repository;
    private Restaurant restaurant;
    private BicycleDriver bicycle;
    private CarDriver car;

    @BeforeEach
    void setUp() {
        repository = new DriverRepository();
        restaurant = new Restaurant(1, "Burger House", true, 0, 0);
        bicycle = new BicycleDriver(1, "Ali");
        bicycle.setLocation(1, 0);
        car = new CarDriver(2, "Omar");
        car.setLocation(2, 0);
        repository.add(bicycle);
        repository.add(car);
    }

    private Order order(double distanceKm, int items) {
        MenuItem menuItem = new MenuItem(1, restaurant.getId(), "Classic Burger", 5.5, true);
        ArrayList<OrderItem> orderItems = new ArrayList<OrderItem>();
        orderItems.add(new OrderItem(menuItem, items));
        return new Order(1, "Rana", restaurant, orderItems, distanceKm);
    }

    @Test
    void nearestStrategyPicksClosestDriver() {
        DriverAssignmentService service =
                new DriverAssignmentService(repository, new NearestDriverStrategy());

        assertSame(bicycle, service.assign(order(3, 2)));
    }

    @Test
    void fastestStrategyPicksQuickestDriver() {
        DriverAssignmentService service =
                new DriverAssignmentService(repository, new FastestDriverStrategy());

        assertSame(car, service.assign(order(3, 2)));
    }

    @Test
    void assignedDriverBecomesBusyAndIsRecordedOnOrder() {
        DriverAssignmentService service =
                new DriverAssignmentService(repository, new NearestDriverStrategy());
        Order order = order(3, 2);

        Driver driver = service.assign(order);

        assertEquals(DriverStatus.BUSY, driver.getStatus());
        assertSame(driver, order.getDriver());
    }

    @Test
    void onlyEligibleDriversAreConsidered() {
        DriverAssignmentService service =
                new DriverAssignmentService(repository, new NearestDriverStrategy());

        // 20 km is beyond the bicycle's range even though the bicycle is nearest
        assertSame(car, service.assign(order(20, 2)));
    }

    @Test
    void busyDriversAreSkipped() {
        bicycle.markBusy();
        DriverAssignmentService service =
                new DriverAssignmentService(repository, new NearestDriverStrategy());

        assertSame(car, service.assign(order(3, 2)));
    }

    @Test
    void assignmentIsRejectedWhenNoDriverIsAvailable() {
        bicycle.markBusy();
        car.markBusy();
        DriverAssignmentService service =
                new DriverAssignmentService(repository, new NearestDriverStrategy());

        assertThrows(IllegalStateException.class, () -> service.assign(order(3, 2)));
    }

    @Test
    void orderCannotBeAssignedTwice() {
        DriverAssignmentService service =
                new DriverAssignmentService(repository, new NearestDriverStrategy());
        Order order = order(3, 2);
        service.assign(order);

        assertThrows(IllegalStateException.class, () -> service.assign(order));
    }

    @Test
    void driverIsNotifiedOnceAssigned() {
        InMemoryNotificationSender sender = new InMemoryNotificationSender();
        Order order = order(3, 2);
        order.addObserver(new DriverNotification(sender));
        DriverAssignmentService service =
                new DriverAssignmentService(repository, new NearestDriverStrategy());

        service.assign(order);

        assertEquals(1, sender.getMessages().size());
        assertTrue(sender.getMessages().get(0).startsWith("Driver Ali"));
    }
}
