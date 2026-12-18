package br.edu.ufape.seginf.forum.config;

import br.edu.ufape.seginf.forum.model.Role;
import br.edu.ufape.seginf.forum.model.User;
import br.edu.ufape.seginf.forum.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (userRepository.existsByUsername("admin")) {
            return;
        }

        User admin = User.builder()
                .username("admin")
                .email("admin@forum.local")
                .passwordHash(passwordEncoder.encode("Admin123!"))
                .roles(Set.of(Role.ROLE_ADMIN, Role.ROLE_MODERATOR))
                .build();

        userRepository.save(admin);

        System.out.println("Usuário administrador criado: admin / Admin123!");
    }
}
