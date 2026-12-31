# Wdrożenie

Zbuduj aplikację przez sh gradlew bootJar albo Dockerfile. Ustaw DB_URL, DB_USER, DB_PASSWORD i FIREBASE_PROJECT_ID. Zapewnij HTTPS, wyjście do www.googleapis.com dla publicznych kluczy oraz prawa PostgreSQL do migracji i DML. Użyj osobnych projektów Firebase i baz na każde środowisko. Wdrażaj z domyślnym profilem bez local, integration i auth-emulator.

Wykonaj kopię zapasową przed V3 i zaplanuj przejście starszych kont zgodnie z [instrukcją](../modules/auth.md). Sprawdź /actuator/health, logowanie oraz synchronizację profilu. Nie potrzeba kluczy podpisujących ani konta serwisowego.
