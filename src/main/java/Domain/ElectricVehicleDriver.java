package Domain;

/**
 * A driver in an electric vehicle: the reachable distance is limited by the remaining battery range.
 */
public class ElectricVehicleDriver extends Driver {

    private static final int MAX_ITEMS = 10;
    private static final double AVERAGE_SPEED_KMH = 45;

    private final double batteryRangeKm;

    /**
     * @param id             unique driver identifier
     * @param name           driver name, must not be blank
     * @param batteryRangeKm remaining battery range in kilometres, must be positive
     * @throws IllegalArgumentException if the battery range is not positive
     */
    public ElectricVehicleDriver(int id, String name, double batteryRangeKm) {
        super(id, name);
        if (batteryRangeKm <= 0) {
            throw new IllegalArgumentException("Battery range must be positive");
        }
        this.batteryRangeKm = batteryRangeKm;
    }

    @Override
    public double getAverageSpeedKmh() {
        return AVERAGE_SPEED_KMH;
    }

    @Override
    public double getMaxDistanceKm() {
        return batteryRangeKm;
    }

    @Override
    public int getMaxItems() {
        return MAX_ITEMS;
    }
}
