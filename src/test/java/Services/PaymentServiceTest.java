package Services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import Domain.MenuItem;
import Domain.Order;
import Domain.OrderItem;
import Domain.Payment;
import Domain.PaymentMethod;
import Domain.PaymentStatus;
import Domain.Restaurant;
import Persistence.PaymentRepository;

class PaymentServiceTest {

	@Test
	void testFailedCashPaymentCannotBeCompleted() {
		PaymentService service = mock(PaymentService.class);
		Payment payment = new Payment(7, mock(Order.class), 25.0, PaymentMethod.CASH);
		when(service.findPaymentById(7)).thenReturn(payment);
		doCallRealMethod().when(service).updatePaymentStatus(eq(7), any(PaymentStatus.class));

		service.updatePaymentStatus(7, PaymentStatus.FAILED);
		assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
		assertThrows(IllegalArgumentException.class,
				() -> service.updatePaymentStatus(7, PaymentStatus.COMPLETED));
		assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
	}

	@Test
	void testNullPaymentRepository() {
		assertThrows(IllegalArgumentException.class, () -> {
			new PaymentService(null);
		});
	}
	
	@Test
	void testProcessPayment() {
		PaymentRepository payrepo =  mock(PaymentRepository.class);
		PaymentService service = new PaymentService(payrepo);
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
		orderItems.add(new OrderItem(item, 1));
		Order order = new Order(1, "Isra", restaurant, orderItems, 5.7);
		
		when(payrepo.nextId()).thenReturn(1);
		Payment payment = service.processPayment(order, 25.0, PaymentMethod.CASH);
		assertNotNull(payment);
		assertEquals(1, payment.getPaymentId());
		assertEquals(25.0, payment.getAmount());
		assertEquals(PaymentMethod.CASH, payment.getMethod());
		
		verify(payrepo).nextId();
		verify(payrepo).add(payment);
	}
	
	@Test
	void testFindPaymentById() {
		PaymentRepository payrepo =  mock(PaymentRepository.class);
		PaymentService service = new PaymentService(payrepo);
		
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
		orderItems.add(new OrderItem(item, 1));
		Order order = new Order(1, "Isra", restaurant, orderItems, 5.7);
		
		Payment payment = new Payment(1, order, 25.0, PaymentMethod.CASH);
		when(payrepo.findById(1)).thenReturn(payment);
		assertEquals(payment, service.findPaymentById(1));
		verify(payrepo).findById(1);
	} 
	
	@Test
	void testUpdatePaymentStatus() {
		PaymentRepository payrepo = mock(PaymentRepository.class);
		PaymentService service = new PaymentService(payrepo);
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
		orderItems.add(new OrderItem(item, 1));
		Order order = new Order(1, "Isra", restaurant, orderItems, 5.7);
		Payment payment = new Payment(1, order, 25.0, PaymentMethod.CASH);

		when(payrepo.findById(1)).thenReturn(payment);	
		service.updatePaymentStatus(1, PaymentStatus.COMPLETED);
		assertEquals(PaymentStatus.COMPLETED, payment.getPaymentStatus());
		verify(payrepo).findById(1);
	}
	
	@Test 
	void testFailedPayment() {
		PaymentRepository payrepo = mock(PaymentRepository.class);
		PaymentService service = new PaymentService(payrepo);
		Restaurant restaurant = new Restaurant(1, "Trio", true, 2.5, 3.4);
		List<OrderItem> orderItems = new ArrayList<OrderItem>();
		MenuItem item = new MenuItem(1, 1, "Pizza", 25.0, true);
		orderItems.add(new OrderItem(item, 1));
		Order order = new Order(1, "Isra", restaurant, orderItems, 5.7);
		Payment payment = new Payment(1, order, 25.0, PaymentMethod.CASH);
		
		when(payrepo.findById(1)).thenReturn(payment);	
		service.updatePaymentStatus(1, PaymentStatus.FAILED);
		assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
		verify(payrepo).findById(1);
	}
}

