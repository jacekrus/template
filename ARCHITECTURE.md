# Architektura

Jeden proces Spring Boot obsługuje żądania MVC i korzysta z jednej bazy PostgreSQL. W notes kontroler tłumaczy DTO na wywołanie NoteService. Serwis wyznacza granicę transakcji i używa portu NoteRepository. Adapter JooqNoteRepository wykonuje zapytania i mapuje wynik na encję domenową. Kod SQL wygenerowany z migracji pozostaje wewnątrz modułu.

Konfiguracja procesu obejmuje Spring Security, OpenAPI i Actuator. [Granice modułów](docs/architecture/module-boundaries.md), [schemat](docs/architecture/database-design.md) i [kontrakt REST](docs/architecture/api-conventions.md) opisują reguły rozwoju.


Moduł auth odpowiada za [profile i uprawnienia](docs/modules/auth.md). Moduł shared udostępnia BaseEntity. Szczegóły w [ADR 005](docs/decisions/ADR-005-firebase-auth.md).
