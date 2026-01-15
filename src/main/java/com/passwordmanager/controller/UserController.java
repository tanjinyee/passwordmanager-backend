package com.passwordmanager.controller;

import com.passwordmanager.dto.LoginRequest;
import com.passwordmanager.dto.RegisterRequest;
import com.passwordmanager.model.User;
import com.passwordmanager.service.UserService;
import com.passwordmanager.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

  @Autowired
  private UserService userService;
  @Autowired
  private JwtUtil jwtUtil;
  @Autowired
  private AuthenticationManager authenticationManager;

  // Endpoint: POST /api/users/register
  @PostMapping("/register")
  public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
    try {
      User newUser = userService.registerUser(request);
      return ResponseEntity.ok(java.util.Map.of(
          "message", "User registered successfully",
          "userId", newUser.getId(),
          "email", newUser.getEmail()));
    } catch (RuntimeException e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  // Endpoint: POST /api/users/login
  @PostMapping("/login")
  public ResponseEntity<?> loginUser(@RequestBody LoginRequest request) {
    try {
      // calls CustomUserDetailsService, checks the password,
      authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

      String token = jwtUtil.generateToken(request.getEmail());

      // 3. Return the token
      return ResponseEntity.ok(java.util.Map.of("token", token));

    } catch (Exception e) {
      return ResponseEntity.status(401).body("Invalid email or password");
    }
  }

  // Endpoint: GET /api/users/profile
  // This requires a valid JWT Token!
  @GetMapping("/profile")
  public ResponseEntity<?> getUserProfile() {
    return ResponseEntity.ok("Welcome to the VIP area! You have a valid Token.");
  }
}