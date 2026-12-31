package com.example.template.auth.internal.domain;

import com.example.template.shared.BaseEntity;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class User extends BaseEntity {
  private final String email;
  private final String displayName;
  private final String avatarUrl;
  private final boolean emailVerified;
  private final String status;

  public User(
      UUID id,
      OffsetDateTime created,
      OffsetDateTime updated,
      String email,
      String displayName,
      String avatarUrl,
      boolean emailVerified,
      String status) {
    super(id, created.toInstant(), updated.toInstant());
    this.email = email;
    this.displayName = displayName;
    this.avatarUrl = avatarUrl;
    this.emailVerified = emailVerified;
    this.status = status;
  }

  public String email() {
    return email;
  }

  public String displayName() {
    return displayName;
  }

  public String avatarUrl() {
    return avatarUrl;
  }

  public boolean emailVerified() {
    return emailVerified;
  }

  public String status() {
    return status;
  }
}
