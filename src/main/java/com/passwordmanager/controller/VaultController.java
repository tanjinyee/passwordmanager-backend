package com.passwordmanager.controller;

import com.passwordmanager.dto.VaultItemRequest;
import com.passwordmanager.dto.VaultItemResponse;
import com.passwordmanager.service.VaultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vault")
public class VaultController {

    @Autowired
    private VaultService vaultService;

    /**
     * Get current authenticated user email from SecurityContext
     */
    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
            throw new RuntimeException("User not authenticated");
        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userDetails.getUsername(); // This is the email
    }

    /**
     * POST /api/vault/items
     * Create a new vault item (personal or group)
     */
    @PostMapping(value = "/items")
    public ResponseEntity<?> createVaultItem(@RequestBody VaultItemRequest request) {
        try {
            String userEmail = getCurrentUserEmail();
            VaultItemResponse response = vaultService.createVaultItem(userEmail, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid Base64 encoding: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating vault item: " + e.getMessage());
        }
    }

    /**
     * GET /api/vault/items
     * Get all vault items accessible to the current user (personal + group items)
     */
    @GetMapping("/items")
    public ResponseEntity<?> getAllVaultItems() {
        try {
            String userEmail = getCurrentUserEmail();
            List<VaultItemResponse> items = vaultService.getAllAccessibleItems(userEmail);
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching vault items: " + e.getMessage());
        }
    }

    /**
     * GET /api/vault/items/{id}
     * Get a specific vault item by ID (with permission check)
     */
    @GetMapping("/items/{id}")
    public ResponseEntity<?> getVaultItem(@PathVariable String id) {
        try {
            String userEmail = getCurrentUserEmail();
            VaultItemResponse item = vaultService.getVaultItemById(userEmail, id);
            return ResponseEntity.ok(item);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found") || e.getMessage().contains("not have access")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching vault item: " + e.getMessage());
        }
    }

    /**
     * PUT /api/vault/items/{id}
     * Update a vault item (with permission check)
     */
    @PutMapping(value = "/items/{id}", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateVaultItem(@PathVariable String id, @RequestBody VaultItemRequest request) {
        try {
            String userEmail = getCurrentUserEmail();
            VaultItemResponse response = vaultService.updateVaultItem(userEmail, id, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid Base64 encoding: " + e.getMessage());
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            }
            if (e.getMessage().contains("permission") || e.getMessage().contains("not have")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating vault item: " + e.getMessage());
        }
    }

    /**
     * DELETE /api/vault/items/{id}
     * Delete a vault item (with permission check)
     */
    @DeleteMapping("/items/{id}")
    public ResponseEntity<?> deleteVaultItem(@PathVariable String id) {
        try {
            String userEmail = getCurrentUserEmail();
            vaultService.deleteVaultItem(userEmail, id);
            return ResponseEntity.ok(java.util.Map.of("message", "Vault item deleted successfully"));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
            }
            if (e.getMessage().contains("can only delete") || e.getMessage().contains("must be an active member")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting vault item: " + e.getMessage());
        }
    }

    /**
     * GET /api/vault/items/personal
     * Get only personal items for the current user
     */
    @GetMapping("/items/personal")
    public ResponseEntity<?> getPersonalItems() {
        try {
            String userEmail = getCurrentUserEmail();
            List<VaultItemResponse> items = vaultService.getPersonalItems(userEmail);
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching personal items: " + e.getMessage());
        }
    }

    /**
     * GET /api/vault/items/group/{groupId}
     * Get all items for a specific group (user must be a member)
     */
    @GetMapping("/items/group/{groupId}")
    public ResponseEntity<?> getGroupItems(@PathVariable String groupId) {
        try {
            String userEmail = getCurrentUserEmail();
            List<VaultItemResponse> items = vaultService.getGroupItems(userEmail, groupId);
            return ResponseEntity.ok(items);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("must be an active member")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching group items: " + e.getMessage());
        }
    }
}
