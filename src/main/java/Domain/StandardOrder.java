package Domain;

import java.util.List;

public class StandardOrder extends Order {
	
	/**
	 * creates a standard order
	 * @param id
	 * @param customerName
	 * @param restaurant
	 * @param orderItems
	 * @param deliveryDistanceKm
	 */

	public StandardOrder(int id, String customerName, Restaurant restaurant, List<OrderItem> orderItems, double deliveryDistanceKm) {
		super(id, customerName, restaurant, orderItems, deliveryDistanceKm);
	}

}