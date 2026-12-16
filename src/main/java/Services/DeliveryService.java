package Services;

import Domain.Order;

/**
 * Checks whether an order is within the delivery zone and calculates its delivery fee.
 * The distance limit applies to eligibility. The fee calculation is independent of it.
 */
public class DeliveryService {

    /** Maximum delivery distance in kilometres, including the boundary. */
    static final double MAX_DELIVERY_DISTANCE_KM = 25;

    /** Fixed charge applied once per delivery. */
    static final double BASE_FEE = 2.0;

    /** Additional charge for each kilometre travelled. */
    static final double FEE_PER_KM = 0.5;

    /**
     * Checks the order distance against the delivery limit.
     *
     * @param order order to check
     * @return true if the distance is at most {@value #MAX_DELIVERY_DISTANCE_KM} km
     * @throws NullPointerException if the order is null
     */
    public boolean isWithinDeliveryZone(Order order) {
        return order.getDeliveryDistanceKm() <= MAX_DELIVERY_DISTANCE_KM;
    }

    /**
     * Adds the distance charge to the base fee.
     *
     * @param distanceKm positive delivery distance in kilometres
     * @return the base fee plus the distance multiplied by the per-kilometre rate
     * @throws IllegalArgumentException if the distance is zero or negative
     */
    public double calculateDeliveryFee(double distanceKm) {
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("Distance must be positive");
        }
        return BASE_FEE + FEE_PER_KM * distanceKm;
    }
}
