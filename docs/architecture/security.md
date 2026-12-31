# Bezpieczeństwo

Spring Security weryfikuje podpis RS256 z identyfikatorem klucza i publicznym JWKS Google oraz iss, aud, sub, exp, iat, auth_time i dostawcę Google lub password. Wymaga potwierdzonego e-maila. Uprawnienia i status wynikają z PostgreSQL. Tokeny i dane osobowe nie mogą trafiać do logów.

Weryfikacja lokalna nie sprawdza unieważnienia sesji w Firebase przy każdym żądaniu. Wystawiony ID token może działać do wygaśnięcia (zwykle do godziny). Dla natychmiastowej blokady ustaw users.status na BLOCKED. W razie potrzeby dodaj sprawdzanie unieważnienia przez Admin SDK.

Wyłącznie połączenie profili local i auth-emulator korzysta z accounts:lookup lokalnego emulatora. Wymaga adresu pętli zwrotnej, osobnego schematu auth_emulator i wyłączenia kwalifikacji nazw przez jOOQ. Używaj tam wyłącznie danych testowych.
