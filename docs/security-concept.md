# Sicherheitskonzept

Wie die Quiz-App ihre Benutzer und deren Daten schützt, wogegen sie sich wehrt und was bewusst fehlt. Stand nach 06B.

## Rollen und Rechte

Wer was darf, steht in [permissions.md](permissions.md), für den Server und für die Oberfläche. Die Oberfläche blendet nur aus, entscheiden tut der Server. Die Tests F1 bis F4 in [test-spec.md](test-spec.md) belegen die Rechte.

| Wo der Server prüft | Was | Antwort |
|---|---|---|
| `SecurityConfig`, Filterkette | Token vorhanden und gültig | 401 oder 403 |
| `@PreAuthorize` im `AppUserController` | Rolle ADMIN erforderlich | 403 |
| `GameService.checkOwner` | Spielrunde gehört dem Benutzer oder ADMIN | 403 |

- Wer `ADMIN` wird: Der erste Benutzer kommt aus dem `DataSeeder`. Weitere Administratoren können mit direktem Datenbankzugriff gesetzt werden.
- Wann eine geänderte Rolle gilt: Erst nach einer neuen Anmeldung mit einem neuen JWT.

## Passwörter

- Gespeichert als: BCrypt-Hash
- Erlaubt: Passwörter gemäss den Regeln in `RegisterRequest`
- Was der Server nie zurückgibt: Passwort oder Passwort-Hash
- Testbenutzer: `admin`, `lea` und `noah` mit dem Passwort aus `backend/secrets.properties`

## Das Token

- Inhalt: `sub` (Benutzername), `role`, `iat` und `exp`, unterschrieben mit HS256. Lesen kann es jeder, ändern niemand ohne den Schlüssel.
- Gültig: 24 Stunden
- Schlüssel: Wird beim Start des Backends neu erzeugt (`TokenService`)
- Nach einem Neustart: Alle bestehenden Tokens werden ungültig
- Nach dem Abmelden: Das Token bleibt technisch gültig, wird aber aus dem Browser entfernt
- Abgelegt im Browser: im `sessionStorage` unter `auth` (`AuthProvider`), jedes Fenster hat seinen eigenen Speicher
- Risiko dieser Ablage: Ein gestohlenes Token kann bis zum Ablauf verwendet werden
- Die Alternative HttpOnly-Cookie und ihr Preis: Besserer Schutz vor JavaScript-Zugriff, dafür aufwändiger im Frontend und Backend

## CORS

- Erlaubt: Anfragen vom Frontend auf `localhost:5173`
- Was CORS nicht schützt: Direkte Anfragen mit Bruno, Postman oder curl

## Geheimnisse

| Geheimnis | Wo es liegt | Im Repository |
|---|---|---|
| Schlüssel für die Tokens | Nur im Speicher des Backends, neu bei jedem Start | nein |
| Passwort der Testbenutzer | `backend/secrets.properties` und `backend/bruno/.env` | nein |
| Passwort der Datenbank | `application.properties` | ja |

## Bedrohungen und Gegenmassnahmen

| Bedrohung | Gegenmassnahme | Wo im Code | Geprüft mit |
|---|---|---|---|
| Passwörter durchprobieren | BCrypt-Hashing | `AppUserService` | `login` mit falschem Passwort |
| Herausfinden, welche Namen es gibt | Gleiche Fehlermeldung für beide Fälle | `AppUserService.login` | `login` mit `niemand` und falschem Passwort |
| Ein gestohlenes Token | Nur Ablaufzeit begrenzt die Nutzung | JWT | Kopie nach Abmelden gibt 200 |
| Die Rolle im Token ändern | Die Unterschrift stimmt nicht mehr | `SecurityConfig.jwtDecoder` | 401 mit Invalid Signature |
| `"role": "ADMIN"` bei Registrierung | Rolle wird serverseitig gesetzt | `AppUserService.register` | `registerWithRole` |
| Die Rolle im sessionStorage ändern | Server vertraut nur dem JWT | `SecurityConfig` | Speichern als lea gibt 403 |
| Eine Rolle, die in der Datenbank zurückgesetzt wird | Neues Login nötig | JWT | 04B / 05A |
| Fremde Daten über eine Nummer in der Adresse | Besitzprüfung | `GameService.checkOwner` | `deleteGameAsLea` |
| SQL Injection | Parametrisierte JPA-Abfragen | Repositorys | `Sport' OR '1'='1` |
| Die Prüfung im Browser umgehen | Serverseitige Validierung | DTOs und Controller | `registerInvalid` |
| Zwei Registrierungen mit demselben Namen im selben Moment | UNIQUE-Constraint entscheidet | `AppUserService.register` | `RegisterConflictTest` |
| Das Passwort der Testbenutzer im Repository | `secrets.properties` und `.env`, Git ignoriert beide | `DataSeeder` | Suche nach `quiz1234` |

## Was bewusst fehlt

- HTTPS: Für die Schulumgebung nicht eingerichtet. Im Betrieb würde HTTPS zwingend verwendet.
- Begrenzung der Versuche: Es gibt kein Rate-Limiting. Im Betrieb würde nach mehreren Fehlversuchen gesperrt.
- Refresh Token: Nicht implementiert. Im Betrieb würden Access- und Refresh-Token getrennt verwendet.
- Abmelden auf dem Server: Es gibt keine Token-Sperrliste. Im Betrieb könnten widerrufene Tokens serverseitig gespeichert werden.