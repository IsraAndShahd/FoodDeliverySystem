package Services;

import Persistence.UserRepository;
import Domain.User;

public class AuthenticationService {
	private final UserRepository repo;
		
	public AuthenticationService(UserRepository repo) {
		if (repo == null) {
			throw new IllegalArgumentException("Repository can't be null.");
		}
		this.repo = repo;
	}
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
  
 