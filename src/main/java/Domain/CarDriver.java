package Domain;

/**
 * A driver in a car: no distance limit and the largest orders.
 */
public class CarDriver extends Driver {

    private static final int MAX_ITEMS = 30;
    private static final double AVERAGE_SPEED_KMH = 50;

    public CarDriver(int id, String name) {
        super(id, name);
    }

    @Override
    public double getAverageSpeedKmh() {
        return AVERAGE_SPEED_KMH;
    }

    @Override
    public double getMaxDistanceKm() {
        return Double.MAX_VALUE;
    }

    @Override
    public int getMaxItems() {
        return MAX_ITEMS;
    }
}
