package com.passwordmanager.repository;

import com.passwordmanager.model.AccessRequest;
import com.passwordmanager.enums.AccessRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AccessRequestRepository extends JpaRepository<AccessRequest, String> {
// Find pending requests for a specific Vault Item
    List<AccessRequest> findByCredentialIdAndStatus(String credentialId, AccessRequestStatus status);
    
    // Find requests made by a specific user
    List<AccessRequest> findByRequesterId(String requesterId);
}
