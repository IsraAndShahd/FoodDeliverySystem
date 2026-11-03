package Services;
import Persistence.RestaurantRepository;

import java.util.List;

import Domain.Restaurant;

public class RestaurantService {
	private final RestaurantRepository restrepo;
		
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
		restaurant.setName(newName);
	}
	public void updateRestaurantStatus(int id, boolean open) {
		Restaurant restaurant = restrepo.findById(id);
		if (restaurant == null) {
			throw new IllegalArgumentException("This restaurant doesn't exist.");
		}
		restaurant.setOpen(open);
		
	}
	public void removeRestaurant(int id) {
		Restaurant restaurant = restrepo.findById(id);
		if (restaurant == null) {
			throw new IllegalArgumentException("This restaurant doesn't exist.");
		}
		restrepo.remove(id);
	}
	
}
