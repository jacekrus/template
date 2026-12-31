# api conventions

Kolekcje są pod /api/v1. POST zwraca 201 i Location, PUT zastępuje pola edytowalne i zwraca 200, DELETE zwraca 204. Lista przyjmuje offset od zera, limit 1–100 i filtr q. Stabilne sortowanie po id umożliwia powtarzalne stronicowanie niezmiennego zbioru. Błędy walidacji i brakującego zasobu zwracają ProblemDetail. OpenAPI i Swagger UI są włączone w profilu local.
