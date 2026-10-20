package Notification;

import Domain.Order;

/**
 * Tells the assigned driver about changes to their order. Does nothing while no driver is assigned.
 */
public class DriverNotification implements OrderObserver {

    private final NotificationSender sender;

    public DriverNotification(NotificationSender sender) {
        this.sender = sender;
    }

    @Override
    public void onOrderChanged(Order order, String description) {
        if (order.getDriver() == null) {
            return;
        }
        sender.send("Driver " + order.getDriver().getName(),
                "Order #" + order.getId() + " " + description);
    }
}
