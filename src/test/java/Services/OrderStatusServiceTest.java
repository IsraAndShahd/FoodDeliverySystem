package Services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Domain.CarDriver;
import Domain.Driver;
import Domain.Order;
import Domain.OrderStatus;
import Domain.Restaurant;
import Notification.CustomerNotification;
import Notification.InMemoryNotificationSender;
import java.util.ArrayList;

import Domain.MenuItem;
import Domain.OrderItem;

class OrderStatusServiceTest {

    private OrderStatusService service;
    private Order order;

    @BeforeEach
    void setUp() { 
        service = new OrderStatusService();
        Restaurant restaurant = new Restaurant(1, "Burger House", true, 0, 0);
        MenuItem menuItem = new MenuItem(1, 1, "Classic Burger", 5.5, true);
        ArrayList<OrderItem> orderItems = new ArrayList<OrderItem>();
        orderItems.add(new OrderItem(menuItem, 2));
        order = new Order(1, "Rana", restaurant, orderItems, 4);
    }

    @Test
    void followsFullLifecycle() {
        service.changeStatus(order, OrderStatus.CONFIRMED);
        service.changeStatus(order, OrderStatus.PREPARING);
        service.changeStatus(order, OrderStatus.READY);
        service.changeStatus(order, OrderStatus.OUT_FOR_DELIVERY);
        service.changeStatus(order, OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void skippingAStateIsRejected() {
        assertThrows(IllegalStateException.class,
                () -> service.changeStatus(order, OrderStatus.PREPARING));
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void goingBackwardsIsRejected() {
        service.changeStatus(order, OrderStatus.CONFIRMED);

        assertThrows(IllegalStateException.class,
                () -> service.changeStatus(order, OrderStatus.PENDING));
    }

    @Test
    void deliveredOrderCannotBeModified() {
        service.changeStatus(order, OrderStatus.CONFIRMED);
        service.changeStatus(order, OrderStatus.PREPARING);
        service.changeStatus(order, OrderStatus.READY);
        service.changeStatus(order, OrderStatus.OUT_FOR_DELIVERY);
        service.changeStatus(order, OrderStatus.DELIVERED);

        assertThrows(IllegalStateException.class,
                () -> service.changeStatus(order, OrderStatus.CANCELLED));
        assertTrue(service.getNextStatuses(OrderStatus.DELIVERED).isEmpty());
    }

    @Test
    void pendingOrderCanBeCancelled() {
        service.changeStatus(order, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void orderInPreparationCannotBeCancelled() {
        service.changeStatus(order, OrderStatus.CONFIRMED);
        service.changeStatus(order, OrderStatus.PREPARING);

        assertFalse(service.isValidTransition(order.getStatus(), OrderStatus.CANCELLED));
        assertThrows(IllegalStateException.class,
                () -> service.changeStatus(order, OrderStatus.CANCELLED));
    }

    @Test
    void driverBecomesAvailableWhenOrderIsDelivered() {
        Driver driver = new CarDriver(1, "Omar");
        driver.markBusy();
        order.assignDriver(driver);
        service.changeStatus(order, OrderStatus.CONFIRMED);
        service.changeStatus(order, OrderStatus.PREPARING);
        service.changeStatus(order, OrderStatus.READY);
        service.changeStatus(order, OrderStatus.OUT_FOR_DELIVERY);

        service.changeStatus(order, OrderStatus.DELIVERED);

        assertTrue(driver.isAvailable());
    }

    @Test
    void observersAreNotifiedOnStatusChange() {
        InMemoryNotificationSender sender = new InMemoryNotificationSender();
        order.addObserver(new CustomerNotification(sender));

        service.changeStatus(order, OrderStatus.CONFIRMED);

        assertEquals(1, sender.getMessages().size());
        assertTrue(sender.getMessages().get(0).contains("Confirmed"));
    }
}
