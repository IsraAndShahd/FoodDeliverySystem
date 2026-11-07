package Domain;

import java.util.List;

public class ExpressOrder extends Order {
	private final double additionalDeliveryFee;
	
	/**
	 * Creates an express order with an additional delivery fee.
	 *
	 * @param id the unique identifier of the order
	 * @param customerName the name of the customer placing the order
	 * @param restaurant the restaurant preparing the order
	 * @param orderItems the list of items included in the order
	 * @param deliveryDistanceKm the delivery distance in kilometres
	 * @param additionalDeliveryFee the extra fee charged for express delivery
	 */

	public ExpressOrder(int id, String customerName, Restaurant restaurant, List<OrderItem> orderItems, double deliveryDistanceKm, double additionalDeliveryFee) {

		super(id, customerName, restaurant, orderItems, deliveryDistanceKm);

		if (additionalDeliveryFee <= 0 || !Double.isFinite(additionalDeliveryFee)) {
			throw new IllegalArgumentException("Additional delivery fee must be positive and finite.");
		}
		this.additionalDeliveryFee = additionalDeliveryFee;
	}
	
	public double getAdditionalDeliveryFee() {
		return additionalDeliveryFee;
	}
	
 
}
