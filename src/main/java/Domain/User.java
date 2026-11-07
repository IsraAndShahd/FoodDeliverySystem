package Domain;
public class User {
	private final String username, password;
	private final  Role role;
	private String email = ""; 

	
	public User(String username, String password, Role role) {
		if (username == null || username.isBlank()  ) {
            throw new IllegalArgumentException("Username cannot be empty.");
		}
		if ( password == null ||password.isBlank() ) {
            throw new IllegalArgumentException("Password cannot be empty.");
		}
		if (role == null) {
            throw new IllegalArgumentException("Role cannot be null.");

		} 
		
		
		this.username = username;
		this.password = password;
		this.role = role;
	}
	/**
	 * Creates a new user with the provided account information.
	 *
	 * @param username the username used to log in
	 * @param password the user's account password
	 * @param role the user's role in the application
	 * @param email the user's email address for notifications
	 */
	
	public User(String username, String password, Role role, String email) {
        this(username, password, role);
        setEmail(email);
    }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        if (email == null || (!email.isEmpty() &&
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        this.email = email;
    }

	public String getUsername() {return username;}
	public String getPassword(){return password;}
	public Role getRole() {return role;}
	 
}
