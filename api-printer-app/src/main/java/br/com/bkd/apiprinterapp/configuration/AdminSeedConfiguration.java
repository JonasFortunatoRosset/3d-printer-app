package br.com.bkd.apiprinterapp.configuration;

import br.com.bkd.apiprinterapp.enums.UserRole;
import br.com.bkd.apiprinterapp.enums.UserStatus;
import br.com.bkd.apiprinterapp.exception.RoleNotFoundException;
import br.com.bkd.apiprinterapp.model.Role;
import br.com.bkd.apiprinterapp.model.User;
import br.com.bkd.apiprinterapp.repository.RoleRepository;
import br.com.bkd.apiprinterapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class AdminSeedConfiguration {

    @Bean
    public CommandLineRunner seedAdmin(UserRepository userRepository,
                                       RoleRepository roleRepository,
                                       PasswordEncoder passwordEncoder,
                                       @Value("${app.admin.email}") String adminEmail,
                                       @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            if (adminEmail.isBlank() || adminPassword.isBlank() || userRepository.existsByEmail(adminEmail)) {
                return;
            }

            Role adminRole = roleRepository.findByName(UserRole.ADMIN)
                    .orElseThrow(() -> new RoleNotFoundException("Papel não encontrado."));

            User admin = new User("Administrador", "Sistema", "00000000000", adminEmail, "00000000000");
            admin.setRole(adminRole);
            admin.setStatus(UserStatus.APPROVED);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
        };
    }
}
