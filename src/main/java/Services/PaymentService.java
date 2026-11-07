package Services;

import Persistence.PaymentRepository;
import Domain.Payment;
import Domain.Order;
import Domain.PaymentMethod;
import Domain.PaymentStatus;

public class PaymentService {
	private final PaymentRepository payrepo;
	
	/**
	 * handles the payment and makes sure it's stored correctly
	 * @param payrepo the repository used to get the payment's info
	 */
	
	public PaymentService(PaymentRepository payrepo) {
		if (payrepo == null) {
			throw new IllegalArgumentException("Repository can't be null.");
		}
		this.payrepo = payrepo;
	}
	 
	public Payment processPayment(Order order, double amount, PaymentMethod method) {
		int id = payrepo.nextId();
		Payment payment = new Payment(id, order, amount, method);
		payrepo.add(payment); 
		return payment;
	}
	
	public Payment findPaymentById(int paymentId) {
		Payment payment = payrepo.findById(paymentId);
		if (payment == null) {
			throw new IllegalArgumentException("This payment doesn't exist.");
		}
		return payment;
	}  
	
	public void updatePaymentStatus(int paymentId, PaymentStatus newStatus) {
		Payment payment = payrepo.findById(paymentId);
		if (payment == null) {
			throw new IllegalArgumentException("This payment doesn't exist.");
		}
		if (newStatus == null) {
			throw new IllegalArgumentException("Payment status can't be null.");
		}
		PaymentStatus currentStatus = payment.getPaymentStatus();
		if (currentStatus == PaymentStatus.PENDING) {
			if (newStatus != PaymentStatus.COMPLETED && newStatus != PaymentStatus.FAILED) {
				throw new IllegalArgumentException("Invalid payment status transition.");
			}
		} else {
			throw new IllegalArgumentException("Payment status can't be changed.");
		}
		payment.setPaymentStatus(newStatus);

	}

}
