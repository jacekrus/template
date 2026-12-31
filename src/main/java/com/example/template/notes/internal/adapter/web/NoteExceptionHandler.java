package com.example.template.notes.internal.adapter.web;

import com.example.template.notes.internal.application.NoteNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = NoteController.class)
class NoteExceptionHandler {
  @ExceptionHandler(NoteNotFoundException.class)
  ProblemDetail missing(NoteNotFoundException ex) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
  }
}
