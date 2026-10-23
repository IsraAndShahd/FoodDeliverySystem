package Notification;

import Domain.Order;

/**
 * Tells the customer about every change to their order.
 */
public class CustomerNotification implements OrderObserver {

    private final NotificationSender sender;

    public CustomerNotification(NotificationSender sender) {
        this.sender = sender;
    }

    @Override
    public void onOrderChanged(Order order, String description) {
        sender.send("Customer " + order.getCustomerName(),
                "Order #" + order.getId() + " " + description);
    }
}
