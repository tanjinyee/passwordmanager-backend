package com.passwordmanager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.passwordmanager.model.GroupMember;

public interface GroupMemberRepository extends JpaRepository<GroupMember, String>{
  List<GroupMember> findByGroupId(String groupId);

}
