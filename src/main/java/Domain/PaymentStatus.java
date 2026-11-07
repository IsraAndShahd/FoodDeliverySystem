package Domain;

public enum PaymentStatus {
	PENDING("Pending"),
	COMPLETED("Completed"),
	FAILED("Failed");
	
	private final String label;
	
	PaymentStatus (String label){
		this.label = label;
	}
	
	@Override
    public String toString() {
        return label;
    }
}
