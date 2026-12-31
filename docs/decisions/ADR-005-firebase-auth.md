# ADR 005. Firebase Authentication

Decyzja zastępuje zarządzanie sesjami z ADR 004. Reguły UUID i pól audytowych z ADR 004 pozostają w mocy.

Firebase uwierzytelnia obie metody logowania. API sprawdza ID token w każdym chronionym żądaniu. Lokalny UUID jest stałym kluczem dla danych biznesowych. UID Firebase identyfikuje właściciela profilu, a status i uprawnienia pozostają w bazie. V3 zachowuje istniejące powiązania Google. Profile LOCAL wymagają świadomej migracji.

Usuwamy publiczne endpointy /auth i wymianę tokenów. Klient wymaga jednoczesnej aktualizacji. Akceptujemy zależność od dostawcy i czas ważności już wydanych tokenów opisany w [zasadach bezpieczeństwa](../architecture/security.md).
