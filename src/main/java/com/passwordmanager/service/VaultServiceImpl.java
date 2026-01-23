package com.passwordmanager.service;

import com.passwordmanager.dto.VaultItemRequest;
import com.passwordmanager.dto.VaultItemResponse;
import com.passwordmanager.enums.GroupMemberStatus;
import com.passwordmanager.model.Group;
import com.passwordmanager.model.User;
import com.passwordmanager.model.VaultItem;
import com.passwordmanager.repository.GroupMemberRepository;
import com.passwordmanager.repository.GroupRepository;
import com.passwordmanager.repository.UserRepository;
import com.passwordmanager.repository.VaultItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VaultServiceImpl implements VaultService {

    @Autowired
    private VaultItemRepository vaultItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    /**
     * Get user by email
     */
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Convert VaultItem entity to VaultItemResponse DTO
     */
    private VaultItemResponse toResponse(VaultItem item) {
        String passwordEncBase64 = item.getPasswordEnc() != null 
            ? Base64.getEncoder().encodeToString(item.getPasswordEnc()) 
            : null;
        String totpSecretEncBase64 = item.getTotpSecretEnc() != null 
            ? Base64.getEncoder().encodeToString(item.getTotpSecretEnc()) 
            : null;

        return VaultItemResponse.builder()
                .id(item.getId())
                .type(item.getType())
                .name(item.getName())
                .description(item.getDescription())
                .username(item.getUsername())
                .passwordEnc(passwordEncBase64)
                .uri(item.getUri())
                .totpSecretEnc(totpSecretEncBase64)
                .userId(item.getUser() != null ? item.getUser().getId() : null)
                .groupId(item.getGroup() != null ? item.getGroup().getId() : null)
                .groupName(item.getGroup() != null ? item.getGroup().getName() : null)
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .isPersonal(item.getGroup() == null)
                .build();
    }

    @Override
    @Transactional
    public VaultItemResponse createVaultItem(String userEmail, VaultItemRequest request) {
        User currentUser = getUserByEmail(userEmail);

        // Validate: If groupId is provided, user must be an active member of that group
        Group group = null;
        if (request.getGroupId() != null && !request.getGroupId().isEmpty()) {
            group = groupRepository.findById(request.getGroupId())
                    .orElseThrow(() -> new RuntimeException("Group not found"));

            // Check if user is an active member of the group
            boolean isMember = groupMemberRepository.existsByUser_IdAndGroup_IdAndStatus(
                    currentUser.getId(), group.getId(), GroupMemberStatus.ACTIVE);
            
            if (!isMember) {
                throw new RuntimeException("You must be an active member of the group to create items in it");
            }
        }

        // Create the vault item
        VaultItem item = VaultItem.builder()
                .type(request.getType() != null ? request.getType() : 1)
                .name(request.getName())
                .description(request.getDescription())
                .username(request.getUsername())
                .passwordEnc(request.getPasswordEnc() != null 
                    ? Base64.getDecoder().decode(request.getPasswordEnc()) 
                    : null)
                .uri(request.getUri())
                .totpSecretEnc(request.getTotpSecretEnc() != null 
                    ? Base64.getDecoder().decode(request.getTotpSecretEnc()) 
                    : null)
                .user(group == null ? currentUser : null) // Personal item if no group
                .group(group) // Group item if group is provided
                .build();

        VaultItem savedItem = vaultItemRepository.saveAndFlush(item);
        return toResponse(savedItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VaultItemResponse> getAllAccessibleItems(String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        List<VaultItem> items = vaultItemRepository.findAccessibleItemsByUserId(currentUser.getId());
        
        return items.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public VaultItemResponse getVaultItemById(String userEmail, String itemId) {
        User currentUser = getUserByEmail(userEmail);
        
        // Check if user can access this item
        if (!vaultItemRepository.canUserAccessItem(itemId, currentUser.getId())) {
            throw new RuntimeException("You do not have access to this vault item");
        }

        VaultItem item = vaultItemRepository.findByIdWithRelations(itemId)
                .orElseThrow(() -> new RuntimeException("Vault item not found"));

        return toResponse(item);
    }  

    @Override
    @Transactional
    public VaultItemResponse updateVaultItem(String userEmail, String itemId, VaultItemRequest request) {
        User currentUser = getUserByEmail(userEmail);
        
        VaultItem item = vaultItemRepository.findByIdWithRelations(itemId)
                .orElseThrow(() -> new RuntimeException("Vault item not found"));

        // Check permissions
        if (!vaultItemRepository.canUserAccessItem(itemId, currentUser.getId())) {
            throw new RuntimeException("You do not have permission to update this vault item");
        }

        // Update fields
        if (request.getType() != null) item.setType(request.getType());
        if (request.getName() != null) item.setName(request.getName());
        if (request.getDescription() != null) item.setDescription(request.getDescription());
        if (request.getUsername() != null) item.setUsername(request.getUsername());
        if (request.getPasswordEnc() != null) {
            item.setPasswordEnc(Base64.getDecoder().decode(request.getPasswordEnc()));
        }
        if (request.getUri() != null) item.setUri(request.getUri());
        if (request.getTotpSecretEnc() != null) {
            item.setTotpSecretEnc(Base64.getDecoder().decode(request.getTotpSecretEnc()));
        }

        // Note: We don't allow changing from personal to group or vice versa
        // If needed, delete and recreate

        VaultItem updatedItem = vaultItemRepository.saveAndFlush(item);
        return toResponse(updatedItem);
    }

    @Override
    @Transactional
    public void deleteVaultItem(String userEmail, String itemId) {
        User currentUser = getUserByEmail(userEmail);
        
        VaultItem item = vaultItemRepository.findByIdWithRelations(itemId)
                .orElseThrow(() -> new RuntimeException("Vault item not found"));

        // Check permissions
        // For personal items: must be the owner
        // For group items: must be an active member
        if (item.getGroup() == null) {
            // Personal item - must be owner
            if (!item.getUser().getId().equals(currentUser.getId())) {
                throw new RuntimeException("You can only delete your own personal items");
            }
        } else {
            // Group item - must be active member
            if (!vaultItemRepository.isUserMemberOfItemGroup(itemId, currentUser.getId())) {
                throw new RuntimeException("You must be an active member of the group to delete items");
            }
        }

        vaultItemRepository.delete(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VaultItemResponse> getPersonalItems(String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        List<VaultItem> items = vaultItemRepository.findByUser_IdAndGroupIsNull(currentUser.getId());
        
        return items.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VaultItemResponse> getGroupItems(String userEmail, String groupId) {
        User currentUser = getUserByEmail(userEmail);
        
        // Check if user is an active member of the group
        boolean isMember = groupMemberRepository.existsByUser_IdAndGroup_IdAndStatus(
                currentUser.getId(), groupId, GroupMemberStatus.ACTIVE);
        
        if (!isMember) {
            throw new RuntimeException("You must be an active member of the group to view its items");
        }

        List<VaultItem> items = vaultItemRepository.findByGroup_Id(groupId);
        return items.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
