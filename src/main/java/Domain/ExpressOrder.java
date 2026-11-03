package Domain;

import java.util.List;

public class ExpressOrder extends Order {
	private final double additionalDeliveryFee;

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
