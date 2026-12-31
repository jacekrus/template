package com.example.template.notes.internal.adapter.web;

import com.example.template.notes.internal.domain.Note;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record NoteRequest(
    @NotBlank @Size(max = Note.MAX_TITLE_LENGTH) String title, @NotNull String body) {}
