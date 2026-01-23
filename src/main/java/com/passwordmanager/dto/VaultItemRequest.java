package com.passwordmanager.dto;

import lombok.Data;

@Data
public class VaultItemRequest {
    private Integer type; // Item type (1 = login, etc.)
    private String name;
    private String description;
    private String username;
    private String passwordEnc; // Base64 encoded encrypted password (client sends encrypted data)
    private String uri;
    private String totpSecretEnc; // Base64 encoded encrypted TOTP secret
    private String groupId; // If null, it's a personal item. If set, it's a group item.
}
