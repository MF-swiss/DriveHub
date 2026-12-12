# Testkonzept DriveHub

## Voraussetzungen

- PostgreSQL starten: im Repository-Ordner `docker compose up -d --wait`.
- Backend: im Ordner `backend` `.\mvnw.cmd test`.
- Frontend: im Ordner `frontend` `npm test`, `npm run lint` und
  `npm run build`.
- Für den vollständigen Backend-Testlauf muss PostgreSQL unter
  `localhost:5432` erreichbar sein.

## Funktionale Testfälle

| ID | Testfall | Erwartetes Ergebnis |
|---|---|---|
| AUTH-01 | Neue Person registriert sich | Konto erhält serverseitig die Rolle `DRIVER` |
| AUTH-02 | Fahrer versucht ein Fahrzeug anzulegen, zu ändern oder zu deaktivieren | Server antwortet mit HTTP 403 |
| CAR-01 | Admin erfasst ein Fahrzeug | Fahrzeug mit Kilometerstand und Version wird angelegt |
| CAR-02 | Zwei Admins speichern denselben alten Versionsstand | Der zweite Schreibversuch erhält HTTP 409; die erste Änderung bleibt erhalten |
| CAR-03 | Admin deaktiviert ein Fahrzeug | Es erscheint nicht mehr in der Fahrer-Fahrzeugliste, Historie bleibt erhalten |
| BOOK-01 | Fahrer bucht ein aktives Fahrzeug für einen zukünftigen Zeitraum | Buchung wird dem angemeldeten Fahrer zugeordnet |
| BOOK-02 | Zeitraum überschneidet eine bestehende Fahrzeugbuchung | Server antwortet mit HTTP 409 und legt keine Buchung an |
| BOOK-03 | Nicht-Eigentümer schliesst eine fremde Buchung ab | Server antwortet mit HTTP 404 |
| TRIP-01 | Fahrer schliesst eine eigene Buchung mit gültigem Kilometerstand ab | Fahrt, neuer Fahrzeugstand und Buchungsstatus werden gespeichert |
| TRIP-02 | Fehlerhafter oder veralteter Start-/Endkilometerstand | Server antwortet mit HTTP 409; kein Teil der Fahrt wird gespeichert |
| TRIP-03 | Fahrer ruft seine Historie auf | Nur eigene Fahrten werden zurückgegeben |
| RANK-01 | Rangliste nach mindestens zwei Fahrten laden | Fahrer erscheinen nach gefahrenen Gesamtkilometern sortiert |

## Automatisierte Tests

`BookingServiceTest` prüft den Fahrtabschluss, den Schutz vor einem veralteten
Kilometerstand, fremde Buchungen und die Ablehnung überlappender Buchungen.
`CarServiceTest` prüft, dass ein Admin-Update mit einer veralteten
Fahrzeugversion nicht gespeichert wird. `SecurityAccessTest` prüft 401 für
Anfragen ohne Anmeldung, 403 für Fahrer bei Admin-Aktionen und 409 bei
doppeltem Kontrollschild. `BookingTransactionTest` löst einen Fehler beim
Speichern der Fahrt aus und prüft, dass Kilometerstand und Buchungsstatus
zurückgerollt werden; ein erfolgreicher Abschluss prüft zusätzlich Datenbank,
Fahrthistorie und Rangliste. Diese Tests laufen teilweise ohne Datenbank; die
Integrationstests benötigen PostgreSQL.
