package com.example.template.notes.internal.adapter.web;

import com.example.template.notes.internal.application.NoteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notes")
class NoteController {
  private final NoteService service;

  NoteController(NoteService service) {
    this.service = service;
  }

  @PostMapping
  ResponseEntity<NoteResponse> create(@Valid @RequestBody NoteRequest request) {
    var note = service.create(request.title(), request.body());
    return ResponseEntity.created(URI.create("/api/v1/notes/" + note.id()))
        .body(NoteResponse.from(note));
  }

  @GetMapping
  NotePageResponse list(
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "0") @Min(0) int offset,
      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
    return new NotePageResponse(
        service.list(q, offset, limit).stream().map(NoteResponse::from).toList(), offset, limit);
  }

  @GetMapping("/{id}")
  NoteResponse get(@PathVariable UUID id) {
    return NoteResponse.from(service.get(id));
  }

  @PutMapping("/{id}")
  NoteResponse update(@PathVariable UUID id, @Valid @RequestBody NoteRequest request) {
    return NoteResponse.from(service.update(id, request.title(), request.body()));
  }

  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(@PathVariable UUID id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
