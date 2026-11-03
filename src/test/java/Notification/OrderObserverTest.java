package Notification;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Domain.CarDriver;
import Domain.Order;
import Domain.OrderStatus;
import Domain.Restaurant;
import Services.OrderStatusService;
import java.util.ArrayList;

import Domain.MenuItem;
import Domain.OrderItem;

class OrderObserverTest {

    private NotificationSender sender;
    private Order order;

    @BeforeEach
    void setUp() {
        sender = mock(NotificationSender.class);
        Restaurant restaurant = new Restaurant(1, "Burger House", true, 0, 0);
        MenuItem burger = new MenuItem(1, 1, "Classic Burger", 5.5, true);
        ArrayList<OrderItem> orderItems = new ArrayList<OrderItem>();
        orderItems.add(new OrderItem(burger, 2));
        order = new Order(7, "Rana", restaurant, orderItems, 4);
    }

    @Test
    void customerIsToldWhenStatusChanges() {
        order.addObserver(new CustomerNotification(sender));

        new OrderStatusService().changeStatus(order, OrderStatus.CONFIRMED);

        verify(sender).send("Customer Rana", "Order #7 status changed to Confirmed");
    }

    @Test
    void restaurantIsToldWhenStatusChanges() {
        order.addObserver(new RestaurantNotification(sender));

        new OrderStatusService().changeStatus(order, OrderStatus.CONFIRMED);

        verify(sender).send("Restaurant Burger House", "Order #7 status changed to Confirmed");
    }

    @Test
    void driverIsToldWhenAssigned() {
        order.addObserver(new DriverNotification(sender));

        order.assignDriver(new CarDriver(1, "Omar"));

        verify(sender).send("Driver Omar", "Order #7 driver Omar assigned");
    }

    @Test
    void driverIsNotToldWhileNoDriverIsAssigned() {
        order.addObserver(new DriverNotification(sender));

        new OrderStatusService().changeStatus(order, OrderStatus.CONFIRMED);

        verifyNoInteractions(sender);
    }

    @Test
    void invalidTransitionSendsNothing() {
        order.addObserver(new CustomerNotification(sender));

        try {
            new OrderStatusService().changeStatus(order, OrderStatus.DELIVERED);
        } catch (IllegalStateException expected) {
            // the order must stay untouched and nobody is notified
        }

        verifyNoInteractions(sender);
    }
}
