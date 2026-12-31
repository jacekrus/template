package com.example.template.shared;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public abstract class BaseEntity {
  private final UUID id;
  private final Instant createdDate;
  private final Instant updatedDate;

  protected BaseEntity(UUID id, Instant createdDate, Instant updatedDate) {
    this.id = Objects.requireNonNull(id);
    this.createdDate = Objects.requireNonNull(createdDate);
    this.updatedDate = Objects.requireNonNull(updatedDate);
  }

  public final UUID id() {
    return id;
  }

  public final Instant createdDate() {
    return createdDate;
  }

  public final Instant updatedDate() {
    return updatedDate;
  }

  @Override
  public final boolean equals(Object other) {
    return other instanceof BaseEntity entity
        && getClass() == other.getClass()
        && id.equals(entity.id);
  }

  @Override
  public final int hashCode() {
    return id.hashCode();
  }
}
