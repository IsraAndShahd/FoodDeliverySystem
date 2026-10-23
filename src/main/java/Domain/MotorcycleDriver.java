package Domain;

/**
 * A driver on a motorcycle: medium-distance deliveries and medium-sized orders.
 */
public class MotorcycleDriver extends Driver {

    private static final double MAX_DISTANCE_KM = 15;
    private static final int MAX_ITEMS = 10;
    private static final double AVERAGE_SPEED_KMH = 40;

    public MotorcycleDriver(int id, String name) {
        super(id, name);
    }

    @Override
    public double getAverageSpeedKmh() {
        return AVERAGE_SPEED_KMH;
    }

    @Override
    public double getMaxDistanceKm() {
        return MAX_DISTANCE_KM;
    }

    @Override
    public int getMaxItems() {
        return MAX_ITEMS;
    }
}
