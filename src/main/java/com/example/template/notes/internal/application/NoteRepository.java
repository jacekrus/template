package com.example.template.notes.internal.application;

import com.example.template.notes.internal.domain.Note;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteRepository {
  void insert(Note note);

  boolean update(Note note);

  boolean delete(UUID id);

  Optional<Note> find(UUID id);

  List<Note> list(String query, int offset, int limit);
}
