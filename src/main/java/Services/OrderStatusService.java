package Services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import Domain.Order;
import Domain.OrderStatus;

/**
 * Enforces the order lifecycle:
 * Pending → Confirmed → Preparing → Ready → Out for Delivery → Delivered.
 * A Pending order may also be Cancelled. Delivered and Cancelled orders cannot change.
 */
public class OrderStatusService {

    private static final Map<OrderStatus, List<OrderStatus>> ALLOWED =
            new EnumMap<OrderStatus, List<OrderStatus>>(OrderStatus.class);

    static {
        ALLOWED.put(OrderStatus.PENDING, Arrays.asList(OrderStatus.CONFIRMED, OrderStatus.CANCELLED));
        ALLOWED.put(OrderStatus.CONFIRMED, Arrays.asList(OrderStatus.PREPARING));
        ALLOWED.put(OrderStatus.PREPARING, Arrays.asList(OrderStatus.READY));
        ALLOWED.put(OrderStatus.READY, Arrays.asList(OrderStatus.OUT_FOR_DELIVERY));
        ALLOWED.put(OrderStatus.OUT_FOR_DELIVERY, Arrays.asList(OrderStatus.DELIVERED));
        ALLOWED.put(OrderStatus.DELIVERED, new ArrayList<OrderStatus>());
        ALLOWED.put(OrderStatus.CANCELLED, new ArrayList<OrderStatus>());
    }

    /**
     * @return {@code true} if moving from {@code from} to {@code to} is allowed
     */
    public boolean isValidTransition(OrderStatus from, OrderStatus to) {
        return ALLOWED.get(from).contains(to);
    }

    /**
     * @return the statuses the order can move to next (empty for Delivered / Cancelled)
     */
    public List<OrderStatus> getNextStatuses(OrderStatus current) {
        return new ArrayList<OrderStatus>(ALLOWED.get(current));
    }

    /**
     * Moves the order to a new status. The assigned driver, if any, becomes available again
     * once the order is Delivered or Cancelled.
     *
     * @throws IllegalStateException if the order is Delivered or the transition is invalid
     */
    public void changeStatus(Order order, OrderStatus newStatus) {
        OrderStatus current = order.getStatus();
        if (current == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Delivered orders cannot be modified");
        }
        if (!isValidTransition(current, newStatus)) {
            throw new IllegalStateException("Invalid transition: " + current + " → " + newStatus);
        }
        order.setStatus(newStatus);
        if (order.getDriver() != null
                && (newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.CANCELLED)) {
            order.getDriver().markAvailable();
        }
    }
}
