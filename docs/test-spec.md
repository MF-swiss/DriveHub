# Testspezifikation DriveHub

Diese Spezifikation beschreibt, was DriveHub prüft, wie die Tests gestartet werden und welche Ergebnisse erwartet werden. Sie deckt Rollen, fremde Daten, Transaktionsregeln, gleichzeitige Änderungen und die Oberfläche ab.

## Auf einen Blick

| Bereich | Werkzeug | Befehl | Ordner |
|---|---|---|---|
| Datenbank | Docker Compose | `docker compose up -d --wait` | Repository-Ordner |
| Backend | Maven | `.\mvnw.cmd test` | `backend` |
| Frontend | Vitest | `npm test` | `frontend` |
| Frontend-Qualität | ESLint, Vite | `npm run lint`, `npm run build` | `frontend` |

## Voraussetzungen

1. PostgreSQL starten: im Repository-Ordner `docker compose up -d --wait`.
2. Für den vollständigen Backend-Testlauf muss PostgreSQL unter `localhost:5432` erreichbar sein.
3. Backend-Tests: im Ordner `backend` `.\mvnw.cmd test`.
4. Frontend-Prüfungen: im Ordner `frontend` `npm test`, `npm run lint` und `npm run build`.

Testbenutzer: `admin`, `driver1` und `driver2`. Das Passwort steht in `backend/secrets.properties` und gehört nicht ins Repository.

## Funktionale Testfälle

| ID | Rolle | Testfall | Erwartetes Ergebnis |
|---|---|---|---|
| AUTH-01 | Unangemeldet | Neue Person registriert sich | Konto erhält serverseitig die Rolle `DRIVER` |
| AUTH-02 | Fahrer | Fahrzeug anlegen, ändern oder deaktivieren | HTTP 403 |
| CAR-01 | Admin | Fahrzeug erfassen | Fahrzeug mit Kilometerstand und Version wird angelegt |
| CAR-02 | Admin | Zwei Admins speichern denselben alten Versionsstand | Zweiter Versuch erhält HTTP 409, die erste Änderung bleibt erhalten |
| CAR-03 | Admin | Fahrzeug deaktivieren | Fahrzeug fehlt in der Fahrer-Fahrzeugliste, die Historie bleibt erhalten |
| BOOK-01 | Fahrer | Aktives Fahrzeug für einen zukünftigen Zeitraum buchen | Buchung wird dem angemeldeten Fahrer zugeordnet |
| BOOK-02 | Fahrer | Zeitraum überschneidet eine bestehende Fahrzeugbuchung | HTTP 409, es wird keine Buchung angelegt |
| BOOK-03 | Fahrer | Fremde Buchung abschliessen | HTTP 404, ohne fremde Daten offenzulegen |
| TRIP-01 | Fahrer | Eigene Buchung mit gültigem Kilometerstand abschliessen | Fahrt, neuer Fahrzeugstand und Buchungsstatus werden gespeichert |
| TRIP-02 | Fahrer | Fehlerhafter oder veralteter Start- oder Endkilometerstand | HTTP 409, kein Teil der Fahrt wird gespeichert |
| TRIP-03 | Fahrer | Eigene Historie aufrufen | Nur eigene Fahrten werden zurückgegeben |
| RANK-01 | Fahrer | Rangliste nach mindestens zwei Fahrten laden | Fahrer sind nach gefahrenen Gesamtkilometern sortiert |

## Sicherheits- und Fehlerfälle

| Fall | Erwartung |
|---|---|
| Anfrage ohne Anmeldung, z. B. `GET /api/cars` | 401 |
| Fahrer ruft Admin-Aktion auf | 403 |
| Token mit geänderter Rolle oder falscher Signatur | 401 |
| `"role": "ADMIN"` im Registrierungs-Body | Rolle bleibt `DRIVER` |
| Doppeltes Kontrollschild | 409 |
| Zwei gleichzeitige Registrierungen mit gleichem Namen | 201 und 409 |

## Automatisierte Tests

| Test | Prüft | Erwartung | Deckt ab |
|---|---|---|---|
| `SecurityAccessTest` | Keine Anmeldung, Fahrer bei Admin-Aktion, doppeltes Kontrollschild | 401, 403 und 409 | AUTH-02 |
| `BookingServiceTest` | Fremde Buchung, ungültige Kilometer, Buchungskollision | 404 oder 409, keine unerlaubte Änderung | BOOK-02, BOOK-03, TRIP-02 |
| `BookingServiceTest` | Gültiger Fahrtabschluss | `TripRecord`, Status und Kilometerstand aktualisiert | TRIP-01 |
| `BookingTransactionTest` | Erfolg und simulierter Speicherfehler | Historie und Rangliste aktualisiert, bei Fehler Rollback | TRIP-01, TRIP-02, RANK-01 |
| `CarServiceTest` | Veraltete Fahrzeugversion | 409, Update wird nicht gespeichert | CAR-02 |
| `RegisterConflictTest` | Zwei gleichzeitige Registrierungen | 201 und 409 | AUTH-01 |
| Frontend (Vitest) | API-Anfragen und Anmeldung | Alle Frontendtests bestehen | Oberfläche |

`BookingServiceTest`, `CarServiceTest` und Teile von `SecurityAccessTest` laufen teilweise ohne Datenbank. Die Integrationstests, darunter `BookingTransactionTest`, benötigen PostgreSQL.

## Abnahmekriterien

- `.\mvnw.cmd test` ist grün (mindestens 5 Tests, darunter einer für 401 oder 403 und einer für fremde Daten).
- `npm test` ist grün (mindestens 2 Tests), `npm run lint` und `npm run build` laufen ohne Fehler.
- Fehler kommen als 400, 401, 403, 404 oder 409 zurück, nie als 500.