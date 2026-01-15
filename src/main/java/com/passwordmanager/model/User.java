package com.passwordmanager.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.passwordmanager.enums.GlobalRole;
import com.passwordmanager.enums.UserStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {
  @Id
  @Column(columnDefinition = "CHAR(36)")
  private String id;

  @Column(nullable = false, length = 50)
  private String username;

  @Column(name = "phone_no", nullable = true, length = 20)
  private String phoneNo;

  @Column(nullable = false, unique = true, length = 100)
  private String email;

  @Column(length = 255, nullable = false)
  private String password;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private UserStatus status = UserStatus.ACTIVE;

  @Enumerated(EnumType.STRING)
  @Column(name = "global_role", nullable = false)
  @Builder.Default
  private GlobalRole globalRole = GlobalRole.USER;

  @CreationTimestamp
  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @Column(name = "last_login_at")
  private LocalDateTime lastLoginAt;

  @PrePersist
  public void generateId() {
    if (this.id == null) {
      this.id = java.util.UUID.randomUUID().toString();
    }
  }

}
