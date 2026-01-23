package com.passwordmanager.config;

import com.passwordmanager.service.CustomUserDetailsService;
import com.passwordmanager.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Get the Authorization Header (e.g., "Bearer eyJhbGci...")
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        // 2. Check if the header starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                token = authHeader.substring(7); // Remove "Bearer " prefix
                username = jwtUtil.extractUsername(token); // Get the email from token
            } catch (Exception e) {
                // Invalid token format - continue without authentication
                // This allows the request to proceed, but user won't be authenticated
                System.out.println("Invalid JWT token format: " + e.getMessage());
            }
        }

        // 3. If we found a username and the user is not already logged in
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // Load user details from DB
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Checks name AND expiration date
            if (jwtUtil.validateToken(token, userDetails)) {
                
                // 5. Create the Authentication Object (The "Stamped Ticket")
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 6. Set it in the Context (Log the user in!)
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 7. Continue the filter chain
        filterChain.doFilter(request, response);
    }
}