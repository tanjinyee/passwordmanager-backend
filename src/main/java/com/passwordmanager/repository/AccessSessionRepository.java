package com.passwordmanager.repository;

import com.passwordmanager.model.AccessSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

public interface AccessSessionRepository extends JpaRepository<AccessSession, String> {
    
    // Find active sessions for a user (My Dashboard)
    List<AccessSession> findByUserIdAndIsActiveTrue(String userId);

    // Find sessions that have expired (Used for cleanup jobs)
    List<AccessSession> findByExpiresAtBeforeAndIsActiveTrue(LocalDateTime now);
    
    // Find active session for a specific request
    Optional<AccessSession> findByRequestIdAndIsActiveTrue(String requestId);
}