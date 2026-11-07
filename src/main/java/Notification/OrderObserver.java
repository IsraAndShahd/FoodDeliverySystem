package Notification;

import Domain.Order;

/**
 * Observer of an {@link Order}; called whenever the order's status or driver changes.
 */
public interface OrderObserver {

    /**
     * @param order       the order that changed
     * @param description short human-readable description of the change
     */
    void onOrderChanged(Order order, String description);
}
