package Domain;

public class Payment {
	private final int paymentId;
	private final  Order order;
	private final double amount;
	private PaymentMethod method;
	private PaymentStatus status; 
	
	/**
	 * 
	 * @param paymentId introduces an id for the payment
	 * @param order gets the order that should be paid for
	 * @param amount gets the amount of the payment
	 * @param method gets the payment method
	 */
	
	public Payment(int paymentId, Order order, double amount, PaymentMethod method) {
		if (order == null) {
			throw new IllegalArgumentException("Order can't be empty.");
		}
		if (amount < 0 || !Double.isFinite(amount)) {
			throw new IllegalArgumentException("Amount can't be negative.");
		}
		if (method == null) {
			throw new IllegalArgumentException("Payment method can't be null.");
		}
		this.amount = amount;
		this.order = order;
		this.paymentId = paymentId;
		this.status = PaymentStatus.PENDING; 
		this.method = method;
		
	}
	
	public int getPaymentId() {return paymentId;}
	public double getAmount() {return amount;}
	public Order getOrder() {return order;}
	public PaymentMethod getMethod() {return method;}
	public PaymentStatus getPaymentStatus() {return status;}
	
	public void setPaymentStatus(PaymentStatus status) {
		if (status == null) {
			throw new IllegalArgumentException("Payment status can't be null.");
		}
		this.status = status;
	}

}
