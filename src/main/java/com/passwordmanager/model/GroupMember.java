package com.passwordmanager.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.CreationTimestamp;

import com.passwordmanager.enums.GroupMemberStatus;
import com.passwordmanager.enums.GroupRole;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
  name = "group_member",
  uniqueConstraints = {
      @UniqueConstraint(columnNames = {"group_id", "user_id"})
  }
)

public class GroupMember {
  
  @Id
  @Column(columnDefinition = "CHAR(36)")
  private String id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "group_id", nullable = false)
  @ToString.Exclude
  private Group group;


  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  @ToString.Exclude
  private User user;


  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private GroupRole role = GroupRole.USER;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private GroupMemberStatus status = GroupMemberStatus.INVITED;

  @CreationTimestamp
  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @PrePersist
  public void generateId(){
    if (this.id == null) {
        this.id = java.util.UUID.randomUUID().toString();
    }
  }


}
