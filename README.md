# Spring backend template

Modularny monolit na Javie 25 i Spring Boot 4.2. Przykładowy moduł notes pokazuje REST, reguły dostępu, transakcje, migracje Flyway i typowane SQL w jOOQ.

## Pierwsze uruchomienie

Zainstaluj JDK 25 i Docker z Compose. Jeśli jeszcze nie masz pliku `.env`, skopiuj `.env.example`. Wpisz `FIREBASE_PROJECT_ID` zgodny z aplikacją mobilną. Przed aktualizacją istniejącej bazy przeczytaj [opis migracji V3](docs/modules/auth.md) i wykonaj kopię zapasową.

Uruchom `.\scripts\dev-start.ps1` lub `sh scripts/dev-start.sh`. Skrypt uruchamia PostgreSQL i Spring na porcie 8080. Sprawdź [stan serwera](http://127.0.0.1:8080/actuator/health) oraz [Swagger UI](http://127.0.0.1:8080/swagger-ui/index.html). Zakończ serwer przez Ctrl+C i zatrzymaj bazę przez `docker compose stop`.

## Konta użytkowników

Włącz w Firebase Authentication dostawców Email/Password i Google. Po potwierdzeniu adresu e-mail klient wysyła Firebase ID token do API. W Swagger UI wprowadź bieżący ID token użytkownika testowego przez Authorize, wykonaj POST /api/v1/users/me/sync, następnie GET /api/v1/users/me. Domyślnie konto ma dostęp tylko do swojego profilu. [Kontrakt](docs/modules/auth.md) · [Testy z emulatorem](docs/development/local-setup.md) · [Wdrożenie](docs/development/deployment.md)

## Codzienna praca

| Cel | PowerShell | Linux/macOS |
|---|---|---|
| Testy jednostkowe i architektura | `.\gradlew.bat test` | `sh gradlew test` |
| Testy integracyjne z PostgreSQL | `.\gradlew.bat integrationTest` | `sh gradlew integrationTest` |
| Wszystkie kontrole | `.\scripts\verify.ps1` | `sh scripts/verify.sh` |
| Regeneracja jOOQ po migracji | `.\gradlew.bat generateJooq` | `sh gradlew generateJooq` |
| Wykonywalny JAR | `.\gradlew.bat bootJar` | `sh gradlew bootJar` |

Zacznij nowy projekt według [instrukcji adaptacji](docs/development/starting-a-new-project.md). [Architektura](ARCHITECTURE.md) opisuje przepływ żądania, a [AGENTS.md](AGENTS.md) zasady współpracy w repozytorium.
