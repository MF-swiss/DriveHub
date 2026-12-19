# DriveHub – Projektplanung

Fahrzeugverwaltung für eine gemeinsam genutzte Flotte. Umgesetzt als Monorepo mit Spring Boot, React und PostgreSQL.

| | |
|---|---|
| **Team** | Marco Fritsche, Luca Caputi |
| **Schule** | WISS Schulen für Wirtschaft Informatik Immobilien, Hohlstrasse 535, 8048 Zürich |
| **Modul** | 223 - Multi-User-Applikationen objektorientiert realisieren |
| **Backend** | Spring Boot, Spring Security, JWT |
| **Frontend** | React, Vitest |
| **Datenbank** | PostgreSQL (via Docker) |
| **Rollen** | `ADMIN`, `DRIVER` |

## Inhalt

1. [Projektübersicht](#1-projektübersicht)
2. [Rollen und Testbenutzer](#2-rollen-und-testbenutzer)
3. [Datenmodell](#3-datenmodell)
4. [User Stories](#4-user-stories)
5. [Frontend-Seiten](#5-frontend-seiten)
6. [Transaktion und gleichzeitiger Zugriff](#6-transaktion-und-gleichzeitiger-zugriff)
7. [API-Endpunkte](#7-api-endpunkte)
8. [Sicherheitskonzept](#8-sicherheitskonzept)
9. [Aufteilung der Arbeit](#9-aufteilung-der-arbeit)
10. [Git- und Branching-Vorgaben](#10-git--und-branching-vorgaben)
11. [Tests](#11-tests)
12. [Abnahmekriterien](#12-abnahmekriterien)

---

## 1. Projektübersicht

Mit DriveHub teilen sich mehrere Personen eine Fahrzeugflotte. Fahrer buchen ein freies Fahrzeug für einen Zeitraum, erfassen ihre abgeschlossenen Fahrten und sehen ihre Position in der Rangliste. Admins pflegen den Fahrzeugbestand, überblicken alle Buchungen und können zukünftige Buchungen stornieren.

Thema, Rollen und Daten sind eigenständig und nicht aus der Quiz-App übernommen.

## 2. Rollen und Testbenutzer

| Rolle | Berechtigungen |
|---|---|
| `ADMIN` | Erfasst, bearbeitet, deaktiviert und reaktiviert Fahrzeuge. Sieht alle Buchungen und storniert zukünftige, noch offene Buchungen. |
| `DRIVER` | Sieht aktive Fahrzeuge, erstellt eigene Buchungen, schliesst eigene Fahrten ab und sieht die eigenen Fahrten sowie die Rangliste. |

Für das lokale Testen gibt es drei Benutzer:

| Benutzername | Rolle |
|---|---|
| `admin` | `ADMIN` |
| `driver1` | `DRIVER` |
| `driver2` | `DRIVER` |

Die Zugangsdaten sind nicht Teil des Repositories.

## 3. Datenmodell

| Entity | Felder |
|---|---|
| `AppUser` | `id`, `username`, `passwordHash`, `role` |
| `Car` | `id`, `make`, `model`, `licensePlate`, `mileage`, `active`, `version` |
| `CarBooking` | `id`, `car`, `driver`, `scheduledStart`, `scheduledEnd`, `cancelled`, `tripRecord` |

`TripRecord` ist ein eingebettetes Objekt in `CarBooking` mit `recordedAt`, `startMileage` und `endMileage`. Es ist erst gesetzt, wenn die Fahrt abgeschlossen wurde. `Car` trägt ein `@Version`-Feld, damit gleichzeitige Änderungen erkannt werden.

```mermaid
erDiagram
    AppUser ||--o{ CarBooking : bucht
    Car ||--o{ CarBooking : "wird gebucht"
    CarBooking ||--o| TripRecord : "enthält (eingebettet)"

    AppUser {
        long id
        string username
        string passwordHash
        enum role
    }
    Car {
        long id
        string make
        string model
        string licensePlate
        int mileage
        boolean active
        long version
    }
    CarBooking {
        long id
        datetime scheduledStart
        datetime scheduledEnd
        boolean cancelled
    }
    TripRecord {
        datetime recordedAt
        int startMileage
        int endMileage
    }
```

Der Status einer Buchung ergibt sich aus den Daten: **offen** (weder storniert noch abgeschlossen), **abgeschlossen** (`tripRecord` gesetzt) oder **storniert** (`cancelled = true`).

## 4. User Stories

### US-01: Konto und Anmeldung

Als anonyme Person möchte ich mich registrieren und anmelden können, damit ich die Funktionen meiner Rolle nutzen kann.

- Der Benutzername wird bei Registrierung und Login normalisiert.
- Neue Konten erhalten serverseitig immer die Rolle `DRIVER`.
- Passwörter werden mit BCrypt gespeichert.
- Nach dem Login authentifiziert ein JWT die weiteren Aufrufe.
- Registrierung, Login und die Prüfung der Verfügbarkeit eines Benutzernamens sind öffentlich.

**Akzeptanzkriterien**

- Zwei gleichzeitige Registrierungen mit demselben Namen ergeben `201` und `409`.
- Ungültige Zugangsdaten ergeben `401`.
- Ein mitgeschicktes `role: "ADMIN"` wird ignoriert.

### US-02: Fahrzeuge verwalten

Als `ADMIN` möchte ich Fahrzeuge erfassen, ändern, deaktivieren und wieder aktivieren, damit der Fahrzeugbestand aktuell bleibt.

- `GET /api/cars` liefert die aktiven Fahrzeuge für Fahrer.
- `GET /api/cars/manage` liefert alle Fahrzeuge für Admins.
- `POST /api/cars` legt ein Fahrzeug an.
- `PUT /api/cars/{id}` ändert ein Fahrzeug.
- `DELETE /api/cars/{id}` deaktiviert ein Fahrzeug (kein physisches Löschen).
- `POST /api/cars/{id}/activate` aktiviert ein Fahrzeug wieder.

**Akzeptanzkriterien**

- Ein Fahrer erhält bei Admin-Aktionen `403`.
- Ein deaktiviertes Fahrzeug erscheint nicht in der Fahrzeugliste der Fahrer.
- Eine Änderung mit veralteter Version ergibt `409`.
- Die Oberfläche zeigt den Versionskonflikt als verständliche Meldung an.

### US-03: Fahrzeug buchen

Als `DRIVER` möchte ich ein aktives Fahrzeug für einen zukünftigen Zeitraum buchen, damit dasselbe Fahrzeug nie doppelt belegt ist.

- Der Fahrer wählt Fahrzeug, Start und Ende.
- Die Buchung gehört automatisch dem angemeldeten Benutzer.
- Überschneidende Buchungen werden abgelehnt.
- Die eigene Buchungsliste enthält ausschliesslich Buchungen des angemeldeten Fahrers.

**Akzeptanzkriterien**

- Ein ungültiger Zeitraum (z. B. Ende vor Start oder Start in der Vergangenheit) ergibt `400`.
- Eine Überschneidung mit einer bestehenden Buchung ergibt `409`.
- Fremde Buchungen können weder eingesehen noch verändert werden.
- `GET /api/bookings/mine` liefert nur eigene Buchungen.

### US-04: Fahrt abschliessen

Als `DRIVER` möchte ich meine gebuchte Fahrt mit Start- und Endkilometerstand abschliessen, damit Fahrzeugstand und Fahrthistorie konsistent bleiben.

- Geprüft werden Eigentum, Status und Buchungszeit.
- Geprüft wird ausserdem der aktuelle Kilometerstand des Fahrzeugs.
- Bei Erfolg werden Buchungsstatus, Fahrtdaten und Fahrzeugkilometerstand gemeinsam gespeichert.
- Bei einem Fehler wird die gesamte Aktion zurückgerollt.

**Akzeptanzkriterien**

- Fremde Buchungen ergeben `404`.
- Ein ungültiger oder veralteter Kilometerstand ergibt `409`.
- Bei einem simulierten Speicherfehler bleiben Fahrthistorie und Kilometerstand unverändert.
- Die Oberfläche zeigt den Fehler an und lädt bei Bedarf den aktuellen Fahrzeugstand neu.

### US-05: Buchung stornieren

Als `ADMIN` möchte ich eine zukünftige, offene Buchung stornieren, damit das Zeitfenster wieder frei wird.

- `POST /api/bookings/{id}/cancel` darf nur ein Admin aufrufen.
- Abgeschlossene oder bereits begonnene Buchungen lassen sich nicht stornieren.
- Eine erfolgreiche Stornierung setzt den Status auf `CANCELLED`.

**Akzeptanzkriterien**

- Ein Fahrer erhält `403`.
- Eine abgeschlossene oder begonnene Buchung ergibt `409`.
- Nach der Stornierung ist das Zeitfenster wieder buchbar.

### US-06: Fahrthistorie und Rangliste

Als `DRIVER` möchte ich meine abgeschlossenen Fahrten und die Rangliste sehen, damit ich meine gefahrenen Kilometer und meinen Platz vergleichen kann.

- `GET /api/trips/mine` liefert nur die eigenen abgeschlossenen Fahrten.
- `GET /api/trips/leaderboard` liefert die Rangliste.
- Die Rangliste summiert die abgeschlossenen Kilometer pro Fahrer.

## 5. Frontend-Seiten

| Seite | Zugriff |
|---|---|
| Startseite | öffentlich |
| Registrierung | öffentlich |
| Anmeldung | öffentlich |
| Fahrzeuge | angemeldet, Verwaltung nur `ADMIN` |
| Buchungen | angemeldet, eigene bzw. alle (`ADMIN`) |
| Fahrthistorie | `DRIVER` |
| Rangliste | angemeldet |

Navigation und sichtbare Funktionen richten sich nach der Rolle. Wird trotzdem eine unzulässige Aktion ausgelöst, antwortet das Backend mit `403` oder `404`, und die Oberfläche zeigt dazu eine Meldung an.

## 6. Transaktion und gleichzeitiger Zugriff

Der Fahrtabschluss ist die zentrale Mehrschritt-Transaktion:

1. Buchung laden und Eigentum prüfen.
2. Buchungsstatus und Zeitpunkt prüfen.
3. Fahrzeug laden, Version und aktuellen Kilometerstand prüfen.
4. Fahrtdaten einfügen.
5. Fahrzeugkilometerstand aktualisieren.
6. Buchung als abgeschlossen markieren.

Die Operation läuft in einer `@Transactional`-Methode. Tritt irgendwo eine Ausnahme auf, werden alle Änderungen zurückgerollt. Das Fahrzeug besitzt ein `@Version`-Feld: Ändert jemand das Fahrzeug zwischen Lesen und Speichern, entsteht ein Optimistic-Lock-Konflikt, den die API als `409` zurückgibt.

## 7. API-Endpunkte

| Methode | Endpunkt | Zugriff |
|---|---|---|
| `GET` | `/api/auth/available?username=...` | öffentlich |
| `POST` | `/api/auth/register` | öffentlich |
| `POST` | `/api/auth/login` | öffentlich |
| `GET` | `/api/cars` | angemeldet |
| `GET` | `/api/cars/manage` | `ADMIN` |
| `POST` | `/api/cars` | `ADMIN` |
| `PUT` | `/api/cars/{id}` | `ADMIN` |
| `DELETE` | `/api/cars/{id}` | `ADMIN` |
| `POST` | `/api/cars/{id}/activate` | `ADMIN` |
| `GET` | `/api/bookings/mine` | `DRIVER` |
| `GET` | `/api/bookings/all` | `ADMIN` |
| `POST` | `/api/bookings` | `DRIVER` |
| `POST` | `/api/bookings/{id}/cancel` | `ADMIN` |
| `POST` | `/api/bookings/{id}/complete` | `DRIVER` |
| `GET` | `/api/trips/mine` | `DRIVER` |
| `GET` | `/api/trips/leaderboard` | angemeldet |

**Fehlercodes:** `400` ungültige Eingabe, `401` nicht angemeldet, `403` fehlende Berechtigung, `404` nicht gefunden oder fremde Daten, `409` Konflikt.

## 8. Sicherheitskonzept

- Passwörter werden mit BCrypt gehasht.
- Authentifizierte Aufrufe verwenden ein JWT.
- Die REST-Schnittstelle ist zustandslos, es gibt keine Server-Session.
- Admin-Aktionen sind mit Spring Security bzw. `@PreAuthorize` geschützt.
- Bei der Registrierung kann keine Rolle mitgegeben werden.
- Fremde Daten werden mit `403` oder `404` geschützt, damit nichts offengelegt wird.

## 9. Aufteilung der Arbeit

| Bereich | Inhalt |
|---|---|
| **Login und Rollen** | Registrierung und Benutzerprüfung, BCrypt und JWT, Spring-Security-Konfiguration, Login- und Registrierungsseite, rollenabhängige Navigation |
| **Eigene Daten** | Fahrzeugverwaltung, Buchungsverwaltung, Fahrzeug- und Buchungslisten, Prüfung auf fremden Zugriff |
| **Transaktion und `@Version`** | Fahrtabschluss, Rollback bei Speicherfehler, Fahrzeugkilometerstand, Fahrthistorie und Rangliste, Optimistic-Lock-Konflikt samt Oberfläche |

## 10. Git- und Branching-Vorgaben

- Jede Story wird auf einem eigenen Feature-Branch bearbeitet.
- Gemergt wird pro Story über einen Pull Request auf `main`.
- Jeden Pull Request prüft die jeweils andere Person.
- Die Commits sind über die gesamte Projektzeit verteilt.
- Jede Commit-Nachricht beschreibt konkret, was geändert wurde.
- Nicht committet werden `target`, `node_modules`, `.idea`, lokale Passwörter und lokale Umgebungsdateien.

## 11. Tests

**Backend** (Maven/JUnit):

```powershell
Set-Location backend
.\mvnw.cmd test
```

**Frontend** (Vitest):

```powershell
Set-Location frontend
npm test
```

Testfälle und Abnahmekriterien stehen in [`test-spec.md`](./test-spec.md). Abgedeckt sind mindestens:

- `401` bei nicht angemeldeten Zugriffen
- `403` bei unzulässiger Rolle
- `404` bei fremden Buchungen
- gleichzeitige Registrierungen
- Versionskonflikt mit `409`
- erfolgreicher und fehlgeschlagener Fahrtabschluss
- Rollback der Mehrschritt-Transaktion
- Frontend: Token-Handling und Fehlerbehandlung

## 12. Abnahmekriterien

Das Projekt ist abgabebereit, wenn

- [ ] Backend und Frontend nach der README aus einem frischen Klon starten,
- [ ] Docker die PostgreSQL-Datenbank bereitstellt,
- [ ] beide Rollen mit je einem Testbenutzer geprüft werden können,
- [ ] das Backend mindestens fünf relevante Tests enthält,
- [ ] das Frontend mindestens zwei relevante Tests enthält,
- [ ] die sechs Projekt-Check-Zeilen erfüllt sind,
- [ ] `docs/test-spec.md` aktuell ist,
- [ ] `docs/documentation.pdf` im letzten gemergten Commit enthalten ist.