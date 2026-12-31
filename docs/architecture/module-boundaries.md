# module boundaries

Nowy moduł umieść w bezpośrednim podpakiecie com.example.template. Oznacz package-info.java adnotacją @ApplicationModule. Główny pakiet udostępnia kontrakt innym modułom. Adaptery, domenę i implementację serwisu umieszczaj pod internal. Pakiet configuration grupuje konfigurację procesu. Po dodaniu modułu sprawdź jego obecność i dozwolone zależności w ModuleBoundariesTest.
