package Services;

import Domain.Order;
import Strategy.PricingStrategy;

public class PricingService {
	
	/**
	 * handles how orders are priced and does the calculations
	 * @param deliveryDistanceKm the delivery distance in km
	 * @param strategy the strategy used for pricing
	 * @return
	 */

	public double calculateDeliveryFee(double deliveryDistanceKm, PricingStrategy strategy) {
		if (deliveryDistanceKm < 0 || !Double.isFinite(deliveryDistanceKm)) {
			throw new IllegalArgumentException("Delivery distance must be non-negative and finite.");
		}
		if (strategy == null) {
			throw new IllegalArgumentException("Pricing strategy can't be null.");
		}
		double fee = deliveryDistanceKm == 0 ? 2.49 : strategy.calculateDeliveryFee(deliveryDistanceKm);
		if (fee < 0 || !Double.isFinite(fee)) {
			throw new IllegalArgumentException("Delivery fee must be non-negative and finite.");
		}
		return fee;
	}
	public double calculateFinalBill(Order order, double foodSubtotal, PricingStrategy strategy) {

		if (order == null) {

			throw new IllegalArgumentException("Order can't be null.");

		}

		if (foodSubtotal < 0 || !Double.isFinite(foodSubtotal)) {

			throw new IllegalArgumentException("Food subtotal must be non-negative and finite.");

		}

		double deliveryFee = calculateDeliveryFee(order.getDeliveryDistanceKm(), strategy);

		return foodSubtotal + deliveryFee;

	}
}