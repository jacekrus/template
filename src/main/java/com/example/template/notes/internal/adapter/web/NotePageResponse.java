package com.example.template.notes.internal.adapter.web;

import java.util.List;

record NotePageResponse(List<NoteResponse> items, int offset, int limit) {}
