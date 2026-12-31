# Tożsamość i profil

Rejestrację, logowanie Google lub hasłem, łączenie metod, weryfikację adresu, reset hasła i sesję obsługuje Firebase Authentication. Spring jest serwerem zasobów. Autoryzacja ma postać `Authorization: Bearer <Firebase ID token>`.

- POST /api/v1/users/me/sync bez body tworzy lub aktualizuje profil po unikalnym firebase_uid równym sub. E-mail, nazwa i zdjęcie pochodzą ze zweryfikowanego tokenu. Zmiana adresu nie zmienia lokalnego UUID. Nazwa zapasowa pochodzi z części adresu przed @.
- GET /api/v1/users/me odczytuje profil. Przed pierwszą synchronizacją zwraca 404.
- Obie odpowiedzi 200 zawierają id (UUID), email, displayName, avatarUrl (może być null), emailVerified (true). Typy mobilne i walidacja Zod wymagają ręcznej aktualizacji przy zmianach kontraktu.
- 401 oznacza brak lub niepoprawny token. 403 oznacza m.in. niepotwierdzony adres lub BLOCKED. 409 przy synchronizacji oznacza adres zajęty przez inny profil. Nie łącz użytkowników po samym adresie.
- Tylko administrator bazy nadaje notes_read i notes_write w users. Domyślnie obie flagi są wyłączone. Kontrola działa również dla tokenów wystawionych przed blokadą użytkownika.

## Aktualizacja z V2

Przed pierwszym startem wykonaj kopię bazy. V3 przenosi istniejące UID Google, zachowuje UUID, datę utworzenia i status użytkownika. Dawne tokeny Spring przestają działać. Puste tabele sesji i tożsamości są usuwane. Niepuste są zachowane jako legacy_user_identities i legacy_refresh_tokens. Aplikacja ich nie używa. Zabezpiecz dostęp do tych tabel jak do danych uwierzytelniających i zaplanuj ich usunięcie oddzielną migracją po weryfikacji przeniesienia.

Stare konta wyłącznie LOCAL zachowują profil z pustym firebase_uid. Hasła nie są automatycznie importowane. Po potwierdzeniu właściciela załóż lub wskaż właściwe konto w Firebase, zapewnij dostęp do niego przez reset hasła i potwierdzenie adresu. Administrator wiąże sprawdzony Firebase UID z konkretnym UUID, wyłącznie gdy firebase_uid jest NULL, i sprawdza czy zmienił się dokładnie jeden rekord. Nie używaj adresu jako klucza migracji. Dla kont z powiązanym Google zachowaj już przeniesione UID i dodaj drugą metodę do tego samego konta w Firebase. Dla nowego projektu te kroki są zbędne.
