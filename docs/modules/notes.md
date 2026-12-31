# notes

Moduł demonstruje współdzieloną kolekcję notatek. Każdy rekord ma UUID, niepusty title do 200 znaków i wymagane body. Tworzenie przydziela nowy identyfikator. Odczyt i lista wymagają notes.read. Utworzenie, zastąpienie treści i usunięcie wymagają notes.write. API zwraca 404 dla brakującego id. Wzorcowe testy znajdują się w obu zestawach pod pakietem notes.
