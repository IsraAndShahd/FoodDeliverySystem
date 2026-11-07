
package Domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class PaymentTest {

	@Test
	void testPaymentCreation() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		MenuItem item = new MenuItem(3, 1, "wrap", 12.5, true);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		orderItems.add(new OrderItem(item, 2));

		Order order = new Order(2, "Isra", restaurant, orderItems, 5.7);
		Payment payment = new Payment(1, order, 25.0, PaymentMethod.CASH);

		assertEquals(1, payment.getPaymentId()); 
		assertEquals(order, payment.getOrder());
		assertEquals(25.0, payment.getAmount());
		assertEquals(PaymentMethod.CASH, payment.getMethod());
		assertEquals(PaymentStatus.PENDING, payment.getPaymentStatus());

	} 

	@Test 
	void testNullOrder() { 
		assertThrows(IllegalArgumentException.class, () -> {
			new Payment(1, null, 25.0, PaymentMethod.CASH);
		});

	}

	@Test
	void testInvalidAmount() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		Order order = new Order(2, "Isra", restaurant, orderItems, 5.7);
		assertThrows(IllegalArgumentException.class, () -> {
			new Payment(1, order, -25.0, PaymentMethod.CASH);
		});

		assertThrows(IllegalArgumentException.class, () -> {
			new Payment(1, order, Double.NaN, PaymentMethod.CASH);
		});

	}

	@Test
	void testNullPaymentMethod() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		Order order = new Order(2, "Isra", restaurant, orderItems, 5.7);
		assertThrows(IllegalArgumentException.class, () -> {
			new Payment(1, order, 25.0, null);
		});

	}

	@Test
	void testSetPaymentStatus() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		Order order = new Order(2, "Isra", restaurant, orderItems, 5.7);
		Payment payment = new Payment(1, order, 25.0, PaymentMethod.CASH);
		payment.setPaymentStatus(PaymentStatus.COMPLETED);
		assertEquals(PaymentStatus.COMPLETED, payment.getPaymentStatus());
	}

	@Test
	void testNullPaymentStatus() {
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		Order order = new Order(2, "Isra", restaurant, orderItems, 5.7);
		Payment payment = new Payment(1, order, 25.0, PaymentMethod.CASH);
		assertThrows(IllegalArgumentException.class, () -> {
			payment.setPaymentStatus(null);
		});
		assertEquals(PaymentStatus.PENDING, payment.getPaymentStatus());

	}

}
