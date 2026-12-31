# ADR 002 postgresql flyway jooq

Źródłem prawdy o strukturze danych są migracje PostgreSQL. Flyway wykonuje je na czystej bazie przed generacją jOOQ. Wygenerowane źródła podlegają wersjonowaniu. Dzięki temu kompilacja i szybkie testy działają bez bazy. CI regeneruje kod i porównuje wynik z repozytorium.
