CREATE TABLE notes (
    id uuid PRIMARY KEY,
    title varchar(200) NOT NULL CHECK (length(trim(title)) > 0),
    body text NOT NULL
);
