package Domain;

/**
 * A restaurant that customers can order from. Its position is on the same km grid as the drivers.
 */
public class Restaurant {

    private final int id;
    private String name;
    private boolean open;
    private double locationX;
    private double locationY;

    /**
     * @throws IllegalArgumentException if the name is null or blank 
     */
    public Restaurant(int id, String name, boolean open, double locationX, double locationY) {
        this.id = id;
        this.locationX = locationX;
        this.locationY = locationY;
        this.open = open;
        setName(name);
    }

    public int getId() {
        return id; 
    }

    public String getName() {
        return name;
    }

    /**
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant name must not be blank");
        }
        this.name = name.trim();
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public double getLocationX() {
        return locationX;
    }

    public double getLocationY() {
        return locationY;
    }

    /** Updates the restaurant location after it has been created. */
    public void setLocation(double latitude, double longitude) {
        validateCoordinates(latitude, longitude, -90, 90, -180, 180, true, "Invalid latitude or longitude");
        this.locationX = latitude;
        this.locationY = longitude;
    }

    private static void validateCoordinates(double latitude, double longitude,
            double minLatitude, double maxLatitude, double minLongitude, double maxLongitude,
            boolean requireFinite, String errorMessage) {
        if ((requireFinite && (!Double.isFinite(latitude) || !Double.isFinite(longitude)))
                || latitude < minLatitude || latitude > maxLatitude
                || longitude < minLongitude || longitude > maxLongitude) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    @Override
    public String toString() {
        return name;
    }
}
