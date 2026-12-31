package com.example.template.notes.internal.adapter.web;

import com.example.template.notes.internal.domain.Note;
import java.util.UUID;

record NoteResponse(UUID id, String title, String body) {
  static NoteResponse from(Note n) {
    return new NoteResponse(n.id(), n.title(), n.body());
  }
}
