package com.example.template.notes.internal.application;

import com.example.template.notes.internal.domain.Note;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NoteService {
  private final NoteRepository repository;

  public NoteService(NoteRepository repository) {
    this.repository = repository;
  }

  public Note create(String title, String body) {
    var note = new Note(UUID.randomUUID(), title, body);
    repository.insert(note);
    return note;
  }

  @Transactional(readOnly = true)
  public Note get(UUID id) {
    return repository.find(id).orElseThrow(() -> new NoteNotFoundException(id));
  }

  @Transactional(readOnly = true)
  public List<Note> list(String q, int offset, int limit) {
    return repository.list(q, offset, limit);
  }

  public Note update(UUID id, String title, String body) {
    var note = new Note(id, title, body);
    if (!repository.update(note)) throw new NoteNotFoundException(id);
    return get(id);
  }

  public void delete(UUID id) {
    if (!repository.delete(id)) throw new NoteNotFoundException(id);
  }
}
