package Persistence;

import java.util.ArrayList;

import Domain.User;

public class UserRepository {
    private final ArrayList<User> users;

    /** 
     * in memory store of users
     */
    public UserRepository() {
        this.users = new ArrayList<>();
    }

    public UserRepository(ArrayList<User> users) {
        if (users == null) {
            throw new IllegalArgumentException("User list cannot be null.");
        }
        this.users = users;
    }

    public void addUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (findByUsername(user.getUsername()) != null) {
            throw new IllegalArgumentException("Username already exists. Please choose another one.");
        }
        users.add(user);
    }

    public User findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username.trim())) {
                return user;
            }
        }

        return null;
    }
    public ArrayList<User> findAll() {
        return new ArrayList<User>(users);
    }
}