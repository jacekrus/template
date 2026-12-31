package com.example.template.notes;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.template.notes.internal.application.NoteService;
import com.example.template.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class AuditIT extends PostgresTestConfiguration {
  @Autowired NoteService service;

  @Test
  void updatePreservesCreationAndAdvancesModification() {
    var created = service.create("A", "B");
    var stored = service.get(created.id());
    assertThat(stored.createdDate()).isEqualTo(created.createdDate());
    var changed = service.update(created.id(), "C", "D");
    assertThat(changed.createdDate()).isEqualTo(stored.createdDate());
    assertThat(changed.updatedDate()).isAfter(stored.updatedDate());
  }
}
