package com.passwordmanager.repository;

import com.passwordmanager.model.VaultItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VaultItemRepository extends JpaRepository<VaultItem, String> {
    
    // Find all personal items for a user (where user_id is set and group_id is null)
    List<VaultItem> findByUser_IdAndGroupIsNull(String userId);
    
    // Find all group items for a specific group
    List<VaultItem> findByGroup_Id(String groupId);
    
    // Find a specific item by ID with user relationship loaded
    @Query("SELECT v FROM VaultItem v LEFT JOIN FETCH v.user LEFT JOIN FETCH v.group WHERE v.id = :id")
    Optional<VaultItem> findByIdWithRelations(@Param("id") String id);
    
    // Find all items accessible to a user (personal items + items from groups they're a member of)
    @Query("SELECT DISTINCT v FROM VaultItem v " +
           "LEFT JOIN FETCH v.user " +
           "LEFT JOIN FETCH v.group " +
           "WHERE (v.user.id = :userId AND v.group IS NULL) " +
           "OR (v.group.id IN (SELECT gm.group.id FROM GroupMember gm WHERE gm.user.id = :userId AND gm.status = 'ACTIVE'))")
    List<VaultItem> findAccessibleItemsByUserId(@Param("userId") String userId);
    
    // Check if user owns a personal item
    boolean existsByIdAndUser_IdAndGroupIsNull(String id, String userId);
    
    // Check if user is member of a group that owns an item
    @Query("SELECT COUNT(v) > 0 FROM VaultItem v " +
           "JOIN GroupMember gm ON v.group.id = gm.group.id " +
           "WHERE v.id = :itemId AND gm.user.id = :userId AND gm.status = 'ACTIVE'")
    boolean isUserMemberOfItemGroup(@Param("itemId") String itemId, @Param("userId") String userId);
    
    // Check if user can access an item (either owns it personally or is member of the group)
    @Query("SELECT COUNT(v) > 0 FROM VaultItem v " +
           "WHERE v.id = :itemId AND " +
           "((v.user.id = :userId AND v.group IS NULL) OR " +
           "(v.group.id IN (SELECT gm.group.id FROM GroupMember gm WHERE gm.user.id = :userId AND gm.status = 'ACTIVE')))")
    boolean canUserAccessItem(@Param("itemId") String itemId, @Param("userId") String userId);
}
