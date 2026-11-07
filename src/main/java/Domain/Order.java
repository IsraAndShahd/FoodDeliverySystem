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
    private String deliveryAddress = "";
    private OrderStatus status = OrderStatus.PENDING; 
    private Driver driver;
    private final List<OrderObserver> observers = new ArrayList<OrderObserver>();
    private final List<OrderItem> orderItems;

    /**
     * Creates an order for a customer at a restaurant.
     *
     * @param id the unique order identifier
     * @param customerName the name of the customer
     * @param restaurant the restaurant receiving the order
     * @param orderItems the items included in the order
     * @param deliveryDistanceKm the delivery distance in kilometres
     */
    public Order(int id, String customerName, Restaurant restaurant, List<OrderItem> orderItems, double deliveryDistanceKm) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        if (restaurant == null) { 
            throw new IllegalArgumentException("Restaurant is required");
        }
        int totalItems = 0;
    	for (OrderItem item : orderItems) {
    		if (item == null || !item.getItem().isAvailable()) {
    			throw new IllegalArgumentException("Order contains an invalid or unavailable item.");
    		}
    		totalItems += item.getQuantity();

    	}
        if (!Double.isFinite(deliveryDistanceKm) || deliveryDistanceKm < 0) {
            throw new IllegalArgumentException("Delivery distance must be non-negative and finite");
        }
        this.orderItems = new ArrayList<OrderItem>(orderItems);
        this.id = id;
        this.customerName = customerName.trim();
        this.restaurant = restaurant;
        this.itemCount = totalItems;
        this.deliveryDistanceKm = deliveryDistanceKm;
    }

    public String getDeliveryAddress() { return deliveryAddress; }

    public void setDeliveryAddress(String address) {
        if (address == null) throw new IllegalArgumentException("Delivery address cannot be null");
        this.deliveryAddress = address.trim();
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
    
    public List<OrderItem> getOrderItems() {
    	return Collections.unmodifiableList(orderItems);
    }

    
    public double calculateSubtotal() {
    	double subtotal = 0;
    	for (OrderItem item : orderItems) {
    		subtotal += item.getSubtotal();
    	}
    	return subtotal;
    }
}
