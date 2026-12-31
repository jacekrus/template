# Uruchomienie lokalne

JDK 25 i Docker Compose v2. W katalogu backendu utwórz .env z .env.example, o ile nie istnieje. Wpisz FIREBASE_PROJECT_ID z ustawień projektu bez cudzysłowów. Środowisko procesu ma pierwszeństwo. Uruchom skrypt z README. Spring w profilu local czyta .env z bieżącego katalogu i nasłuchuje na 127.0.0.1:8080. PostgreSQL na 5432 zachowuje wolumen. Zmiana DB_PASSWORD w pliku wymaga też zmiany hasła użytkownika istniejącej bazy.

## Opcjonalny emulator Firebase Auth

Uruchom Firebase CLI z emulatorem Auth na 127.0.0.1:9099. W katalogu backendu wykonaj `docker compose up -d --wait` i `.\gradlew.bat bootRun --args=--spring.profiles.active=local,auth-emulator`. Klient musi używać tego samego emulatora. Do testów używaj osobnej bazy developerskiej. Profil tworzy w niej odrębny schemat auth_emulator. Po testach zakończ procesy i uruchom zwykły dev-start. Nie aktywuj profilu emulatora przy wdrożeniu.
