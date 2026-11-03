package Domain;

import java.util.List;

public class StandardOrder extends Order {

	public StandardOrder(int id, String customerName, Restaurant restaurant, List<OrderItem> orderItems, double deliveryDistanceKm) {
		super(id, customerName, restaurant, orderItems, deliveryDistanceKm);
	}

}