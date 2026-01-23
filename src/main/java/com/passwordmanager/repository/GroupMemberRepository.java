package com.passwordmanager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.passwordmanager.model.GroupMember;

public interface GroupMemberRepository extends JpaRepository<GroupMember, String>{
  // Find all members of a group by group ID
  List<GroupMember> findByGroup_Id(String groupId);
  
  // Find group membership by user and group
  List<GroupMember> findByUser_IdAndGroup_Id(String userId, String groupId);
  
  // Check if user is an active member of a group
  boolean existsByUser_IdAndGroup_IdAndStatus(String userId, String groupId, com.passwordmanager.enums.GroupMemberStatus status);

}
