package service;

import domain.User;
import java.util.ArrayList;
import persistence.InMemoryRepository;

public class AuthService {
    private final InMemoryRepository<User> users = new InMemoryRepository<>();

    public void register(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        for (User existing : users.all()) {
            if (existing.getId() == user.getId()
                    || existing.getEmail().equalsIgnoreCase(user.getEmail())) {
                throw new IllegalArgumentException("User already exists");
            }
        }
        users.add(user.getId(), user);
    }

    public User login(String email, String password) {
        if (email == null || password == null) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        for (User user : users.all()) {
            if (user.getEmail().equalsIgnoreCase(email.trim())
                    && user.getPassword().equals(password)) {
                return user;
            }
        }
        throw new IllegalArgumentException("Invalid credentials");
    }

    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users.all());
    }
}
