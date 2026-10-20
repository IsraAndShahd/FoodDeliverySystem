package Domain;

/**
 * A restaurant that customers can order from. Its position is on the same km grid as the drivers.
 */
public class Restaurant {

    private final int id;
    private String name;
    private boolean open;
    private final double locationX;
    private final double locationY;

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

    @Override
    public String toString() {
        return name;
    }
}
