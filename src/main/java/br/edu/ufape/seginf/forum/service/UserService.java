package br.edu.ufape.seginf.forum.service;

import br.edu.ufape.seginf.forum.dto.RegisterRequest;
import br.edu.ufape.seginf.forum.model.Role;
import br.edu.ufape.seginf.forum.model.User;
import br.edu.ufape.seginf.forum.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(RegisterRequest request) {

        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username já existe");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email já existe");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .roles(Set.of(Role.ROLE_SUBSCRIBER))
                .build();

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado")
                );
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado")
                );
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public User promoteToModerator(Long userId) {

        User user = findById(userId);

        user.getRoles().remove(Role.ROLE_SUBSCRIBER);
        user.getRoles().add(Role.ROLE_MODERATOR);

        return userRepository.save(user);
    }

    @Transactional
    public User demoteToSubscriber(Long userId) {

        User user = findById(userId);

        user.getRoles().remove(Role.ROLE_MODERATOR);
        user.getRoles().add(Role.ROLE_SUBSCRIBER);

        return userRepository.save(user);
    }
}
