package Services;

import java.util.List;
import java.util.ArrayList;

import Domain.MenuItem;
import Persistence.MenuRepository;
import Persistence.RestaurantRepository;
 
public class MenuService {
	private final MenuRepository menurepo;
	private final RestaurantRepository restrepo;
	
	/**
	 * handles the menu and makes sure it exists and belongs to its restaurant
	 * @param menurepo gets the menu repository
	 * @param restrepo gets the restaurant's repository
	 */
	
	public MenuService(MenuRepository menurepo, RestaurantRepository restrepo) {
		if (menurepo == null || restrepo == null) {
			throw new IllegalArgumentException("Repository cannot be null.");
		}
		this.restrepo = restrepo;
		this.menurepo = menurepo;
	}
	
	public List<MenuItem> getMenuItems(int restaurantId){
		if (restrepo.findById(restaurantId) == null) {
		    throw new IllegalArgumentException("This restaurant doesn't exist.");
		}
		
		return menurepo.findByRestaurantId(restaurantId);
	}
	public List<MenuItem>  getAvailableItems(int restaurantId){
		if (restrepo.findById(restaurantId) == null) {
		    throw new IllegalArgumentException("This restaurant doesn't exist.");
		}
		List<MenuItem> items = menurepo.findByRestaurantId(restaurantId);		
		ArrayList<MenuItem> availableItems = new ArrayList<MenuItem> ();
		
		for (MenuItem item : items) {
			if(item.isAvailable() == true) {
				availableItems.add(item);
			}
		}
		return availableItems; 
	}
	public MenuItem addItem(int restaurantId, String name, double price) {
		if (restrepo.findById(restaurantId) == null) {
			throw new IllegalArgumentException("This restaurant doesn't exist.");
		}
		int id = menurepo.nextId();
		MenuItem item = new MenuItem(id,restaurantId, name, price, true);
		menurepo.add(item);
		return item; 
	}
	public void updateItemPrice(int itemId, double newPrice) {
		MenuItem item = menurepo.findById(itemId); 
	
		if (item == null) {
			throw new IllegalArgumentException("This item doesn't exist.");
		}
		double previousPrice = item.getPrice();
		item.setPrice(newPrice);
	}
	
	public void updateItemAvailability(int itemId, boolean newState) {

	    MenuItem item = menurepo.findById(itemId);

	    if (item == null) {
	        throw new IllegalArgumentException("This item doesn't exist.");
	    }
	    if (item != null) {
	        item.setAvailable(newState);
	    }
	}
	
	public void removeItem(int itemId) {
	    MenuItem item = menurepo.findById(itemId);
	    if (item == null) {
	    	 throw new IllegalArgumentException("This item doesn't exist.");
	    }
	    menurepo.remove(itemId);

	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
