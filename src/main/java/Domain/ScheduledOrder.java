package Domain;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** An order with a requested delivery time in the future. */
public class ScheduledOrder extends Order {
	/** Requested delivery time in the local time zone. */
	private final LocalDateTime scheduledDeliveryTime;
	
	/**
	 * Creates an order using the system clock to check the requested time.
	 * @param id order identifier
	 * @param customerName customer placing the order
	 * @param restaurant restaurant preparing the food
	 * @param orderItems items and quantities ordered
	 * @param deliveryDistanceKm distance to the destination in kilometres
	 * @param scheduledDeliveryTime requested local delivery time
	 * @throws IllegalArgumentException if the time is missing or is not in the future
	 */
	public ScheduledOrder(int id, String customerName, Restaurant restaurant, List<OrderItem> orderItems, double deliveryDistanceKm, LocalDateTime scheduledDeliveryTime) {
		this(id, customerName, restaurant, orderItems, deliveryDistanceKm, scheduledDeliveryTime, Clock.systemDefaultZone());
	}

	/**
	 * Creates an order using the supplied clock for the delivery time check.
	 * @param id order identifier
	 * @param customerName customer placing the order
	 * @param restaurant restaurant preparing the food
	 * @param orderItems items and quantities ordered
	 * @param deliveryDistanceKm distance to the destination in kilometres
	 * @param scheduledDeliveryTime requested local delivery time
	 * @param clock clock defining the current local time
	 * @throws IllegalArgumentException if the time is missing or is not in the future
	 */
	ScheduledOrder(int id, String customerName, Restaurant restaurant, List<OrderItem> orderItems,
			double deliveryDistanceKm, LocalDateTime scheduledDeliveryTime, Clock clock) {
		super(id, customerName, restaurant, orderItems, deliveryDistanceKm);

		if (scheduledDeliveryTime == null) {
			throw new IllegalArgumentException("Scheduled delivery time can't be null.");
		}
		if (!scheduledDeliveryTime.isAfter(LocalDateTime.now(clock))) {
			throw new IllegalArgumentException("Scheduled delivery time must be in the future.");
		}
		this.scheduledDeliveryTime = scheduledDeliveryTime;
	}

	/** @return the requested local delivery time */
	public LocalDateTime getScheduledDeliveryTime() {
		return scheduledDeliveryTime;
	}

}
