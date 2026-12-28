package com.labguard.identity.domain;

public interface UserRepository {
    User findByUsername(String username);
    void save(String username, String passwordHash, String role);
}
