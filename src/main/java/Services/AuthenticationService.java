package Services;

import Persistence.UserRepository;
import Domain.User;

public class AuthenticationService {
	private final UserRepository repo;
	
	/**
	 * authenticates users, and makes sure they exist
	 * @param repo gets the user's repository
	 */
		
	public AuthenticationService(UserRepository repo) {
		if (repo == null) {
			throw new IllegalArgumentException("Repository can't be null.");
		}
		this.repo = repo;
	}
	
	/**
	 * 
	 * @param username gets the username of the user
	 * @param password gets the password of the user
	 * @return returns the user if it exists 
	 */
	public User authenticate(String username, String password) {
		if(username == null || username.isBlank() || password == null || password.isBlank()) {
			return null;
			}
		User user = repo.findByUsername(username); 

		if (user == null) {
		    return null;
		}
		if (user.getPassword().equals(password)) {
			return user;
		} 
		return null;
	}

	 
	}
  
 