package com.passwordmanager.service;

import com.passwordmanager.dto.VaultItemRequest;
import com.passwordmanager.dto.VaultItemResponse;

import java.util.List;

public interface VaultService {
    
    /**
     * Create a new vault item (personal or group)
     * @param userEmail Email of the authenticated user
     * @param request Vault item creation request
     * @return Created vault item response
     */
    VaultItemResponse createVaultItem(String userEmail, VaultItemRequest request);
    
    /**
     * Get all vault items accessible to the user (personal + group items)
     * @param userEmail Email of the authenticated user
     * @return List of accessible vault items
     */
    List<VaultItemResponse> getAllAccessibleItems(String userEmail);
    
    /**
     * Get a specific vault item by ID (with permission check)
     * @param userEmail Email of the authenticated user
     * @param itemId Vault item ID
     * @return Vault item response
     */
    VaultItemResponse getVaultItemById(String userEmail, String itemId);
    
    /**
     * Update a vault item (with permission check)
     * @param userEmail Email of the authenticated user
     * @param itemId Vault item ID
     * @param request Update request
     * @return Updated vault item response
     */
    VaultItemResponse updateVaultItem(String userEmail, String itemId, VaultItemRequest request);
    
    /**
     * Delete a vault item (with permission check)
     * @param userEmail Email of the authenticated user
     * @param itemId Vault item ID
     */
    void deleteVaultItem(String userEmail, String itemId);
    
    /**
     * Get only personal items for the user
     * @param userEmail Email of the authenticated user
     * @return List of personal vault items
     */
    List<VaultItemResponse> getPersonalItems(String userEmail);
    
    /**
     * Get all items for a specific group (user must be a member)
     * @param userEmail Email of the authenticated user
     * @param groupId Group ID
     * @return List of group vault items
     */
    List<VaultItemResponse> getGroupItems(String userEmail, String groupId);
}
