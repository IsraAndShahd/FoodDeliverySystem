package Persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import Domain.Order;
import Domain.OrderItem;
import Domain.Payment;
import Domain.PaymentMethod;
import Domain.Restaurant;

class PaymentRepositoryTest {
	
	@Test
	void testPaymentAddition() {
		PaymentRepository payrepo = new PaymentRepository();
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		Order order = new Order(2, "Isra", restaurant, orderItems, 5.7);
		Payment payment = new Payment(1, order, 25.0, PaymentMethod.CASH);
		payrepo.add(payment);
		assertEquals(payment, payrepo.findById(1));

	}

	@Test 
	void testAddNullPayment() {
	    PaymentRepository payrepo = new PaymentRepository();
	    assertThrows(IllegalArgumentException.class, () -> {
	        payrepo.add(null); 
	    }); 
	}  
	@Test
	void testPaymentNotFound() {
	    PaymentRepository payrepo = new PaymentRepository();
	    Payment payment = payrepo.findById(10);
	    assertNull(payment);
	}
	 
	@Test
	void testFindById(){
		PaymentRepository payrepo = new PaymentRepository();
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();

		Order order = new Order(2, "Isra", restaurant, orderItems, 5.7);
		Payment payment = new Payment(1, order, 25.0, PaymentMethod.CASH);
		payrepo.add(payment);
		payrepo.findById(1);
		assertEquals(payment, payrepo.findById(1));
	}
	
	@Test
	void testNextId() {
		PaymentRepository payrepo = new PaymentRepository(); 
		assertEquals(1,payrepo.nextId());
		
	}

}
 