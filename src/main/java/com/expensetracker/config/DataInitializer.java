package com.expensetracker.config;

import com.expensetracker.model.ERole;
import com.expensetracker.model.Role;
import com.expensetracker.model.User;
import com.expensetracker.repository.RoleRepository;
import com.expensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.expensetracker.repository.CategoryRepository categoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Initialize Roles
        if (roleRepository.count() == 0) {
            roleRepository.save(new Role(null, ERole.ROLE_USER));
            roleRepository.save(new Role(null, ERole.ROLE_ADMIN));
        }

        // Initialize Categories
        if (categoryRepository.count() == 0) {
            categoryRepository.save(new com.expensetracker.model.Category(null, "Food", "Groceries and Dining"));
            categoryRepository.save(new com.expensetracker.model.Category(null, "Transport", "Commute and Travel"));
            categoryRepository.save(new com.expensetracker.model.Category(null, "Utilities", "Bills and Electricity"));
            categoryRepository.save(new com.expensetracker.model.Category(null, "Entertainment", "Movies and Fun"));
            System.out.println("Default categories created.");
        }

        // Initialize Admin User
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("password")); // Encrypt Password

            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            roles.add(adminRole);
            admin.setRoles(roles);

            userRepository.save(admin);
            System.out.println("Admin user created: admin / password");
        } else {
            System.out.println("Admin user 'admin' already exists.");
            userRepository.findByUsername("admin").ifPresent(u -> {
                System.out.println("Retrieved Admin User: " + u.getUsername() + ", Email: " + u.getEmail() + ", Roles: "
                        + u.getRoles());
            });
            if (userRepository.findByUsername("admin").isEmpty()) {
                System.err.println("CRITICAL: existsByUsername is true but findByUsername returns empty!");
            }
        }
    }
}
