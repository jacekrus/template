package com.example.template.notes;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.template.notes.internal.application.NoteRepository;
import com.example.template.notes.internal.domain.Note;
import com.example.template.support.PostgresTestConfiguration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class JooqNoteRepositoryIT extends PostgresTestConfiguration {
  @Autowired NoteRepository repo;

  @Test
  void findsMatchingTitlesIgnoringCase() {
    var n = new Note(UUID.randomUUID(), "RepoTest", "content");
    repo.insert(n);
    assertThat(repo.list("repotest", 0, 10)).contains(n);
    assertThat(repo.find(n.id())).contains(n);
  }
}
