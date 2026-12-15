package Domain;

/**
 * A single item on a restaurant's menu.
 */
public class MenuItem {

    private final int id;
    private final int restaurantId;
    private String name;
    private double price;
    private boolean available; 

    /**
     * @throws IllegalArgumentException if the name is blank or the price is negative
     */
    public MenuItem(int id, int restaurantId, String name, double price, boolean available) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price must not be negative");
        }
        this.id = id;
        this.restaurantId = restaurantId;
        name.toLowerCase(java.util.Locale.ROOT);
        this.name = name.trim();
        this.price = price;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        if (available == true) {
            return true;
        }
        return false;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be finite and non-negative");
        }

        this.price = price;
    }
}
