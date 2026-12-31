package com.example.template.notes.internal.domain;

import com.example.template.shared.BaseEntity;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;

public final class Note extends BaseEntity {
  public static final int MAX_TITLE_LENGTH = 200;
  private final String title;
  private final String body;

  public Note(UUID id, String title, String body) {
    this(
        id,
        title,
        body,
        OffsetDateTime.now(java.time.ZoneOffset.UTC)
            .truncatedTo(java.time.temporal.ChronoUnit.MICROS));
  }

  private Note(UUID id, String title, String body, OffsetDateTime now) {
    this(id, title, body, now, now);
  }

  public Note(UUID id, String title, String body, OffsetDateTime created, OffsetDateTime updated) {
    super(id, created.toInstant(), updated.toInstant());
    if (StringUtils.isBlank(title) || title.length() > MAX_TITLE_LENGTH || body == null)
      throw new IllegalArgumentException("Invalid note");
    this.title = title;
    this.body = body;
  }

  public String title() {
    return title;
  }

  public String body() {
    return body;
  }
}
