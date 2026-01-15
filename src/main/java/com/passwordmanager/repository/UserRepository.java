package com.passwordmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.passwordmanager.model.User;

public interface UserRepository extends JpaRepository<User, String>{
  // Find user by email (For Login)
    Optional<User> findByEmail(String email);

    // Find user by username
    Optional<User> findByUsername(String username);
    
    // Check if email exists (For Registration validation)
    boolean existsByEmail(String email);
    
    // Check if username exists
    boolean existsByUsername(String username);

}
