package Persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import Domain.Role;
import Domain.User;

class UserRepositoryTest {
 
	@Test
	void testNullUserList() { 
		assertThrows(IllegalArgumentException.class, () -> {
			new UserRepository(null); 
	    }); 
	}  
	
	@Test
	void testValidUserList() {
	    ArrayList<User> users = new ArrayList<User>();
	    UserRepository userepo = new UserRepository(users);
	    assertNotNull(userepo);
	}
	@Test
	void testNullUser() {
		UserRepository userepo = new UserRepository();
		assertThrows(IllegalArgumentException.class, () -> {
			 userepo.addUser(null);   
	    }); 
	}
	
	@Test
	void testDuplicateUser() {
	    UserRepository userepo = new UserRepository();
	    User user = new User("Isra", "123456", Role.CUSTOMER);
	    userepo.addUser(user);
	    assertThrows(IllegalArgumentException.class, () -> {
	        userepo.addUser(user);
	    });

	}
		
	@Test
	void testUserAddition() {
		UserRepository userepo = new UserRepository();
		User user = new User("Isra", "123456", Role.CUSTOMER);
		userepo.addUser(user);
	}
	
	@Test
	void testFindByUsername() {
		UserRepository userepo = new UserRepository();
		User user = new User("Isra", "123456", Role.CUSTOMER);
		userepo.addUser(user);
		assertEquals(user, userepo.findByUsername("Isra"));
	}
}