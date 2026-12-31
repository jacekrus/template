package com.example.template.notes.internal.application;

import java.util.UUID;

public class NoteNotFoundException extends RuntimeException {
  public NoteNotFoundException(UUID id) {
    super("Note " + id + " was not found");
  }
}
