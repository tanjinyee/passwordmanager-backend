package com.passwordmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VaultItemResponse {
    private String id;
    private Integer type;
    private String name;
    private String description;
    private String username;
    private String passwordEnc; // Base64 encoded encrypted password
    private String uri;
    private String totpSecretEnc; // Base64 encoded encrypted TOTP secret
    private String userId; // Owner user ID (for personal items)
    private String groupId; // Group ID (for group items, null for personal)
    private String groupName; // Group name (for convenience)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isPersonal; // true if personal item, false if group item
}
