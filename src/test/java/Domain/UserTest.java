package Domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;




import org.junit.jupiter.api.Test;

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
	
    @Test
    void testUserEmail() {
        User user = new User("isra", "123", Role.CUSTOMER, "isra@example.com");
        assertEquals("isra@example.com", user.getEmail());
        user.setEmail("new@example.com");
        assertEquals("new@example.com", user.getEmail());
        assertEquals("", new User("old", "123", Role.CUSTOMER).getEmail());
    }

    @Test
    void testInvalidEmail() {
        User user = new User("isra", "123", Role.CUSTOMER);
        assertThrows(IllegalArgumentException.class, () -> user.setEmail("invalid"));
        assertThrows(IllegalArgumentException.class, () -> user.setEmail(null));
    }
}
