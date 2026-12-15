package Services;
import java.util.List;
import java.time.LocalDateTime;
import Persistence.OrderRepository;
import Strategy.PricingStrategy;
import Domain.Order;
import Domain.OrderItem;
import Domain.Restaurant;
import Domain.StandardOrder;
import Domain.ExpressOrder;
import Domain.ScheduledOrder;


public class OrderService {
	private final OrderRepository orderrepo;
	private final PricingService pricingService;
	private int lastOrderId;
	
	/**
	 * it handles the order with the pricing strategies and the repository for it, and its different types 
	 * @param orderrepo the repository used to get the order's info
	 * @param pricingService the service used for pricing 
	 */

	public OrderService(OrderRepository orderrepo, PricingService pricingService) {
		if (orderrepo == null  || pricingService == null) {
			throw new IllegalArgumentException("Repository or service can't be null.");
		}
		this.orderrepo = orderrepo;
		this.pricingService = pricingService;
	}

	public Order createStandardOrder(String customerName, Restaurant restaurant,  List<OrderItem> orderItems, double deliveryDistanceKm) {
		int id = orderrepo.nextId();
		Order order = new StandardOrder(id, customerName, restaurant, orderItems, deliveryDistanceKm);
		orderrepo.add(order);
		return order;
	}

    /** Flat-fee checkout when no geographic distance has been calculated. */
    public Order createStandardOrderWithAddress(String customerName, Restaurant restaurant,
            List<OrderItem> orderItems, String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty())
            throw new IllegalArgumentException("Please provide a delivery address.");
        Order order = createStandardOrder(customerName, restaurant, orderItems, 0.0);
        deliveryAddress.trim();
        order.setDeliveryAddress(deliveryAddress);
        return order;
    } 

	public Order createExpressOrder(String customerName, Restaurant restaurant,  List<OrderItem> orderItems, double deliveryDistanceKm, double additionalDeliveryFee) {
		int id = orderrepo.nextId();
		Order order = new ExpressOrder(id, customerName, restaurant, orderItems, deliveryDistanceKm, additionalDeliveryFee);
		orderrepo.add(order);
		return order;
	}

	public Order createScheduledOrder(String customerName, Restaurant restaurant,  List<OrderItem> orderItems, double deliveryDistanceKm, LocalDateTime scheduledDeliveryTime) {
		int id = orderrepo.nextId();
		Order order = new ScheduledOrder(id, customerName, restaurant, orderItems, deliveryDistanceKm, scheduledDeliveryTime);
		orderrepo.add(order);
		return order;
	}

	public Order findOrderById(int orderId) {
		Order order = orderrepo.findById(orderId);
		if (order == null) {
			throw new IllegalArgumentException("This order doesn't exist.");
		}
		return order;
	}

	public List<Order> getAllOrders() {
		return orderrepo.findAll();
	}
	
	
	public double calculateOrderTotal(int orderId, PricingStrategy strategy) {
		Order order = findOrderById(orderId);
		double foodSubtotal = 0.0;
		foodSubtotal = order.calculateSubtotal();
		return pricingService.calculateFinalBill(order, foodSubtotal, strategy);
	}
	
	
	
	
	
	
}