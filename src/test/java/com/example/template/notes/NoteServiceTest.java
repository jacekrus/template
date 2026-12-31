package com.example.template.notes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.example.template.notes.internal.application.NoteNotFoundException;
import com.example.template.notes.internal.application.NoteRepository;
import com.example.template.notes.internal.application.NoteService;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NoteServiceTest {
  final NoteRepository repo = mock(NoteRepository.class);
  final NoteService service = new NoteService(repo);

  @Test
  void createsAndPersistsANote() {
    var n = service.create("First", "Body");
    assertThat(n.id()).isNotNull();
    verify(repo).insert(n);
  }

  @Test
  void reportsMissingOnUpdate() {
    assertThatThrownBy(() -> service.update(UUID.randomUUID(), "Title", ""))
        .isInstanceOf(NoteNotFoundException.class);
  }
}
