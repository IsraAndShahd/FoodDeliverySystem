package Persistence;
import java.util.ArrayList;

import Domain.User;

public class UserRepository {
	private ArrayList<User> users;
	
	
	public UserRepository(ArrayList<User> user) {
		if (user == null) {
		    throw new IllegalArgumentException("User can't be null.");
		}
		this.users = user;
	}
	
	public void addUser(User user){
		
		if (user == null) {
		    throw new IllegalArgumentException("User can't be null.");
		}
		for (User existingUser : users) {
		    if (existingUser.getUsername().equals(user.getUsername())) {
		    	throw new IllegalArgumentException("Username already exists, please try a different one.");
		    }
		}
		
		users.add(user);
	}
	
	public User findByUsername(String username) {
		for (User findUser  : users) {
			if (findUser.getUsername().equals(username)) {
				return findUser; 
			}
			
		}
		return null; 
	}
	
}
