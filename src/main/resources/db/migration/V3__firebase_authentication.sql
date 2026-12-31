ALTER TABLE users
  ADD COLUMN firebase_uid varchar(128) UNIQUE CHECK (length(trim(firebase_uid)) > 0),
  ADD COLUMN notes_read boolean NOT NULL DEFAULT false,
  ADD COLUMN notes_write boolean NOT NULL DEFAULT false;

UPDATE users u SET firebase_uid = i.provider_user_id
FROM user_identities i WHERE i.user_id = u.id AND i.provider = 'GOOGLE';

-- Preserve non-empty legacy tables for operator-controlled migration.
-- The application no longer reads or writes credentials or refresh tokens.
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM refresh_tokens) THEN
    ALTER TABLE refresh_tokens RENAME TO legacy_refresh_tokens;
  ELSE
    DROP TABLE refresh_tokens;
  END IF;
  IF EXISTS (SELECT 1 FROM user_identities) THEN
    ALTER TABLE user_identities RENAME TO legacy_user_identities;
  ELSE
    DROP TABLE user_identities;
  END IF;
END $$;
