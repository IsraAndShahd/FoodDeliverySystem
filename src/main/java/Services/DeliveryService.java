package Services;

import Domain.Order;

/**
 * Delivery rules: the maximum distance the service covers and the delivery fee.
 * <p>
 * The numeric values are placeholders until the course/team fixes the real figures.
 */
public class DeliveryService {

    static final double MAX_DELIVERY_DISTANCE_KM = 25;
    static final double BASE_FEE = 2.0;
    static final double FEE_PER_KM = 0.5;

    /**
     * @return {@code true} if the order's distance is inside the delivery zone
     */
    public boolean isWithinDeliveryZone(Order order) {
        return order.getDeliveryDistanceKm() <= MAX_DELIVERY_DISTANCE_KM;
    }

    /**
     * @param distanceKm delivery distance, must be positive
     * @return base fee plus a per-kilometre charge
     * @throws IllegalArgumentException if the distance is not positive
     */
    public double calculateDeliveryFee(double distanceKm) {
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("Distance must be positive");
        }
        return BASE_FEE + FEE_PER_KM * distanceKm;
    }
}
