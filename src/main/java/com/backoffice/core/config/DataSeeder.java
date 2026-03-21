package com.backoffice.core.config;

import com.backoffice.core.domain.RoleType;
import com.backoffice.core.domain.User;
import com.backoffice.core.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                User admin = new User("admin", passwordEncoder.encode("admin"), RoleType.ROLE_ADMIN);
                admin.setCompletedProfile(true);
                admin.setName("System Admin");
                admin.setEmail("admin@example.com");
                
                User user = new User("user1", passwordEncoder.encode("password"), RoleType.ROLE_USER);
                user.setCompletedProfile(false); // First login flow trigger

                userRepository.save(admin);
                userRepository.save(user);
                
                // Add more users for pagination testing
                for (int i = 2; i <= 15; i++) {
                    User dummy = new User("user" + i, passwordEncoder.encode("password"), RoleType.ROLE_USER);
                    dummy.setCompletedProfile(true);
                    dummy.setName("Dummy User " + i);
                    dummy.setEmail("dummy" + i + "@example.com");
                    userRepository.save(dummy);
                }
            }
        };
    }
}
