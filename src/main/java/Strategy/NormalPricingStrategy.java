package Strategy;

public class NormalPricingStrategy implements PricingStrategy {
	private final double baseFee;
	private final double feePerKm;
	/**
	 * handles how orders are priced, in this one it handles the normal pricing
	 * @param baseFee the base fee to charge the customer
	 * @param feePerKm the fee used to charge the customer by the km
	 */

	public NormalPricingStrategy(double baseFee, double feePerKm) {
		if (baseFee < 0 || !Double.isFinite(baseFee)) {
			throw new IllegalArgumentException("Base fee must be non-negative and finite.");
		}
		if (feePerKm < 0 || !Double.isFinite(feePerKm)) {
			throw new IllegalArgumentException("Fee per km must be non-negative and finite.");
		}
		this.baseFee = baseFee;
		this.feePerKm = feePerKm;
	}

	@Override
	public double calculateDeliveryFee(double deliveryDistanceKm) {
		if (deliveryDistanceKm <= 0 || !Double.isFinite(deliveryDistanceKm)) {
			throw new IllegalArgumentException("Delivery distance must be positive and finite.");
		}
		return baseFee + (deliveryDistanceKm * feePerKm);
	}

}
