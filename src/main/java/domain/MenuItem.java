package domain;

public class MenuItem {
	private String itemname;
	private double price;
	private String description;
	private boolean availability;
	private String category;
	
	public MenuItem (String itemname, double price, String description, String category, boolean availability) {
		if (itemname == null || itemname.isBlank()) {
			throw new IllegalArgumentException("Item name cannot be empty.");
		}
		if (price < 0 || !Double.isFinite(price)) {
			throw new IllegalArgumentException("Item price can't be negative");
		}
		
		this.itemname = itemname;
		this.category = category;
		this.description = description;
		this.price = price;
		this.availability = availability;
	}
	
	public String getItemName() {return itemname;}
	public String getDescription() {return description;}
	public String getCategory() {return category;}
	public double getPrice() {return price;} 
	public boolean isAvailable() {return availability;}
	
	
	
}
 