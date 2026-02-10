package ru.tsj.tsjserver.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.tsj.tsjserver.entity.Role;
import ru.tsj.tsjserver.entity.User;
import ru.tsj.tsjserver.repository.UserRepository;

@Configuration
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public CommandLineRunner initUsers() {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {

                User admin = User.builder()
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("admin"))
                    .fullName("Администратор")
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
                userRepository.save(admin);
                System.out.println("Created default admin user: admin/admin");
            }
        };
    }
}
