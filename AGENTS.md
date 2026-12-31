# Praca w repozytorium

Preferuj standardowe API Javy. Sięgaj po Apache Commons Lang, gdy upraszcza kod i poprawia jego czytelność, np. `StringUtils.isBlank(title)` dla tekstu, który może mieć wartość `null`.

Zacznij od README.md, kryteriów zadania i dokumentacji modułu. Decyzje dotyczące schematu, modułów i autoryzacji znajdziesz w docs/decisions. Aktualny kod i testy określają zaimplementowane zachowanie.

Przy większej zmianie opisz wpływ na kontrakt HTTP, schemat i granice modułów oraz uzgodnij plan z właścicielem projektu. Instrukcje do powtarzalnych zadań są w .agents/skills. Zachowaj domenowy podział pakietów. Zmiany bazy prowadź od migracji do wygenerowanych klas.

Używaj Gradle Wrappera. Szybkie sprawdzenie to `test`, pełne to `check`. Sprawdź diff oraz zaktualizuj dokumentację zmienionego zachowania. W raporcie podaj wykonane zadania, wyniki i pominięte scenariusze. Commit, push, publikacja PR, merge i wdrożenie wymagają polecenia użytkownika.

Encje domenowe dziedziczą po shared.BaseEntity. UUID oraz created_date i updated_date przechowuj zgodnie z ADR 004. Przy dodawaniu tabeli utwórz trigger update_audit_dates i rozszerz zakres generatora jOOQ właściwego modułu. Dane konta i tokeny nigdy nie trafiają do logów.
