package Domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;




import org.junit.jupiter.api.Test;

import Domain.Role;
import Domain.User;

class UserTest {

	@Test
	void testUserCreation() {
		User user = new User("Isra","password123", Role.CUSTOMER);
		
		assertEquals("Isra", user.getUsername());
		assertEquals("password123", user.getPassword());
		assertEquals(Role.CUSTOMER, user.getRole());

	} 
	@Test 
	void testEmptyUsername() {
		assertThrows(IllegalArgumentException.class, () -> {
			new User (" ", "password123", Role.CUSTOMER);
		});
		
		assertThrows(IllegalArgumentException.class, () -> { 
			new User (null , "password123", Role.CUSTOMER);
		});
		 
	}
	@Test
	void testEmptyPassword() {
		assertThrows(IllegalArgumentException.class, () -> {
			new User ("isra", " ", Role.CUSTOMER);
		});
		 
		assertThrows(IllegalArgumentException.class, () -> {
			new User ("isra", null , Role.CUSTOMER);
		});
	}
	@Test
	void testEmptyRole() {
		assertThrows(IllegalArgumentException.class, () -> {
			new User ("isra", "123", null);
		});
	}

} 
