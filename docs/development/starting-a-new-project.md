# starting a new project

1. Skopiuj repozytorium, zmień rootProject.name w settings.gradle.kts, group w build.gradle.kts i nazwę aplikacji w application.yaml.
2. Zmień pakiet com.example.template w źródłach, testach, skrypcie generacji i regułach ArchUnit. Regeneruj jOOQ.
3. Zastąp notes własnym modułem. Zaktualizuj uprawnienia, testy, konfigurację bezpieczeństwa i dokumentację. Przed pierwszym wdrożeniem nowej, pustej bazy możesz ustalić jej własną migrację V1. Dla istniejącej bazy zachowaj historię.
4. Ustaw konfigurację środowiskową i uruchom check oraz lokalny smoke test według README.
5. Po publikacji repozytorium włącz wymagany status CI w regułach brancha i ustaw osoby odpowiedzialne za review.
