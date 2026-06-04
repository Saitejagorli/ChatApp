package com.saicodes.chat_server.services;

import com.saicodes.chat_server.entities.User;
import com.saicodes.chat_server.enums.Role;
import com.saicodes.chat_server.exceptions.UserAlreadyExistsException;
import com.saicodes.chat_server.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User saveUser(String email, String password, String username, Role role) {
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("User already exists");
        }

        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .username(username)
                .role(role)
                .build();
        return userRepository.save(user);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new UsernameNotFoundException("User not found")
                );
    }

    public User getUserById(String userId) {
        return userRepository.findById(Long.parseLong(userId))
                .orElseThrow(
                        () -> new UsernameNotFoundException("User not found")
                );
    }

    public List<User> getUsersByUsername(String username) {
        return userRepository.findTop10ByUsernameContainingIgnoreCase(username);
    }
}
