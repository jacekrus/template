# database design

Pliki SQL w src/main/resources/db/migration mają globalne, rosnące wersje. Właściciel modułu odpowiada za jego tabele. Zmiany wdrożonego schematu wprowadzaj kolejną migracją. Po zmianie uruchom generateJooq, przejrzyj diff w src/generated/jooq i dodaj go razem z SQL. Dostosuj zakres generatora i docelowy pakiet, kiedy pojawi się drugi moduł z własnymi tabelami. W przypadku zmiany danych dodaj test aktualizacji z reprezentatywnymi wierszami.

Encje dziedziczą po shared.BaseEntity. Dla każdej nowej tabeli stosuj id UUID, created_date i updated_date jako timestamptz oraz trigger update_audit_dates z migracji V2. Przy mapowaniu na domenę używaj Instant. Wygenerowane typy notes i auth mają osobne pakiety.
