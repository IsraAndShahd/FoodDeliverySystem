package Domain;

/**
 * Base type for all delivery drivers.
 * <p>
 * Each concrete driver type defines the limits (distance and order size) it can handle;
 * the eligibility check itself is shared here.
 */
public abstract class Driver {

    private final int id;
    private final String name;
    private DriverStatus status;
    private double locationX;
    private double locationY;

    /**
     * Creates an available driver.
     *
     * @param id   unique driver identifier
     * @param name driver name, must not be blank
     * @throws IllegalArgumentException if the name is null or blank
     */
    protected Driver(int id, String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver name must not be blank");
        }
        this.id = id;
        this.name = name.trim();
        this.status = DriverStatus.AVAILABLE;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status == DriverStatus.AVAILABLE;
    }

    /**
     * Marks the driver as busy once an order is assigned.
     *
     * @throws IllegalStateException if the driver is already busy
     */
    public void markBusy() {
        if (!isAvailable()) {
            throw new IllegalStateException("Driver " + id + " is already busy");
        }
        status = DriverStatus.BUSY;
    }

    /** Marks the driver as available again after a delivery is finished. */
    public void markAvailable() {
        status = DriverStatus.AVAILABLE;
    }

    /**
     * Checks whether this driver type is able to handle a delivery.
     * Availability is not considered here, only the type-specific limits.
     *
     * @param distanceKm delivery distance in kilometres, must be positive
     * @param itemCount  number of items in the order, must be positive
     * @return {@code true} if the distance and order size are within this driver's limits
     */
    public boolean canDeliver(double distanceKm, int itemCount) {
        return distanceKm > 0
                && itemCount > 0
                && distanceKm <= getMaxDistanceKm()
                && itemCount <= getMaxItems();
    }

    /**
     * Sets the driver's current position on the city grid (kilometres).
     */
    public void setLocation(double x, double y) {
        this.locationX = x;
        this.locationY = y;
    }

    public double getLocationX() {
        return locationX;
    }

    public double getLocationY() {
        return locationY;
    }

    /**
     * @return straight-line distance in kilometres from the driver to the given point
     */
    public double distanceTo(double x, double y) {
        return Math.hypot(locationX - x, locationY - y);
    }

    /** @return the typical travelling speed of this driver type, in km/h */
    public abstract double getAverageSpeedKmh();

    /** @return the longest delivery distance, in kilometres, this driver can cover */
    public abstract double getMaxDistanceKm();

    /** @return the largest number of items this driver can carry */
    public abstract int getMaxItems();
}
