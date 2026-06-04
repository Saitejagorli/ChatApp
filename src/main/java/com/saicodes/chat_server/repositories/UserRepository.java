package com.saicodes.chat_server.repositories;

import com.saicodes.chat_server.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findById(Long id);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    List<User> findTop10ByUsernameContainingIgnoreCase(String username);
}
