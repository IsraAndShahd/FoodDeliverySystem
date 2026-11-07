package Strategy;

public class PromotionalPricingStrategy implements PricingStrategy {
	private final PricingStrategy normalPricingStrategy;
	private final double discountPercentage;
	
	/**
	 * handles discounts
	 * @param normalPricingStrategy the normal pricing strategy 
	 * @param discountPercentage the discount used on orders
	 */
	
	public PromotionalPricingStrategy(PricingStrategy normalPricingStrategy, double discountPercentage) {
		if (normalPricingStrategy == null) {
			throw new IllegalArgumentException("Pricing strategy can't be null.");
		}
		if (discountPercentage < 0 || discountPercentage > 100 || !Double.isFinite(discountPercentage)) {
			throw new IllegalArgumentException("Discount percentage must be between 0 and 100.");
		}
		this.normalPricingStrategy = normalPricingStrategy;
		this.discountPercentage = discountPercentage;
	}

	@Override
	public double calculateDeliveryFee(double deliveryDistanceKm) {
		double normalFee = normalPricingStrategy.calculateDeliveryFee(deliveryDistanceKm);
		double discount = normalFee * discountPercentage / 100;
		return normalFee - discount;
	}
}
