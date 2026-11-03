package Strategy;

public class ExpressDeliveryPricingStrategy implements PricingStrategy {
	private final PricingStrategy normalPricingStrategy;
	private final double additionalDeliveryFee;

	public ExpressDeliveryPricingStrategy(PricingStrategy normalPricingStrategy, double additionalDeliveryFee) {
		if (normalPricingStrategy == null) {
			throw new IllegalArgumentException("Pricing strategy can't be null.");
		}
		if (additionalDeliveryFee <= 0 || !Double.isFinite(additionalDeliveryFee)) {
			throw new IllegalArgumentException("Additional delivery fee must be positive and finite.");
		}
		this.normalPricingStrategy = normalPricingStrategy;
		this.additionalDeliveryFee = additionalDeliveryFee;
	}

	@Override
	public double calculateDeliveryFee(double deliveryDistanceKm) {
		double normalFee = normalPricingStrategy.calculateDeliveryFee(deliveryDistanceKm);
		return normalFee + additionalDeliveryFee;
	}
}
