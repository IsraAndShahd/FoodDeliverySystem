package Domain;
import java.util.List;
import java.util.ArrayList;


public class Menu {
	private Restaurant restaurant;  
	private List<MenuItem> items = new ArrayList<>();
	
	public Menu(Restaurant restaurant) {
		if (restaurant == null) {
			 throw new IllegalArgumentException("Restaurant cannot be null.");
		}
		this.restaurant = restaurant; 
		this.items = new ArrayList<>();
	}
		public Restaurant getResturant() { return restaurant;}
		public List<MenuItem> getItems() {return new ArrayList<>(items);}
		
		public void addItem(MenuItem item) {
			if (item == null) {
				throw new IllegalArgumentException("Menu Item can't be null.");
			}
			if (items.contains(item)) {
				throw new IllegalArgumentException("This item already exists.");
			}
			items.add(item);
		}
		
		public void removeItem(MenuItem item) {
			items.remove(item);
		}
		 
} 
