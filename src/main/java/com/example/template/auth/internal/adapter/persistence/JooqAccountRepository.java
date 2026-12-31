package com.example.template.auth.internal.adapter.persistence;

import static com.example.template.auth.internal.generated.tables.Users.USERS;

import com.example.template.auth.internal.application.AccountRepository;
import com.example.template.auth.internal.domain.User;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.springframework.stereotype.Repository;

@Repository
class JooqAccountRepository implements AccountRepository {
  private final DSLContext db;

  JooqAccountRepository(DSLContext db) {
    this.db = db;
  }

  public Optional<Access> access(String uid) {
    return db.select(USERS.STATUS, USERS.NOTES_READ, USERS.NOTES_WRITE)
        .from(USERS)
        .where(USERS.FIREBASE_UID.eq(uid))
        .fetchOptional(r -> new Access("ACTIVE".equals(r.value1()), r.value2(), r.value3()));
  }

  public Optional<User> find(String uid) {
    return db.selectFrom(USERS)
        .where(USERS.FIREBASE_UID.eq(uid).and(USERS.STATUS.eq("ACTIVE")))
        .fetchOptional(JooqAccountRepository::user);
  }

  public Optional<User> sync(String uid, String email, String name, String avatar) {
    return db.insertInto(USERS)
        .set(USERS.FIREBASE_UID, uid)
        .set(USERS.EMAIL, email)
        .set(
            USERS.DISPLAY_NAME,
            name == null ? email.substring(0, Math.min(120, email.indexOf('@'))) : name)
        .set(USERS.AVATAR_URL, avatar)
        .set(USERS.EMAIL_VERIFIED, true)
        .onConflict(USERS.FIREBASE_UID)
        .doUpdate()
        .set(USERS.EMAIL, email)
        .set(USERS.DISPLAY_NAME, name == null ? USERS.DISPLAY_NAME : org.jooq.impl.DSL.val(name))
        .set(USERS.AVATAR_URL, avatar)
        .set(USERS.EMAIL_VERIFIED, true)
        .where(USERS.STATUS.eq("ACTIVE"))
        .returning()
        .fetchOptional(JooqAccountRepository::user);
  }

  private static User user(Record r) {
    return new User(
        r.get(USERS.ID),
        r.get(USERS.CREATED_DATE),
        r.get(USERS.UPDATED_DATE),
        r.get(USERS.EMAIL),
        r.get(USERS.DISPLAY_NAME),
        r.get(USERS.AVATAR_URL),
        r.get(USERS.EMAIL_VERIFIED),
        r.get(USERS.STATUS));
  }
}
