package domain;

import java.awt.Image;

public class Restaurant {
	private final String name, category;
	private final int minDeliveryTime;
	private final int maxDeliveryTime;
	private final double rate;
	private final Image resturantPhoto;
	
	
	

	public Restaurant(String name, String category, int minDeliveryTime,int maxDeliveryTime, double rate, Image resturantPhoto) {
		if (name == null || name.isBlank()  ) {
            throw new IllegalArgumentException("Resturant name cannot be empty.");
		}
		if (rate < 0 || rate > 5) {
			throw new IllegalArgumentException("Rating should be between 0 - 5.");
		}
		if (category == null || category.isBlank()  ) {
            throw new IllegalArgumentException("Category cannot be empty.");
		}
		if (minDeliveryTime < 0) {
            throw new IllegalArgumentException("Delivery time can't be negative.");
		}
		
		if (maxDeliveryTime > 90 ) {
            throw new IllegalArgumentException("Delivery time too long.");
		}
		if (maxDeliveryTime < minDeliveryTime) {
			throw new IllegalArgumentException("Max delivery time can't be less than min delivery time.");
		}
		 
		this.name = name;
		this.category = category;
		this.minDeliveryTime = minDeliveryTime;
		this.maxDeliveryTime = maxDeliveryTime;
		this.rate = rate;
		this.resturantPhoto = resturantPhoto;
	} 
	
	public String getName() {return name;}
	public String getCategory() {return category; }
	public int getMinDeliveryTime() {return minDeliveryTime;}
	public int getMaxDeliveryTime() {return maxDeliveryTime; }
	public double getRate() {return rate;}
	public Image getResturantPhoto() {return resturantPhoto;} 
	
	
	
}

