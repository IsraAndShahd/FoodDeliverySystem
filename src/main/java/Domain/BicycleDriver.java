package Domain;

/**
 * A driver on a bicycle: short distances and small orders only.
 */
public class BicycleDriver extends Driver {

    private static final double MAX_DISTANCE_KM = 5;
    private static final int MAX_ITEMS = 5;
    private static final double AVERAGE_SPEED_KMH = 15;

    public BicycleDriver(int id, String name) {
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
