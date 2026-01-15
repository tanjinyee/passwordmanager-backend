package com.passwordmanager.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.passwordmanager.dto.LoginRequest;
import com.passwordmanager.dto.RegisterRequest;
import com.passwordmanager.model.User;
import com.passwordmanager.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {
  @Autowired
  private UserRepository userRepository;
  @Autowired
  private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

  @Override
  public User registerUser(RegisterRequest request) {
    // 1. Check if email already exists
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new RuntimeException("Email is already taken!");
    }

    // 3. Create the new User
    User newUser = User.builder()
        .username(request.getUsername())
        .email(request.getEmail())
        .password(passwordEncoder.encode(request.getPassword()))
        .build();

    // 4. Save to Database
    return userRepository.save(newUser);

  }

  @Override
  public User authenticateUser(LoginRequest request) {

    // 1. Find user by email
    User user = userRepository.findByEmail(request.getEmail())
        .orElseThrow(() -> new RuntimeException("User not found"));

    // 2. Check password
    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
      throw new RuntimeException("Invalid password");
    }
    return user;
  }

}
