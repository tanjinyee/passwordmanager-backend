package com.passwordmanager.repository;

import com.passwordmanager.model.VaultItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VaultItemRepository extends JpaRepository<VaultItem, String> {
    
    // Find all items belonging to a specific user
    List<VaultItem> findByUserId(String userId);

    // Find only Logins for a user
    List<VaultItem> findByUserIdAndType(String userId, int type);
    
}