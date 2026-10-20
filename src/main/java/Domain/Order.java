package Domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import Notification.OrderObserver;

/**
 * A food order as seen by the delivery side: where it comes from, how far it goes,
 * its lifecycle status and the driver assigned to it.
 * <p>
 * Observers registered on the order are told whenever its status or driver changes.
 */
public class Order {

    private final int id;
    private final String customerName;
    private final Restaurant restaurant;
    private final int itemCount;
    private final double deliveryDistanceKm;
    private OrderStatus status = OrderStatus.PENDING;
    private Driver driver;
    private final List<OrderObserver> observers = new ArrayList<OrderObserver>();

    /**
     * @param itemCount          number of items in the order, must be positive
     * @param deliveryDistanceKm distance from the restaurant to the customer, must be positive
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Order(int id, String customerName, Restaurant restaurant, int itemCount, double deliveryDistanceKm) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        if (restaurant == null) {
            throw new IllegalArgumentException("Restaurant is required");
        }
        if (itemCount <= 0) {
            throw new IllegalArgumentException("Item count must be positive");
        }
        if (deliveryDistanceKm <= 0) {
            throw new IllegalArgumentException("Delivery distance must be positive");
        }
        this.id = id;
        this.customerName = customerName.trim();
        this.restaurant = restaurant;
        this.itemCount = itemCount;
        this.deliveryDistanceKm = deliveryDistanceKm;
    }

    public int getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public int getItemCount() {
        return itemCount;
    }

    public double getDeliveryDistanceKm() {
        return deliveryDistanceKm;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Driver getDriver() {
        return driver;
    }

    public List<OrderObserver> getObservers() {
        return Collections.unmodifiableList(observers);
    }

    public void addObserver(OrderObserver observer) {
        observers.add(observer);
    }

    /**
     * Changes the status and notifies the observers. Transition rules are enforced
     * by the order-status service, not here.
     */
    public void setStatus(OrderStatus newStatus) {
        this.status = newStatus;
        notifyObservers("status changed to " + newStatus);
    }

    /**
     * Records the assigned driver and notifies the observers.
     */
    public void assignDriver(Driver driver) {
        this.driver = driver;
        notifyObservers("driver " + driver.getName() + " assigned");
    }

    private void notifyObservers(String description) {
        for (OrderObserver observer : observers) {
            observer.onOrderChanged(this, description);
        }
    }
}
