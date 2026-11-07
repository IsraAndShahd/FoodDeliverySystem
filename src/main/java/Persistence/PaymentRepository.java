package Persistence;

import java.util.ArrayList;


/**
 * in memory store of payments
 */

import Domain.Payment;

public class PaymentRepository {
	 private final ArrayList<Payment> payments = new ArrayList<Payment>();
	 
	 public void add(Payment payment) {
		 if (payment == null) {
				throw new IllegalArgumentException("Payment can't be null.");	
		 }
		 payments.add(payment);
	 }
	 
	 public Payment findById(int paymentId) {
		 for (Payment payment : payments) {
			 if (payment.getPaymentId() == paymentId) {
				 return payment;
			 }
			 
		 } 
		 return null;
	 }
	 public int nextId() {
			int max = 0;

			for (Payment payment : payments) {
				if (payment.getPaymentId() > max) {
					max = payment.getPaymentId();
				}
			}
			return max + 1; 
	 }
}
 