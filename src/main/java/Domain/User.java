package Domain;
public class User {
	private final String username, password;
	private final  Role role; 

	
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
	
	public String getUsername() {return username;}
	public String getPassword(){return password;}
	public Role getRole() {return role;}
	 
}
