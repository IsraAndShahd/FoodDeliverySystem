package Domain;
import java.time.LocalDateTime;
import java.util.List;

public class ScheduledOrder extends Order {
	private final LocalDateTime scheduledDeliveryTime;
	
	/**
	 * creates a scheduled orders
	 * @param id
	 * @param customerName
	 * @param restaurant
	 * @param orderItems
	 * @param deliveryDistanceKm
	 * @param scheduledDeliveryTime
	 */

	public ScheduledOrder(int id, String customerName, Restaurant restaurant, List<OrderItem> orderItems, double deliveryDistanceKm, LocalDateTime scheduledDeliveryTime) {
		super(id, customerName, restaurant, orderItems, deliveryDistanceKm);

		if (scheduledDeliveryTime == null) {
			throw new IllegalArgumentException("Scheduled delivery time can't be null.");
		}
		if (!scheduledDeliveryTime.isAfter(LocalDateTime.now())) {
			throw new IllegalArgumentException("Scheduled delivery time must be in the future.");
		}
		this.scheduledDeliveryTime = scheduledDeliveryTime;
	}

	public LocalDateTime getScheduledDeliveryTime() {
		return scheduledDeliveryTime;
	}

}
