ALTER TABLE notes
  ALTER COLUMN id SET DEFAULT gen_random_uuid(),
  ADD COLUMN created_date timestamptz NOT NULL DEFAULT current_timestamp,
  ADD COLUMN updated_date timestamptz NOT NULL DEFAULT current_timestamp;

CREATE TABLE users (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_date timestamptz NOT NULL DEFAULT current_timestamp,
  updated_date timestamptz NOT NULL DEFAULT current_timestamp,
  email varchar(254) UNIQUE NOT NULL CHECK (email = lower(trim(email))),
  display_name varchar(120) NOT NULL,
  avatar_url text,
  email_verified boolean NOT NULL DEFAULT false,
  status varchar(12) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'BLOCKED'))
);

CREATE TABLE user_identities (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_date timestamptz NOT NULL DEFAULT current_timestamp,
  updated_date timestamptz NOT NULL DEFAULT current_timestamp,
  user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  provider varchar(12) NOT NULL,
  provider_user_id varchar(254) NOT NULL,
  password_hash text,
  UNIQUE (provider, provider_user_id),
  UNIQUE (user_id, provider),
  CHECK ((provider = 'LOCAL' AND password_hash IS NOT NULL)
      OR (provider = 'GOOGLE' AND password_hash IS NULL))
);

CREATE TABLE refresh_tokens (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  created_date timestamptz NOT NULL DEFAULT current_timestamp,
  updated_date timestamptz NOT NULL DEFAULT current_timestamp,
  user_id uuid NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  family_id uuid NOT NULL,
  token_hash varchar(64) UNIQUE NOT NULL,
  expires_at timestamptz NOT NULL,
  revoked_at timestamptz
);
CREATE INDEX refresh_family ON refresh_tokens(family_id);
CREATE INDEX refresh_expiry ON refresh_tokens(expires_at);
CREATE INDEX refresh_owner ON refresh_tokens(user_id);

CREATE FUNCTION update_audit_dates() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  NEW.created_date := OLD.created_date;
  NEW.updated_date := clock_timestamp();
  RETURN NEW;
END $$;
CREATE TRIGGER notes_audit BEFORE UPDATE ON notes FOR EACH ROW EXECUTE FUNCTION update_audit_dates();
CREATE TRIGGER users_audit BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION update_audit_dates();
CREATE TRIGGER identities_audit BEFORE UPDATE ON user_identities FOR EACH ROW EXECUTE FUNCTION update_audit_dates();
CREATE TRIGGER refresh_audit BEFORE UPDATE ON refresh_tokens FOR EACH ROW EXECUTE FUNCTION update_audit_dates();
