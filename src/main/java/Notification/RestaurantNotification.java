package Notification;

import Domain.Order;

/**
 * Tells the restaurant about every change to an order placed with it.
 */
public class RestaurantNotification implements OrderObserver {

    private final NotificationSender sender;

    public RestaurantNotification(NotificationSender sender) {
        this.sender = sender;
    }

    @Override
    public void onOrderChanged(Order order, String description) {
        sender.send("Restaurant " + order.getRestaurant().getName(),
                "Order #" + order.getId() + " " + description);
    }
}
