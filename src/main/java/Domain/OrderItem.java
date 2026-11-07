package Domain;

public class OrderItem {
	private final  MenuItem item;
	private final  int quantity; 
	
	/**
	 * 
	 * @param item gets the item for the order
	 * @param quantity gets the quantity of the item
	 */
	
	public OrderItem (MenuItem item, int quantity) {
		if (item == null) {
			throw new IllegalArgumentException("Item can't be null");
		}
		if (quantity <= 0 ) {
			throw new IllegalArgumentException("Quantity can't be negative or zero.");
		}
		this.item = item;
		this.quantity = quantity;
	}
	
	public MenuItem getItem() {return item;}
	public int getQuantity() {return quantity;}
	public double getSubtotal() {return item.getPrice() * quantity;}
	
	
}
 