package com.example.template.notes.internal.adapter.persistence;

import static com.example.template.notes.internal.generated.tables.Notes.NOTES;

import com.example.template.notes.internal.application.NoteRepository;
import com.example.template.notes.internal.domain.Note;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;

@Repository
class JooqNoteRepository implements NoteRepository {
  private final DSLContext sql;

  JooqNoteRepository(DSLContext sql) {
    this.sql = sql;
  }

  public void insert(Note n) {
    sql.insertInto(NOTES, NOTES.ID, NOTES.TITLE, NOTES.BODY, NOTES.CREATED_DATE, NOTES.UPDATED_DATE)
        .values(
            n.id(),
            n.title(),
            n.body(),
            n.createdDate().atOffset(java.time.ZoneOffset.UTC),
            n.updatedDate().atOffset(java.time.ZoneOffset.UTC))
        .execute();
  }

  public boolean update(Note n) {
    return sql.update(NOTES)
            .set(NOTES.TITLE, n.title())
            .set(NOTES.BODY, n.body())
            .where(NOTES.ID.eq(n.id()))
            .execute()
        == 1;
  }

  public boolean delete(UUID id) {
    return sql.deleteFrom(NOTES).where(NOTES.ID.eq(id)).execute() == 1;
  }

  public Optional<Note> find(UUID id) {
    return sql.select(NOTES.ID, NOTES.TITLE, NOTES.BODY, NOTES.CREATED_DATE, NOTES.UPDATED_DATE)
        .from(NOTES)
        .where(NOTES.ID.eq(id))
        .fetchOptional(
            Records.mapping(
                (uuid, title, body, created, updated) ->
                    new Note(uuid, title, body, created, updated)));
  }

  public List<Note> list(String q, int offset, int limit) {
    return sql.select(NOTES.ID, NOTES.TITLE, NOTES.BODY, NOTES.CREATED_DATE, NOTES.UPDATED_DATE)
        .from(NOTES)
        .where(NOTES.TITLE.containsIgnoreCase(q))
        .orderBy(NOTES.ID)
        .limit(limit)
        .offset(offset)
        .fetch(
            Records.mapping(
                (uuid, title, body, created, updated) ->
                    new Note(uuid, title, body, created, updated)));
  }
}
