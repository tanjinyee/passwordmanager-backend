package com.passwordmanager.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.passwordmanager.model.Group;

public interface GroupRepository extends JpaRepository<Group, String> {
  List<Group> findByCreatedBy_Id(String userId);
  
}
