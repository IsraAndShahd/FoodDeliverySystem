package Strategy;

public class PeakHourPricingStrategy implements PricingStrategy {
		private final PricingStrategy normalPricingStrategy;
		private final double peakHourMultiplier;

		public PeakHourPricingStrategy(PricingStrategy normalPricingStrategy, double peakHourMultiplier) {
			if (normalPricingStrategy == null) {
				throw new IllegalArgumentException("Pricing strategy can't be null.");
			}
			if (peakHourMultiplier < 1 || !Double.isFinite(peakHourMultiplier)) {
				throw new IllegalArgumentException("Peak-hour multiplier must be finite and at least 1.");
			}
			this.normalPricingStrategy = normalPricingStrategy;
			this.peakHourMultiplier = peakHourMultiplier;
		}

		@Override
		public double calculateDeliveryFee(double deliveryDistanceKm) {
			double normalFee = normalPricingStrategy.calculateDeliveryFee(deliveryDistanceKm);
			return normalFee * peakHourMultiplier;
		}
}
