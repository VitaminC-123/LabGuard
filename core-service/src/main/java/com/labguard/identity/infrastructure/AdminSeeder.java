package com.labguard.identity.infrastructure;

import com.labguard.identity.domain.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Tao tai khoan mau (chi dung khi phat trien). */
@Component
public class AdminSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminPassword;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder,
                       @Value("${app.admin-password}") String adminPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        create("admin", adminPassword, "ADMIN");
        create("viewer", "viewer123", "VIEWER");
    }

    private void create(String name, String password, String role) {
        if (users.findByUsername(name) == null) {
            users.save(name, encoder.encode(password), role);
        }
    }
}
