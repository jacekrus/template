# ADR 001 modular monolith

Przyjęto jeden artefakt Gradle i podział według domeny. Granice modułów sprawdza Spring Modulith, a reguły adapterów sprawdza ArchUnit. Wszystkie moduły wdrażamy razem. Wydzielenie usługi wymaga własnego uzasadnienia operacyjnego lub biznesowego.
