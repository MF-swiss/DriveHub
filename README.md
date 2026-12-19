# DriveHub

DriveHub ist eine Multi-User-Fahrzeugverwaltung mit Spring Boot, React und
PostgreSQL. Fahrer buchen Fahrzeuge, schliessen Fahrten ab und sehen ihre
eigene Fahrthistorie. Admins verwalten Fahrzeuge, sehen alle Buchungen und
stornieren zukünftige, offene Buchungen. Der Fahrtabschluss aktualisiert
Fahrt, Buchung und Kilometerstand gemeinsam.

## Voraussetzungen

- Docker Desktop
- Java 25
- Node.js und npm

## Lokal starten

Nach der einmaligen Einrichtung kannst du PostgreSQL, Backend und Frontend
gemeinsam aus dem Repository-Ordner starten:

```powershell
.\start.ps1
```

Das Skript öffnet Backend und Frontend in separaten Terminals. Die folgenden
Schritte beschreiben die einmalige Einrichtung und den manuellen Start.

1. Im Repository-Ordner PostgreSQL starten:

   ```powershell
   docker compose up -d --wait
   ```

2. Lokales Passwort für die Testkonten einrichten. Die Datei bleibt lokal und
   wird nicht eingecheckt:

   ```powershell
   Copy-Item backend\secrets.properties.example backend\secrets.properties
   notepad backend\secrets.properties
   ```

   Setze `drivehub.seed.password` auf ein eigenes Testpasswort. Ein frischer
   Datenbankbestand erhält die Konten `admin` (ADMIN), `driver1` und `driver2`
   (DRIVER); alle drei verwenden dieses lokale Testpasswort. Das Passwort steht
   weder im Repository noch in den Beispieldateien.

3. Backend in einem Terminal starten:

   ```powershell
   Set-Location backend
   .\mvnw.cmd spring-boot:run
   ```

4. Frontend in einem zweiten Terminal starten:

   ```powershell
   Set-Location frontend
   npm ci
   npm run dev
   ```

   Die Oberfläche ist unter <http://localhost:5173> verfügbar. Die API läuft
   unter <http://localhost:8080/api>; OpenAPI/Swagger ist unter
   <http://localhost:8080/swagger-ui.html> verfügbar.

## Buchungen verwalten (nur Admins)

| Aktion | Endpunkt |
|---|---|
| Alle Buchungen ansehen | `GET /api/bookings/all` |
| Zukünftige, offene Buchung stornieren | `POST /api/bookings/{id}/cancel` |

Fahrer erhalten bei beiden Endpunkten 403. Bereits begonnene, abgeschlossene
oder stornierte Buchungen lassen sich nicht stornieren (409). Nach dem
Stornieren ist der Zeitraum wieder frei.

## Tests

Backend-Tests (PostgreSQL muss laufen; im Ordner `backend`):

```powershell
.\mvnw.cmd test
```

Frontend-Tests und Qualitätsprüfungen (im Ordner `frontend`):

```powershell
npm ci
npm test
npm run lint
npm run build
```

Die Backend-Tests decken unter anderem 401, 403, fremde Buchungen,
Versionskonflikte und gleichzeitige Registrierungen ab.
Der aktuelle Backend-Testlauf umfasst 17 Tests; die Frontend-Suite umfasst
drei API-/Autorisierungstests. Details stehen in `docs/test-spec.md`.

## Testkonten in Bruno

Die Bruno-Anfragen liegen in `backend/bruno`. Kopiere
`backend/bruno/.env.example` lokal als `.env` und setze
`DRIVEHUB_TEST_PASSWORD` auf dasselbe Passwort wie `drivehub.seed.password`.
Die lokale `.env` wird ignoriert. `login.yml` meldet `admin` an;
`loginDriver1.yml` und `loginDriver2.yml` melden die Fahrer an.

## Repository

```text
backend/       Spring Boot API und Tests
frontend/      React-Oberfläche und Tests
docs/          Projekt- und Abgabedokumentation
docker-compose.yml
```
