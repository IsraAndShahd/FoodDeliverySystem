package Services;
import Persistence.RestaurantRepository;

import java.util.List;

import Domain.Restaurant;

public class RestaurantService {
	private final RestaurantRepository restrepo;
	
	/**
	 * it handles the restaurants and how they are stored in their repos, 
	 * adds restaurants and removes them
	 * @param restrepo the repository used to get the restaurants info
	 */
		
	public RestaurantService(RestaurantRepository restrepo ) {
		if (restrepo == null) {
			throw new IllegalArgumentException("Repository can't be null.");
		}
		this.restrepo = restrepo;
	}
	public List<Restaurant> getAllRestaurants() {
		return restrepo.findAll();
	}
	public Restaurant findRestaurantById(int id) {
		return restrepo.findById(id);
	}

	public Restaurant addRestaurant(String name, boolean open, double locationX, double locationY) {
		int id = restrepo.nextId();
		Restaurant restaurant = new Restaurant (id, name, open, locationX, locationY);
		restrepo.add(restaurant);
		return restaurant;
	}
	public void updateRestaurantName(int id, String newName) {
		Restaurant restaurant = restrepo.findById(id);
		if (restaurant == null) {
			throw new IllegalArgumentException("This restaurant doesn't exist.");
		}
		if (newName != null) {
			newName.trim();
		}
		restaurant.setName(newName);
	}
	public void updateRestaurantStatus(int id, boolean open) {
		Restaurant restaurant = restrepo.findById(id);
		if (restaurant == null) {
			throw new IllegalArgumentException("This restaurant doesn't exist.");
		}
		if (open) {
			restaurant.setOpen(true);
		} else {
			restaurant.setOpen(false);
		}
		
	}
	private boolean restaurantExists(int id) {
		return restrepo.findById(id) != null;
	}

	public void removeRestaurant(int id) {
		Restaurant restaurant = restrepo.findById(id);
		if (restaurant == null) {
			throw new IllegalArgumentException("This restaurant doesn't exist.");
		}
		restrepo.remove(id);
	}
	
}
