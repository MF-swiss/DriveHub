# Transaktionen und gleichzeitige Änderungen

DriveHub verwendet Spring-Transaktionen und JPA-Locks, damit zusammengehörige
Schreibvorgänge gemeinsam erfolgreich sind oder gemeinsam zurückgerollt werden.

| Vorgang | Was zusammengehört | Schutz bei Parallelität |
|---|---|---|
| Fahrzeug bearbeiten | Marke, Modell, Kontrollschild und Kilometerstand | `@Version` und erwartete Version; ein veraltetes Update erhält HTTP 409 |
| Fahrzeug buchen | Verfügbarkeit prüfen und Buchung speichern | `PESSIMISTIC_WRITE` auf dem Fahrzeug serialisiert Buchungen desselben Fahrzeugs |
| Fahrt abschliessen | Fahrteintrag speichern, Kilometerstand erhöhen und Buchung abschliessen | `@Transactional`, Sperre auf Buchung und Fahrzeug; ein Fehler rollt alle Änderungen zurück |
| Fahrer registrieren | Benutzer und Fahrerstamm-Daten speichern | Unique-Constraint auf Benutzername |

## Fahrtabschluss

`BookingService.complete` führt die Schritte in einer Datenbanktransaktion aus:

1. Buchung des angemeldeten Fahrers sperren und Status prüfen.
2. Zugehöriges Fahrzeug sperren und den Startkilometerstand mit dem aktuellen
   Datenbankstand vergleichen.
3. Fahrteintrag anlegen.
4. Fahrzeugkilometerstand auf den Endstand setzen.
5. Buchung als abgeschlossen markieren.

Schlägt ein Schritt fehl, wird die gesamte Transaktion zurückgerollt. Damit
können weder eine Fahrt ohne Kilometerstandsänderung noch ein Kilometerstand
ohne Fahrthistorie gespeichert werden.

## Zwei Admins bearbeiten dasselbe Fahrzeug

Beim Laden erhält jeder Admin die Versionsnummer des Fahrzeugs. Beim Speichern
prüft der Service die gesendete Version; zusätzlich schützt JPA das Update mit
`@Version` vor einem Rennen zwischen Prüfung und Commit. Der zweite veraltete
Schreibversuch wird als HTTP 409 gemeldet und überschreibt die erste Änderung
nicht. Danach muss der Admin den aktuellen Datensatz neu laden.
