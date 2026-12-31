# ADR 004 · Własne sesje po logowaniu lokalnym lub przez Firebase

Decyzja zastępuje ADR 003 w zakresie wystawcy. Spring jest wystawcą i odbiorcą JWT aplikacji. Funkcja Google jest opcjonalna i korzysta z publicznych kluczy Google przez NimbusJwtDecoder. Nie potrzebuje prywatnych danych logowania do Firebase. Identyfikator projektu przypisujemy do konkretnego środowiska. Nie przełączaj go na inny projekt na tej samej bazie bez migracji powiązań UID.

Wszystkie encje domenowe rozszerzają shared.BaseEntity. Trzymamy UUID i chwile UTC jako Instant. PostgreSQL używa timestamptz. Trigger zachowuje created_date i aktualizuje updated_date także przy zapytaniach SQL spoza serwisu. Migracja V2 przypisuje historycznym notatkom czas migracji z powodu braku wcześniejszych dat.
