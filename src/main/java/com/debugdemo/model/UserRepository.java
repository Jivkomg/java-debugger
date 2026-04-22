package com.debugdemo.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Simple in-memory repository to demonstrate common NPE traps
 * and the value of Optional.
 */
public class UserRepository {

    private final Map<String, User> users = new HashMap<>();

    public UserRepository() {
        users.put("alice", new User("alice", "Alice", 28, "alice@example.com"));
        users.put("bob", new User("bob", "Bob", 35, "bob@example.com"));
        users.put("carol", new User("carol", "Carol", 42, null));
    }

    public User findByUsername(String username) {
        return users.get(username);
    }

    public Optional<User> findByUsernameSafe(String username) {
        return Optional.ofNullable(users.get(username));
    }

    public record User(String username, String displayName, int age, String email) {}
}
