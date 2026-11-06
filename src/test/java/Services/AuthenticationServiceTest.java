package Services;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import Domain.Role;
import Domain.User;
import Persistence.UserRepository;

//import Persistence.UserRepository;

class AuthenticationServiceTest {

	@Test
	void testNullUserRepository() {
	    assertThrows(IllegalArgumentException.class, () -> {
	    	new AuthenticationService(null);
	    });
	}
	
	@Test
	void testNullUsername() {
		assertThrows(IllegalArgumentException.class, () -> {
		   new User(null, "123456", Role.CUSTOMER);
		});
	}
	
	@Test 
	void testNullPassword() {
		assertThrows(IllegalArgumentException.class, () -> {
			new User("Isra", null, Role.CUSTOMER);
		});
	}
	
	 
	@Test
	void testUserAuthenticate() {
		UserRepository repo = new UserRepository();
		AuthenticationService service = new AuthenticationService(repo);
		User user = new User("Isra", "123456", Role.CUSTOMER);
		repo.addUser(user);
		assertEquals(user, service.authenticate("Isra", "123456"));
	}
	 
	@Test
	void testNullUsernameAuthenticate() {
		UserRepository repo = new UserRepository();
		AuthenticationService service = new AuthenticationService(repo);
		assertNull(service.authenticate(null, "123456"));
	}
	
	@Test
	void testNullPasswordAuthenticate() {
		UserRepository repo = new UserRepository();
		AuthenticationService service = new AuthenticationService(repo);
		assertNull(service.authenticate("Isra", null));
	}
	
	@Test
	void testNullUserAuthenticate() {
		
		UserRepository repo = new UserRepository();
		AuthenticationService service = new AuthenticationService(repo);
		User user = service.authenticate("Isra", "123456");
		assertNull(user);
	}

}
