package com.passwordmanager.service;

import com.passwordmanager.model.User;
import com.passwordmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1. Find the user in our DB
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        // 2. Convert it to Spring Security's "UserDetails" object
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(), 
                user.getPassword(), // It needs the Hashed password
                new ArrayList<>() // Authorities (Roles) - Empty for now
        );
    }
}